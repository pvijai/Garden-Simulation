package com.example.garden_simulation.ui;

import com.example.garden_simulation.garden.watering_system.WaterSystem;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.*;

/// User control bar contains buttons allowing the user to activate functions of the system
public class ControlBar {

    private final HBox root;
    private final Label runtimeLabel;
    private final Label dayLabel;

    public ControlBar(WaterSystem waterSystem,
                      RainController rainController,
                      PestController pestController,
                      TempController tempController,
                      Runnable refreshUi,
                      Runnable logToggleAction,
                      Runnable onPauseSimulation,
                      Runnable onResumeSimulation,
                      Runnable onRestartSimulation) {

        root = new HBox(12);
        root.setPadding(new Insets(10));
        root.setAlignment(Pos.CENTER_LEFT);

        Button waterBtn = new Button("💧 Water Plants");
        Button parasiteBtn = new Button("🪲  Pest Attack!");
        Button rainBtn = new Button("⚡ Start Raining");
        Button tempBtn = new Button("🌡️ Set Temperature");
        Button bugControlBtn = new Button("🛑🪲 Pest Treatment");
        Button logToggleBtn = new Button("📜 Show Log");
        Button restartBtn = new Button("🔄 Restart");
        ToggleButton pauseBtn = new ToggleButton("⏸ Pause");


        //water collected by plants due to rainfall
        rainBtn.setOnAction(e -> rainController.simulateRainEvent(5));

        parasiteBtn.setOnAction(e -> pestController.showParasiteDialog());
        waterBtn.setOnAction(e -> {
            waterSystem.run();
            if (refreshUi != null) refreshUi.run();
        });
        bugControlBtn.setOnAction(e -> {
            pestController.playGasEffect();
            pestController.startPestTreatment();
        });
        tempBtn.setOnAction(e -> tempController.showTemperatureDialog());

        logToggleBtn.setOnAction(e -> {
            if (logToggleBtn.getText().contains("Show")) {
                logToggleBtn.setText("📜 Hide Log");
            } else {
                logToggleBtn.setText("📜 Show Log");
            }
            logToggleAction.run();
        });
        restartBtn.setOnAction(e -> {
            if (onRestartSimulation != null) onRestartSimulation.run();
        });
        pauseBtn.setOnAction(e -> {
            if (pauseBtn.isSelected()) {
                pauseBtn.setText("▶ Resume");
                if (onPauseSimulation != null) onPauseSimulation.run();
            } else {
                pauseBtn.setText("⏸ Pause");
                if (onResumeSimulation != null) onResumeSimulation.run();
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        runtimeLabel = new Label("Runtime: 00:00:00");
        dayLabel = new Label("Day: 0");
        HBox clockBox = new HBox(12, runtimeLabel, dayLabel);
        clockBox.setAlignment(Pos.CENTER_RIGHT);
        clockBox.setPadding(new Insets(0, 10, 0, 30));

        root.getChildren().addAll(
                waterBtn, rainBtn, parasiteBtn, tempBtn, bugControlBtn,logToggleBtn,
                spacer, restartBtn, pauseBtn, clockBox
        );
    }

    /// Returns the container of the control bar
    public Node getNode() {
        return root;
    }

    /// Returns the runtime clock label of the control bar
    public Label getRuntimeLabel() {
        return runtimeLabel;
    }

    /// Returns the day counter label of the control bar
    public Label getDayLabel() {
        return dayLabel;
    }
}
