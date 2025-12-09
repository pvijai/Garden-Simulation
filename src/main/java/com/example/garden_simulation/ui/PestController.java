package com.example.garden_simulation.ui;

import com.example.garden_simulation.GardenController;
import com.example.garden_simulation.garden.pest_system.PestControlSystem;
import com.example.garden_simulation.garden.pest_system.PestRegistry;
import javafx.animation.ParallelTransition;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.collections.FXCollections;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.ListView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import javafx.geometry.Insets;
import javafx.scene.paint.Color;
import java.util.List;
import javafx.application.Platform;

/// Controls the UI elements related to the Pest Control System
public class PestController {
    private static final Logger logger = LogManager.getLogger(PestController.class);

    private final PestControlSystem pestControlSystem;
    private final GardenController gardenController;

    public PestController(GardenController gardenController, PestControlSystem pestControlSystem) {
        this.gardenController = gardenController;
        this.pestControlSystem = pestControlSystem;
    }

    /// Helper method to capitalize words in parasite dialog box
    private String capitalizeWords(String input) {
        String[] words = input.toLowerCase().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (!w.isEmpty()) {
                sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1)).append(" ");
            }
        }
        return sb.toString().trim();
    }

    /// Shows the dialog allowing a user to simulate a parasite attack in the garden
    public void showParasiteDialog() {
        List<String> parasiteList =
                PestRegistry.PEST_CONTROL_MAP.keySet().stream()
                        .map(p -> capitalizeWords(p.toString()))
                        .toList();
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Parasites");
        dialog.setHeaderText("Select a Parasite to launch in the Garden");

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        VBox content = new VBox(10);
        content.setPadding(new Insets(10));

        if (parasiteList.isEmpty()) {
            content.getChildren().add(new javafx.scene.control.Label("No parasites found."));
        } else {
            ListView<String> listView = new ListView<>(FXCollections.observableArrayList(parasiteList));
            listView.getSelectionModel().setSelectionMode(javafx.scene.control.SelectionMode.SINGLE);
            listView.setPrefSize(200, 150);
            content.getChildren().add(listView);

            dialog.setResultConverter(button -> {
                if (button == ButtonType.OK) {
                    return listView.getSelectionModel().getSelectedItem();
                }
                return null;
            });
        }

        dialog.getDialogPane().setContent(content);

        dialog.showAndWait().ifPresent(selectedParasite -> {
            if (!selectedParasite.isEmpty()) {
                logger.info("Selected parasite to launch: {}", selectedParasite);

                // apply parasites
                int countPlantsAffected = pestControlSystem.applyParasiteAttack(selectedParasite);
                if (countPlantsAffected > 0)
                {
                    logger.info("{} plants affected by parasite {}", countPlantsAffected, selectedParasite);
                    // refresh grid to reflect changes
                    gardenController.refreshGrid();
                }else {
                    logger.info("No plants affected by parasite {}", selectedParasite);
                    logger.info("-----------------------------------------------------------");
                }
            }
        });
    }

    /// Plays the gas effect showing that a pesticide was disseminated and a parasite was killed
    public void playGasEffect() {
        Platform.runLater(() -> {
        if (!(gardenController.getGridPane().getParent() instanceof Pane parent)) return;

        Pane root = parent;
        Pane gasPane = new Pane();
        gasPane.setPrefSize(root.getWidth(), root.getHeight());
        gasPane.setStyle("-fx-background-color: rgba(128,128,128,0.3);");

        int puffCount = 30;
        for (int i = 0; i < puffCount; i++) {
            Circle puff = new Circle(50, Color.rgb(40, 40, 40, 0.8));
            puff.setTranslateX(Math.random() * root.getWidth());
            puff.setTranslateY(Math.random() * root.getHeight());
            gasPane.getChildren().add(puff);

            ScaleTransition scale = new ScaleTransition(Duration.seconds(4 + Math.random()*2), puff);
            scale.setFromX(0.5);
            scale.setFromY(0.5);
            scale.setToX(4 + Math.random()*2);
            scale.setToY(4 + Math.random()*2);

            FadeTransition fade = new FadeTransition(Duration.seconds(4 + Math.random()*2), puff);
            fade.setFromValue(0.4);
            fade.setToValue(0.0);

            puff.setTranslateX(Math.random() * root.getWidth());
            puff.setTranslateY(Math.random() * root.getHeight());
            puff.translateYProperty().set(puff.getTranslateY());
            javafx.animation.TranslateTransition drift = new javafx.animation.TranslateTransition(Duration.seconds(4 + Math.random()*2), puff);
            drift.setByY(-100 - Math.random()*100);

            ParallelTransition pt = new ParallelTransition(scale, fade, drift);
            pt.setOnFinished(e -> gasPane.getChildren().remove(puff));
            pt.play();
        }

        root.getChildren().add(gasPane);

        FadeTransition fadeOut = new FadeTransition(Duration.seconds(5), gasPane);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setOnFinished(e -> root.getChildren().remove(gasPane));
        fadeOut.play();
        });
    }

    /// Initiates pest control on all pests in the garden
    public void startPestTreatment() {
        logger.info("Gardener controlls all the pests in the Garden");
        pestControlSystem.clearAllActiveParasites();
        gardenController.refreshGrid();
    }
}
