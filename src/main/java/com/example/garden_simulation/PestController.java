package com.example.garden_simulation;

import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.plants.Plant;
import com.example.garden_simulation.garden.watering_system.WaterSystem;
import com.example.garden_simulation.ui_utilities.GradientProgressBar;
import javafx.collections.FXCollections;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import javafx.geometry.Insets;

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
            listView.setPrefSize(200, 150); // width x height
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
            if (selectedParasite != null && !selectedParasite.isEmpty()) {
                logger.info("Selected parasite to launch: {}", selectedParasite);
                launchPest(selectedParasite);

                // Update all affected plants' parasite bars
                for (Plant p : garden.getPlantsList()) {
                    if (p.attackedBy.contains(selectedParasite) ) {
                        GradientProgressBar bar = parasiteBars.get(p);
                        if (bar != null) {
                            logger.info("Launching pest" + " | " +gardenController.getParasiteColor(p) );

                            bar.setStyle("-fx-accent: " + gardenController.getParasiteColor(p) + ";");
                        }
                    }
                }
            }
        });
    }


    public void launchPest(String parasite){
        logger.info("Launching pest" + " | " +parasite);
        for(Plant plant: garden.getPlantsList()){
            List<String> pest=plant.getParasites();
            if(pest.contains(parasite)){
                logger.info("Plant: " + plant.getName() + " | " +" Parasite attacked"   );
                plant.killParasites(parasite);
                plant.setAffectedByParasite(parasite);
            }
        }
        logger.info("---------------------------------------------------------------------");
    }
}
