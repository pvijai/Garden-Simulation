package com.example.garden_simulation.ui;

import com.example.garden_simulation.GardenController;
import com.example.garden_simulation.Schedular;
import com.example.garden_simulation.garden.temperature_system.TempControlSystem;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TempController {

    // Get tick from Schedular to have one time controller.
    // Plant's temperature will change by the rate of 5 degrees in a real hour
    private static final Duration TEMP_EFFECT_DURATION =
            Duration.millis((double) Schedular.TICK_INTERVAL / 20);
    private static final Logger logger = LogManager.getLogger(TempController.class);

    private final GardenController gardenController;
    private final TempControlSystem tempControlSystem;
    private final GridPane grid;

    private Timeline tempTimeline;
    private boolean heat;
    private boolean cool;
    private int targetTemp;
    private int currentTemp;

    public TempController(GardenController gardenController,
                          TempControlSystem tempControlSystem,
                          GridPane grid) {
        this.gardenController = gardenController;
        this.grid = grid;
        this.tempControlSystem = tempControlSystem;
    }

    public void setTemperature(int temp) {
        logger.info("Temperature set to {}", temp);

        // Update the model temperature immediately
        tempControlSystem.setTemperature(temp);

        // Get UI state from the model state
        refreshFromModel();
    }


    public void refreshFromModel() {
        this.currentTemp = tempControlSystem.getCurrentTemp();
        this.heat = tempControlSystem.isHeat();
        this.cool = tempControlSystem.isCool();
        this.targetTemp = tempControlSystem.getTargetTemp();

        // Stop any old animation before starting a new one
        stop();

        // Apply background color for the current temperature
        showTemperatureEffect();

        // Start gradual heating/cooling if the model requests it
        if (heat) {
            heating(targetTemp);
        } else if (cool) {
            cooling(targetTemp);
        }
        gardenController.refreshGrid();
    }

    // Used by gradualHeat / gradualCool
    private void applyStepTemperature() {
        tempControlSystem.setTemperature(currentTemp);
        showTemperatureEffect();
        gardenController.refreshGrid();
    }

    private void heating(int target) {
        logger.info("Heating up the garden... (target: {}°F)", target);
        tempTimeline = new Timeline(
                new KeyFrame(TEMP_EFFECT_DURATION, e -> gradualHeat())
        );
        tempTimeline.setCycleCount(Timeline.INDEFINITE);
        tempTimeline.play();
    }

    private void gradualHeat() {
        if (currentTemp >= targetTemp) {
            logger.info("Heating complete - reached target temp {}°F - (current:{}°F)", targetTemp, currentTemp);
            stopHeating();
            return;
        }
        currentTemp++;
        logger.info("Heating: now {}°F (target: {}°F)", currentTemp, targetTemp);

        applyStepTemperature();
    }

    private void stopHeating() {
        stop();
        showTemperatureEffect();
        logger.info("Heating stopped");
    }

    private void cooling(int target) {
        logger.info("Cooling down the garden... (target: {}°F) - (current:{}°F)", target, currentTemp);
        tempTimeline = new Timeline(
                new KeyFrame(TEMP_EFFECT_DURATION, e -> gradualCool())
        );
        tempTimeline.setCycleCount(Timeline.INDEFINITE);
        tempTimeline.play();
    }

    private void gradualCool() {
        if (currentTemp <= targetTemp) {
            logger.info("Cooling complete - reached target temp {}°F", targetTemp);
            stopCooling();
            return;
        }
        currentTemp--;
        logger.info("Cooling: now {}°F (target: {}°F)", currentTemp, targetTemp);

        applyStepTemperature();
    }

    private void stopCooling() {
        stop();
        showTemperatureEffect();
        logger.info("Cooling stopped");
    }
    private void showTemperatureEffect() {

        // Base colors
        Color coldColor = Color.rgb(30, 144, 255);   // blue
        Color midColor  = Color.web("#006400");      // dark green
        Color hotColor  = Color.rgb(255, 22, 0);     // red

        Color background;

        // Clamp to [40, 120] for visual purposes
        int temp = Math.max(40, Math.min(120, currentTemp));

        if (temp <= 80) {
            double t = (temp - 40) / 40.0; // 40 -> 0, 80 -> 1
            background = coldColor.interpolate(midColor, t);
        } else {
            double t = (temp - 80) / 40.0; // 80 -> 0, 120 -> 1
            background = midColor.interpolate(hotColor, t);
        }

        grid.setBackground(new Background(
                new BackgroundFill(background, CornerRadii.EMPTY, Insets.EMPTY)
        ));
    }

    public void showTemperatureDialog() {
        Dialog<Integer> dialog = new Dialog<>();
        dialog.setTitle("Temperature Control");
        dialog.setHeaderText("Set Garden Temperature (40-120°F)");

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        VBox content = new VBox(10);
        content.setPadding(new Insets(10));

        Label tempLabel = new Label("Temperature (°F):");
        Spinner<Integer> tempSpinner = new Spinner<>(40, 120, 70);
        tempSpinner.setEditable(true);

        content.getChildren().addAll(tempLabel, tempSpinner);
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                return tempSpinner.getValue();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(this::setTemperature);
    }

    // Only the model can reset cool and heat flags not the ui
    // The Ui then gts these flags from the model state
    public void stop() {
        if (tempTimeline != null) {
            tempTimeline.stop();
            tempTimeline = null;
        }
//        if (heat) {
//            stopHeating();
//        } else if (cool) {
//            stopCooling();
//        }
    }
}
