package com.example.garden_simulation;

import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.plants.Plant;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class TempController {
    private static final Logger logger = LogManager.getLogger(TempController.class);

    private GardenController gardenController;
    private Garden garden;
    private GridPane grid;
    private Pane temperatureLayer;
    private Timeline tempTimeline;
    private boolean heat;
    private boolean cool;
    private int targetTemp;
    private int currentTemp;

    public TempController(GardenController gardenController, Garden garden, GridPane grid) {
        this.gardenController = gardenController;
        this.garden = garden;
        this.grid = grid;
    }

    public void setTemperature(int temp) {
        logger.info("Temperature set to {}", temp);
        currentTemp = temp;
        applyTemperatureEffect(temp);
        showTemperatureEffect();
        gardenController.refreshGrid();
        if (heat) {
            heating(targetTemp);
        } else if (cool) {
            cooling(targetTemp);
        }
    }

    private void applyTemperatureEffect(int temp) {
        stop();
        int tooCold = 0;
        int tooHot = 0;
        int minTemp = 0;
        int maxTemp = Integer.MAX_VALUE;
        for (Plant p : garden.getPlantsList()) {
            minTemp = Math.max(minTemp, p.getMinTemperature());
            maxTemp = Math.min(maxTemp, p.getMaxTemperature());
            if (temp < p.getMinTemperature()) {
                logger.info("Plant {} below minimum temperature ({}°F)", p.getName(), p.getMinTemperature());
                p.setHeatIndex(Math.max(p.getHeatLevelIndex() - (1.0/3.0), 0.0));
                tooCold++;
            } else if (temp > p.getMaxTemperature()) {
                logger.info("Plant {} above maximum temperature ({}°F)", p.getName(), p.getMaxTemperature());
                p.setHeatIndex(Math.max(p.getHeatLevelIndex() - (1.0/3.0), 0.0));
                tooHot++;
            } else {
                logger.info("Plant {} within acceptable temperature range: ({}°F, {}°F)", p.getName(), p.getMinTemperature(), p.getMaxTemperature());
                p.setHeatIndex(Math.min(p.getHeatLevelIndex() + (1.0/3.0), 1.0));
            }
        }
        logger.info("Applied temperature effects for {}°F", temp);
        logger.info("{} plants were under their minimum temperature", tooCold);
        logger.info("{} plants were above their maximum temperature", tooHot);
        if (tooCold > tooHot) {
            heat = true;
            targetTemp = minTemp;
        } else if (tooHot > tooCold) {
            cool = true;
            targetTemp = maxTemp;
        } else {
            logger.info("The garden does not need temperature control at this time.");
        }
        logger.info("---------------------------------------------------------------------");
    }

    private void heating(int target) {
        logger.info("Heating up the garden... (target: {}°F)", target);
        tempTimeline = new Timeline(new KeyFrame(Duration.minutes(1), e -> gradualHeat()));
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
        tempTimeline = new Timeline(new KeyFrame(Duration.minutes(1), e -> gradualCool()));
        tempTimeline.setCycleCount(Timeline.INDEFINITE);
        tempTimeline.play();
    }

    private void gradualCool() {
        if (currentTemp >= targetTemp) {
            logger.info("Cooling complete - reached target temp {}°F", targetTemp);
            stopCooling();
            return;
        }
        currentTemp++;
        logger.info("Cooling: now {}°F (target: {}°F)",  currentTemp, targetTemp);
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

    private void showTemperatureEffect() {
        Color backgroundColor;

        if (heat) {
            backgroundColor = Color.RED; // Heating in progress
        } else if (cool) {
            backgroundColor = Color.BLUE; // Cooling in progress
        } else {
            backgroundColor = Color.DARKGREEN; // Normal
        }

        grid.setBackground(new Background(new BackgroundFill(backgroundColor, CornerRadii.EMPTY, Insets.EMPTY)));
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

        dialog.showAndWait().ifPresent(temperature -> {
            if (temperature != null) {
                this.setTemperature(temperature);
            }
        });
    }

    public void stop() {
        if (heat) {
            stopHeating();
        } else if (cool) {
            stopCooling();
        }
    }
}
