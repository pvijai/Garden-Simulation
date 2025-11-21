package com.example.garden_simulation;

import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.watering_system.WaterSystem;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import javafx.util.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

public class RainController {
    private static final Logger logger = LogManager.getLogger(RainController.class);

    private GardenController gardenController;
    private BorderPane rootPane;
    private static final int NUM_RAINDROPS = 50;
    private List<Circle> raindrops = new ArrayList<>();
    private Pane rainLayer;
    private WaterSystem waterSystem;
    private Garden garden;

    public RainController(GardenController gardenController, BorderPane rootPane, WaterSystem waterSystem, Garden garden) {
        this.gardenController = gardenController;
        this.rootPane = rootPane;
        this.waterSystem=waterSystem;
        this.garden=garden;
    }

    private void startRainAnimation() {
        raindrops.clear();

        // Pane for raindrops
        rainLayer = new Pane();
        rainLayer.setMouseTransparent(true);
        StackPane stack = new StackPane();
        stack.getChildren().addAll(gardenController.getGridPane(), rainLayer);
        rootPane.setCenter(stack);

        // Create raindrops
        for (int i = 0; i < NUM_RAINDROPS; i++) {
            Circle drop = new Circle(2, Color.LIGHTBLUE);
            drop.setLayoutX(Math.random() * rootPane.getWidth());
            drop.setLayoutY(Math.random() * rootPane.getHeight());
            raindrops.add(drop);
            rainLayer.getChildren().add(drop);
        }

        // Animation timeline
        Timeline rainAnimation = new Timeline(new KeyFrame(Duration.millis(50), e -> {
            for (Circle drop : raindrops) {
                drop.setLayoutY(drop.getLayoutY() + 8);
                if (drop.getLayoutY() > rootPane.getHeight()) {
                    drop.setLayoutY(0);
                    drop.setLayoutX(Math.random() * rootPane.getWidth());
                }
            }
        }));
        rainAnimation.setCycleCount(Timeline.INDEFINITE);
        rainAnimation.play();

        // Stop after 30 seconds
        Timeline stopTimeline = new Timeline(new KeyFrame(Duration.seconds(5), e -> {
            rainAnimation.stop();
            rainLayer.getChildren().clear();
        }));
        logger.info("Rain has stopped.");
        stopTimeline.setCycleCount(1);
        stopTimeline.play();
    }

    public void simulateRainEvent() {
       startRainAnimation();
       applyRainEffect();
    }
    private void applyRainEffect() {
        waterSystem.waterByRain(5);
        waterSystem.removeExcessWater();
        gardenController.refreshGrid(garden.getGardenArray());
    }


}
