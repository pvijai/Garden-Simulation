package com.example.garden_simulation.ui;

import com.example.garden_simulation.garden.temperature_system.TempControlSystem;
import javafx.geometry.Insets;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class TempController {

    private static final Logger logger = LogManager.getLogger(TempController.class);

    private final TempControlSystem tempControlSystem;
    private final GridPane grid;

    private int currentTemp;

    public TempController(TempControlSystem tempControlSystem, GridPane grid) {
        this.tempControlSystem = tempControlSystem;
        this.grid = grid;
        this.currentTemp = tempControlSystem.getTemperature();
    }

    /**
     * Called from UI or from GardenController when a temp event happens.
     */
    public void setTemperature(int temp) {
        logger.info("Temperature set to {}", temp);

        // Update the model temperature
        tempControlSystem.setTemperature(temp);

        // Update UI view of temp
        currentTemp = temp;
        showTemperatureEffect();
    }

    /**
     * Called by GardenController whenever the model temperature changed
     * (after tickHour() or tickDay()).
     */
    public void refreshTemperature() {
        currentTemp = tempControlSystem.getTemperature();
        showTemperatureEffect();
    }

    private void showTemperatureEffect() {
        // Base colors
        Color coldColor = Color.rgb(30, 144, 255);   // blue
        Color midColor  = Color.web("#006400");      // dark green
        Color hotColor  = Color.rgb(255, 22, 0);     // red

        Color background;


        if (tempControlSystem.isCooling()) {
            background = coldColor;
        } else if (tempControlSystem.isHeating()) {
            background = hotColor;
        } else {
            background = midColor;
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
        Spinner<Integer> tempSpinner = new Spinner<>(40, 120, currentTemp);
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
}
