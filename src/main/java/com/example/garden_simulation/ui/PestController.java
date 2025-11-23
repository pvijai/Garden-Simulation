package com.example.garden_simulation.ui;

import com.example.garden_simulation.GardenController;
import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.plants.Plant;
import com.example.garden_simulation.ui.utilities.GradientProgressBar;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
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
import java.util.Map;

public class PestController {
    private static final Logger logger = LogManager.getLogger(PestController.class);
    private GardenController gardenController;
    private Garden garden;
    private Map<Plant, GradientProgressBar> parasiteBars;
    public PestController(GardenController gardenController, Garden garden,Map<Plant, GradientProgressBar> parasiteBars) {
        this.gardenController = gardenController;
        this.garden=garden;
        this.parasiteBars=parasiteBars;
    }
    public void showParasiteDialog() {
        List<String> parasiteList = garden.parasiteDictionary;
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
                launchPest(selectedParasite);

                // Update all affected plants' parasite bars
                for (Plant p : garden.getPlantsList()) {
                    if (p.attackedBy.contains(selectedParasite) ) {
                        GradientProgressBar bar = parasiteBars.get(p);
                        if (bar != null) {
                            logger.info("Launching pest" + " | " + selectedParasite +" on plant: " + p.getName());
                        }
                    }
                }
            }
        });
    }
    public void playGasEffect() {
        if (!(gardenController.getGridPane().getParent() instanceof Pane parent)) return;

        Pane root = parent;
        Pane gasPane = new Pane();
        gasPane.setPrefSize(root.getWidth(), root.getHeight());
        gasPane.setStyle("-fx-background-color: rgba(128,128,128,0.3);");

        int puffCount = 30;
        for (int i = 0; i < puffCount; i++) {
            Circle puff = new Circle(50, Color.rgb(128,128,128,0.5));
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
    }

    public void launchPest(String parasite){
        for(Plant plant: garden.getPlantsList()){
            List<String> pest=plant.getParasites();
            if(pest.contains(parasite)){
                logger.info("Plant: " + plant.getName() + " | " +" Parasite attacked"   );
                plant.setAffectedByParasite(parasite);
            }
        }
        gardenController.refreshGrid(); // needed to show parasite attack effect on plants health
        logger.info("---------------------------------------------------------------------");
        // wait for 30 seconds before killing the parasite
        PauseTransition delay = new PauseTransition(Duration.seconds(10));
        delay.setOnFinished(e -> bugBombs(parasite));
        delay.play();
    }
    public void bugBombs(String parasite){
        logger.info("Yay!!Parasite has been killed" +" | " +parasite );
        for(Plant plant: garden.getPlantsList()){
            List<String> pest=plant.getParasites();
            if(pest.contains(parasite)){
                playGasEffect();
                plant.killParasites(parasite);
            }
        }

    }
}
