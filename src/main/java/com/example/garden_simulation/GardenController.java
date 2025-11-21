package com.example.garden_simulation;

import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.plants.Plant;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.io.IOException;

public class GardenController extends Application {

    private static final int CELL_SIZE = 60;

    private Garden garden;
    private GridPane grid;

    @Override
    public void start(Stage stage) throws IOException {
        garden = new Garden(100, 100);

        BorderPane root = new BorderPane();

        grid = new GridPane();
        grid.setStyle("-fx-background-color: lightgreen;");
        grid.setHgap(10);
        grid.setVgap(10);
        root.setCenter(grid);

        HBox controls = createControls();
        root.setTop(controls);

        //Initially load the garden from CSV file
        Plant[][] plants = garden.loadFromCsv();
        refreshGrid(plants);

        stage.setScene(new Scene(root, 800, 700));
        stage.setTitle("Welcome to Bloom Garden");
        stage.show();
    }


    private HBox createControls() {
        HBox box = new HBox(12);
        box.setPadding(new Insets(10));

        Button waterBtn = new Button("💧 Water Plants");
        Button fertilizeBtn = new Button("🌿 Fertilize");
        Button growBtn = new Button("🌱 Simulate Growth");

       waterBtn.setOnAction(e -> {
            garden.waterAllPlants(10); // example method
            refreshGrid(garden.getGardenArray());
        });

       /* fertilizeBtn.setOnAction(e -> {
            garden.increaseHealthAll(0.1); // example method
            refreshGrid(garden.getGardenArray());
        });

        growBtn.setOnAction(e -> {
            garden.simulateGrowthTick(); // example method
            refreshGrid(garden.getGardenArray());
        });*/

        box.getChildren().addAll(waterBtn, fertilizeBtn, growBtn);
        return box;
    }

    //render the grid
    private void refreshGrid(Plant[][] plants) {
        grid.getChildren().clear();

        for (int i = 0; i < plants.length; i++) {
            for (int j = 0; j < plants[i].length; j++) {
                Plant p = plants[i][j];
                if (p == null) continue;

                Circle c = new Circle(20);
                c.setFill(getColorForHealth(p.getHealthIndex()));
                c.setOnMouseClicked(e -> showInfo(p));

                grid.add(c, p.getX(), p.getY());
            }
        }
    }

    private Color getColorForHealth(double h) {
        if (h > 0.75) return Color.DARKGREEN;
        if (h > 0.5) return Color.GREEN;
        if (h > 0.3) return Color.GOLDENROD;
        return Color.RED;
    }

    private void showInfo(Plant p) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(p.getName());
        alert.setContentText(
                "Moisture: " + p.getMoistureLevel() + "/" + p.getWaterRequirement() + "\n" +
                        "Parasites: " + p.getAttackedBy() + "\n" +
                        "Health Index: " + p.getHealthIndex()
        );
        alert.show();
    }

}
