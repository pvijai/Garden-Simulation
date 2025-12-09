package com.example.garden_simulation.ui.utilities;

import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.plants.Plant;
import com.example.garden_simulation.garden.plants.PlantFactory;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.apache.logging.log4j.Logger;

/// The dialog that activated when adding a new plant to an empty plot in the garden
public class NewPlantDialog {

    private final Garden garden;
    private final Logger logger;
    private final Runnable refreshUi;

    public NewPlantDialog(Garden garden, Logger logger, Runnable refreshUi) {
        this.garden = garden;
        this.logger = logger;
        this.refreshUi = refreshUi;
    }

    /// Shows the add plant dialog to the user
    /// Activated when clicking on an empty garden plot
    public void showAddPlantDialog(int x, int y) {

        Dialog<Plant> dialog = new Dialog<>();
        dialog.setTitle("Add New Plant");
        dialog.setHeaderText("Choose plant type and subtype for (" + x + "," + y + ")");

        ButtonType addBtn =
                new ButtonType("Add Plant", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addBtn, ButtonType.CANCEL);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll(PlantFactory.getPlantTypes());
        typeBox.setPromptText("Select Type");

        ComboBox<String> subtypeBox = new ComboBox<>();
        subtypeBox.setPromptText("Select Subtype");
        subtypeBox.setDisable(true);

        // When type changes → populate subtypes
        typeBox.valueProperty().addListener((obs, oldV, newV) -> {
            subtypeBox.getItems().clear();
            if (newV != null) {
                subtypeBox.getItems().addAll(PlantFactory.getSubtypes(newV));
                subtypeBox.setDisable(false);
            } else {
                subtypeBox.setDisable(true);
            }
        });

        form.addRow(0, new Label("Type:"), typeBox);
        form.addRow(1, new Label("Subtype:"), subtypeBox);

        dialog.getDialogPane().setContent(form);

        Node okButton = dialog.getDialogPane().lookupButton(addBtn);
        okButton.setDisable(true);

        subtypeBox.valueProperty().addListener((obs, o, n) -> {
            okButton.setDisable(n == null || n.isBlank());
        });

        dialog.setResultConverter(btn -> {
            if (btn != addBtn) return null;
            String type = typeBox.getValue();
            String subtype = subtypeBox.getValue();
            if (type == null || subtype == null) return null;

            Plant plant = PlantFactory.create(type, subtype, x, y);
            if (plant == null) {
                logger.warn("Failed to create plant {} of type {}", subtype, type);
            }
            return plant;
        });

        dialog.showAndWait().ifPresent(plant -> {
            if (plant != null) {
                garden.putPlant(plant);
                logger.info("Added plant {} at ({},{})", plant.getName(), x, y);
                if (refreshUi != null) refreshUi.run();
            }
        });
    }

}
