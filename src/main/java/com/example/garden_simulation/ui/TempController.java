package com.example.garden_simulation.ui;

import com.example.garden_simulation.GardenController;
import com.example.garden_simulation.Schedular;
import com.example.garden_simulation.garden.temperature_system.TempControlSystem;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/// Handles UI elements related to temperature.
public class TempController {

    private static final Logger logger = LogManager.getLogger(TempController.class);

    private final TempControlSystem tempControlSystem;
    private final GridPane grid;
    private int currentTemp;

    public TempController(TempControlSystem tempControlSystem, GridPane grid) {
        this.tempControlSystem = tempControlSystem;
        this.grid = grid;
    }

    /// Sets the temperature of the garden and passes it to the temp control system
    /// Shows the effect of the temperature in the UI
    public void setTemperature(int temp) {
        logger.info("Temperature set to {}", temp);

        // Update the model temperature immediately
        currentTemp = temp;
        tempControlSystem.setTemperature(temp);
        tempControlSystem.tickDay();

        // Show the temperature in the UI background
        showTemperatureEffect();
    }

    /// Refreshes the temperature from the control system
    public void refreshTemperature() {
        currentTemp = tempControlSystem.getTemperature();
        showTemperatureEffect();
    }

    /// Shows the temperature effect in the UI
    /// Changes the background to blue if cooling or red if heating
    /// Leaves the background as the default color if nothing is happening
    private void showTemperatureEffect() {

        // Base colors
        Color coldColor = Color.rgb(30, 144, 255);   // blue
        Color midColor  = Color.web("#006400");      // dark green
        Color hotColor  = Color.rgb(255, 22, 0);     // red

        Color background;

        // Clamp to [40, 120] for visual purposes
        int temp = Math.max(40, Math.min(120, currentTemp));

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

    /// Shows the dialog in the UI that allows the user to manually set the temperature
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
}
