package com.example.garden_simulation.ui;

import com.example.garden_simulation.garden.plants.Plant;
import javafx.scene.control.Alert;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/// Controls the plant health monitoring for a single plant
public class HealthMonitorController {
    private static final Logger logger = LogManager.getLogger(HealthMonitorController.class);

    private Plant p;
    public HealthMonitorController(Plant plant) {
        this.p = plant;
    }

    /// Shows plant status for when the user clicks on an occupied garden plot
    public void showInfo() {
        logger.info("Showing health info for plant {}", p.getName());
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText("Health Info for " + p.getName());
        final String attackedBy = p.attackedBy.isEmpty() ? "None" : p.attackedBy.toString();
        final String notes = p.getNotes().isEmpty() ? "" : "Notes: " + p.getNotes();
        alert.setContentText(
                "Moisture: " + p.getMoistureLevel() + "/" + p.getWaterRequirement() + "\n" +
                        "Vulnerabilities: " + p.getParasites() + "\n" +
                        "AttackedBy: " + attackedBy + "\n" +
                        "Heat Index: " + p.getHeatLevelIndex() + "\n"+
                        "Health Index: " + p.getHealthIndex() +"\n"+
                        "Days with zero health: "+ p.getConsecutiveZeroHealthDays() +"\n"+
                        "Max survival days: "+ p.getMaxSurvivalDays() +"\n"+
                        "Dead: " + p.isDead() +"\n\n"+
                        notes
        );
        alert.show();
    }
}
