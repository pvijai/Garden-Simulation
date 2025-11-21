package com.example.garden_simulation;

import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.HealthMonitor;
import com.example.garden_simulation.garden.plants.Plant;
import com.example.garden_simulation.garden.watering_system.WaterSystem;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.io.IOException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.util.Objects;
import javafx.scene.control.ProgressBar;

public class GardenController extends Application {

    private static final Logger logger = LogManager.getLogger(GardenController.class);

    private Garden garden;
    private GridPane grid;
    private HealthMonitor monitor;
    private WaterSystem waterSystem;
    private RainController rainController;
    private BorderPane rootPane;

    @Override
    public void start(Stage stage) throws IOException {
        logger.info("Starting Bloom Garden application");
        rootPane = new BorderPane();
        rootPane.setPadding(new Insets(20));
        grid = new GridPane();
        grid.setPadding(new Insets(20, 20, 20, 20));
        grid.setStyle("-fx-background-color: #A67B5B;");
        grid.setHgap(10);
        grid.setVgap(10);
        rootPane.setCenter(grid);

        HBox controls = createControls();
        rootPane.setTop(controls);

        initializeGarden();

        stage.setScene(new Scene(rootPane, 800, 700));
        stage.setTitle("Welcome to Bloom Garden");
        stage.show();
    }

    public void initializeGarden()throws IOException{
        logger.info("initializeGarden method is invoked");
        garden = new Garden(8, 8);
        waterSystem=new WaterSystem(garden);
        rainController = new RainController(this,rootPane,waterSystem,garden);
        //Initially load the garden from CSV file
        Plant[][]  plants = garden.loadFromCsv();
        refreshGrid(plants);
        // Wire UI refresh to run after each non-blocking tick
        waterSystem.setOnTickUi(() -> refreshGrid(garden.getGardenArray()));
        // Start the background tick
        waterSystem.startConsumption();
    }
    private VBox createPlantNode(Plant p) {
        ImageView icon = new ImageView(getIconForPlant(p));
        icon.setFitWidth(40);
        icon.setFitHeight(40);

        ProgressBar healthBar = new ProgressBar(p.getHealthIndex());
        healthBar.setPrefWidth(40);
        healthBar.setStyle("-fx-accent: green;");
        ProgressBar waterBar = new ProgressBar(p.getMoistureLevelIndex());
        waterBar.setPrefWidth(40);
        waterBar.setPrefHeight(20);
        waterBar.setStyle("-fx-accent: blue;");

        VBox box = new VBox(2);
        box.getChildren().addAll(icon, healthBar, waterBar);
        box.setOnMouseClicked(e -> monitor.showInfo(p));

        return box;
    }
    private HBox createControls() {
        HBox box = new HBox(12);
        box.setPadding(new Insets(10));

        Button waterBtn = new Button("💧 Water Plants");
        Button growBtn = new Button("🌱  Grow Plants");
        Button rainBtn = new Button("⚡");
        rainBtn.setStyle("-fx-font-size: 16px; -fx-background-radius: 5; -fx-background-color: lightblue;");
        //water collected by plants due to rainfall
        rainBtn.setOnAction(e -> rainController.simulateRainEvent());

       waterBtn.setOnAction(e -> {
           waterSystem.run();
            refreshGrid(garden.getGardenArray());
        });
        box.getChildren().addAll(waterBtn, rainBtn, growBtn);
        return box;
    }

    //render the grid
    public void refreshGrid(Plant[][] plants) {
        grid.getChildren().clear();

        int rowCount = plants.length;
        int colCount = plants[0].length;

        for (int i = 0; i < rowCount; i++) {
            for (int j = 0; j < colCount; j++) {
                Plant p = plants[i][j];
                if (p == null) continue;
                 monitor = new HealthMonitor(p);
                ImageView icon = new ImageView(getIconForPlant(p));
                icon.setFitWidth(40);
                icon.setFitHeight(40);
                icon.setPreserveRatio(true);
                icon.setOnMouseClicked(e -> monitor.showInfo(p));

                // Place sequentially row by row
                grid.add(createPlantNode(p), j, i);
            }
        }
    }
    private Image getIconForPlant(Plant p) {
        String className = p.getClass().getSimpleName().toLowerCase();
        String file;
        switch (className) {
            case "flower":
                file = "icon/flower.png";
                break;
            case "tree":
                file = "icon/tree.png";
                break;
            case "bush":
                file = "icon/bush.png";
                break;
            case "grass":
                file = "icon/grass.png";
                break;
            default:
                file = "icon/plant.png";
        }

        return new Image(Objects.requireNonNull(
                getClass().getResourceAsStream("/" + file)
        ));
    }
    public Pane getGridPane() {
        return grid;
    }
    @Override
    public void stop() {
        // Ensure background tasks are shut down when the app exits
        if (waterSystem != null) {
            waterSystem.stopThread();
        }
    }
}
