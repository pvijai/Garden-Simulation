package com.example.garden_simulation.ui;

import com.example.garden_simulation.garden.plants.Plant;
import javafx.scene.control.Alert;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class HealthMonitorController {
    private static final Logger logger = LogManager.getLogger(HealthMonitorController.class);

    private Plant p;
    public HealthMonitorController(Plant plant) {
        this.p = plant;
    }

    public void showInfo() {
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
