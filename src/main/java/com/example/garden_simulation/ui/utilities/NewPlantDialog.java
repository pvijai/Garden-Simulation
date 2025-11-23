package com.example.garden_simulation.ui.utilities;

import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.plants.Plant;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.apache.logging.log4j.Logger;

public class NewPlantDialog {

    private final Garden garden;
    private final Logger logger;
    private final Runnable refreshUi;

    public NewPlantDialog(Garden garden, Logger logger, Runnable refreshUi) {
        this.garden = garden;
        this.logger = logger;
        this.refreshUi = refreshUi;
    }

    public void showAddPlantDialog(int x, int y) {

        Dialog<Plant> dialog = new Dialog<>();
        dialog.setTitle("Add New Plant");
        dialog.setHeaderText("Enter plant information for spot (" + x + "," + y + ")");

        ButtonType addBtn =
                new ButtonType("Add Plant", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addBtn, ButtonType.CANCEL);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        TextField nameField = new TextField();

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Flower", "Tree", "Bush", "Grass");
        typeBox.setValue("Flower");

        Spinner<Integer> waterSpinner =
                new Spinner<>(6, 40, 10); // min 6 to simplify visualization
        waterSpinner.setEditable(true);

        Spinner<Integer> minTempSpinner =
                new Spinner<>(30, 100, 50);
        minTempSpinner.setEditable(true);

        Spinner<Integer> maxTempSpinner =
                new Spinner<>(40, 120, 85);
        maxTempSpinner.setEditable(true);

        TextField parasitesField = new TextField();
        parasitesField.setPromptText("semicolon separated");

        form.addRow(0, new Label("Name:*"), nameField);
        form.addRow(1, new Label("Type:"), typeBox);
        form.addRow(2, new Label("Water/day:"), waterSpinner);
        form.addRow(3, new Label("Min Temp (F):"), minTempSpinner);
        form.addRow(4, new Label("Max Temp (F):"), maxTempSpinner);
        form.addRow(5, new Label("Parasites:"), parasitesField);

        dialog.getDialogPane().setContent(form);

        // Disable add button until name is typed
        Node okButton = dialog.getDialogPane().lookupButton(addBtn);
        okButton.setDisable(true);
        nameField.textProperty().addListener((obs, oldV, newV) ->
                okButton.setDisable(newV.trim().isEmpty())
        );

        dialog.setResultConverter(btn -> {
            if (btn == addBtn) {
                String name = nameField.getText().trim();
                String type = typeBox.getValue();
                int waterReq = waterSpinner.getValue();
                int minT = minTempSpinner.getValue();
                int maxT = maxTempSpinner.getValue();
                String parasites = parasitesField.getText().trim(); // may be empty

                // Add new parasites to the master dictionary
                if (!parasites.equalsIgnoreCase("none") && !parasites.isEmpty()) {
                    String[] parasiteArray = parasites.split(";");
                    for (String parasite : parasiteArray) {
                        parasite = parasite.trim();
                        if (!parasite.isEmpty() && !garden.parasiteDictionary.contains(parasite)) {
                            logger.info("Adding new parasite vulnerability "+ parasite +" to parasites dictionary");
                            garden.parasiteDictionary.add(parasite);
                        }
                    }
                }

                return garden.createPlantFromInput(
                        name, type, waterReq,
                        minT, maxT, parasites,
                        x, y
                );
            }
            return null;
        });

        dialog.showAndWait().ifPresent(plant -> {
            // Put plant into the garden grid
            garden.putPlant(plant);
            logger.info("Added plant {} at ({},{})", plant.getName(), x, y);
            if (refreshUi != null) refreshUi.run();
        });
    }
}
