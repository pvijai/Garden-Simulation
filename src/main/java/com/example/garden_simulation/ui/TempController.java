package com.example.garden_simulation.ui;

import com.example.garden_simulation.GardenController;
import com.example.garden_simulation.garden.Garden;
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

    private static final Duration TEMP_EFFECT_DURATION = Duration.seconds(1);
    private static final Logger logger = LogManager.getLogger(TempController.class);

    private final GardenController gardenController;
    private final TempControlSystem tempControlSystem;

    private final GridPane grid;
    private Timeline tempTimeline;
    private boolean heat;
    private boolean cool;
    private int targetTemp;
    private int currentTemp;

    public TempController(GardenController gardenController, Garden garden, GridPane grid) {
        this.gardenController = gardenController;
        this.grid = grid;
        this.tempControlSystem = new TempControlSystem(garden);
    }

    public TempControlSystem getTempControlSystem() {
        return tempControlSystem;
    }

    public void setTemperature(int temp) {
        logger.info("Temperature set to {}", temp);
        stop(); // Stop any ongoing temperature effects

        refreshTemperature(temp);
        // Start temperature effects
        if (heat) {
            heating(targetTemp);
        } else if (cool) {
            cooling(targetTemp);
        }
    }

    public void refreshTemperature(int temp){
        tempControlSystem.applyTemperatureEffect(temp);

        //get state from tempControlSystem
        this.currentTemp = tempControlSystem.getCurrentTemp();
        this.heat = tempControlSystem.isHeat();
        this.cool = tempControlSystem.isCool();
        this.targetTemp = tempControlSystem.getTargetTemp();

        //UI Refresh
        showTemperatureEffect();
        gardenController.refreshGrid();

    }

    private void heating(int target) {
        logger.info("Heating up the garden... (target: {}°F)", target);
        tempTimeline = new Timeline(new KeyFrame(TEMP_EFFECT_DURATION, e -> gradualHeat()));
        tempTimeline.setCycleCount(Timeline.INDEFINITE);
        tempTimeline.play();
    }

    private void gradualHeat() {
        if (currentTemp >= targetTemp) {
            logger.info("Heating complete - reached target temp {}°F", targetTemp);
            stopHeating();
            return;
        }
        currentTemp++;
        logger.info("Heating: now {}°F (target: {}°F)",  currentTemp, targetTemp);
        refreshTemperature(currentTemp);
        if(!heat){
            stopHeating();
        }
    }

    private void stopHeating() {
        if (tempTimeline != null) {
            tempTimeline.stop();
            tempTimeline = null;
        }
        heat = false;
        showTemperatureEffect();
        logger.info("Heating stopped");
    }

    private void cooling(int target) {
        logger.info("Cooling down the garden... (target: {}°F)", target);
        tempTimeline = new Timeline(new KeyFrame(TEMP_EFFECT_DURATION, e -> gradualCool()));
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
        logger.info("Cooling: now {}°F (target: {}°F)",  currentTemp, targetTemp);
        refreshTemperature(currentTemp);
        if(!cool){
            stopCooling();
        }
    }

    /**
     * Temperature → color mapping:
     *  - 40°F  →  too cold; bright blue
     *  - 80°F  → perfect; green
     *  - 120°F → too hot; bright red
     *  Anything in between is interpolated smoothly.
     */

    private void showTemperatureEffect() {
        // If temperature has never been set, keep default garden green
        if (currentTemp <= 0) {
            grid.setBackground(new Background(
                    new BackgroundFill(Color.web("#006400"), CornerRadii.EMPTY, Insets.EMPTY)
            ));
            return;
        }

        // Base colors
        Color coldColor = Color.rgb(30, 144, 255);   // blue
        Color midColor  = Color.web("#006400");      // dark green
        Color hotColor  = Color.rgb(255, 22, 0);     // red

        Color background;

        // Clamp to [40, 120] for visual purposes
        int temp = Math.max(40, Math.min(120, currentTemp));

        if (temp <= 80) {
            // 40 → 80 : blue → green
            double t = (temp - 40) / 40.0; // 40 -> 0, 80 -> 1
            background = coldColor.interpolate(midColor, t);
        } else {
            // 80 → 120 : green → red
            double t = (temp - 80) / 40.0; // 80 -> 0, 120 -> 1
            background = midColor.interpolate(hotColor, t);
        }

        grid.setBackground(new Background(
                new BackgroundFill(background, CornerRadii.EMPTY, Insets.EMPTY)
        ));
    }
    private void stopCooling() {
        if (tempTimeline != null) {
            tempTimeline.stop();
            tempTimeline = null;
        }
        cool = false;
        showTemperatureEffect();
        logger.info("Cooling stopped");
    }


    public void showTemperatureDialog() {
        Dialog<Integer> dialog = new Dialog<>();
        dialog.setTitle("Temperature Control");
        dialog.setHeaderText("Set Garden Temperature (40-120°F)");

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        VBox content = new VBox(10);
        content.setPadding(new Insets(10));

        Label tempLabel = new Label("Temperature (°F):");
        Spinner<Integer> tempSpinner = new Spinner<>(40, 120, 70); // API range: 40-120°F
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

    public void stop() {
        if (heat) {
            stopHeating();
        } else if (cool) {
            stopCooling();
        }
    }
}
