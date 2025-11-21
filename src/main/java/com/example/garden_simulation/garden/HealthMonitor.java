package com.example.garden_simulation.garden;

import com.example.garden_simulation.garden.plants.Plant;
import javafx.scene.control.Alert;
import javafx.scene.paint.Color;
import javafx.scene.paint.Color;

public class HealthMonitor {
    private Plant plant;
    public HealthMonitor(Plant plant) {
        this.plant = plant;
    }

    public void showInfo(Plant p) {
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
