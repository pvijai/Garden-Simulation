package com.example.garden_simulation.garden;

import com.example.garden_simulation.RainController;
import com.example.garden_simulation.garden.plants.Plant;
import javafx.scene.control.Alert;
import javafx.scene.paint.Color;
import javafx.scene.paint.Color;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class HealthMonitor {
    private static final Logger logger = LogManager.getLogger(HealthMonitor.class);

    private Plant plant;
    public HealthMonitor(Plant plant) {
        this.plant = plant;
    }

    public void showInfo(Plant p) {
        logger.info("Showing health info for plant " + p.getName());
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(p.getName());
        alert.setContentText(
                "Moisture: " + p.getMoistureLevel() + "/" + p.getWaterRequirement() + "\n" +
                        "Vulnerabilities: " + p.getParasites() + "\n" +
                        "AttackedBy: " + p.getAttackedBy() + "\n" +
                        "Health Index: " + p.getHealthIndex()
        );
        alert.show();
    }
}
