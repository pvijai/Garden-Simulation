package com.example.garden_simulation.garden.watering_system;

import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.plants.Plant;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import javafx.application.Platform;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/// Handles all water logic in the system including sprinklers, raining and water consumption of plants
/// Performs daily water sprinklers' passes over all the plants
/// Consumes water on each UI time tick
/// Applies rainfall simulation
public class WaterSystem {
    private static final Logger logger = LogManager.getLogger(WaterSystem.class);

    private final Garden garden;


    // To refresh UI after each tick
    private Runnable onTickUi;

    // To count days by consumption of water
    private Runnable onConsumptionTick;


    public WaterSystem(Garden garden) {
        this.garden = garden;
    }
    public void run(){
        logger.info("Watering all plants based on the watering requirements");

        for(Plant plant: garden.getPlantsList()){
            if(plant.getMoistureLevel() < plant.getWaterRequirement()){
                plant.increaseMoistureLevel(plant.getWaterRequirement() - plant.getMoistureLevel());
            }
        }

    }

    // 1 hour should represent 1 full day in real life
    // tick hour represents simulated 4 hours
    // 1 simulated hour should be run in 10 minutes
    public void tickHour() {
        logger.info("Consuming 1/6th of water per plant (hourly tick)");

        List<Plant> plants = new ArrayList<>(garden.getPlantsList());
        for (Plant plant : plants) {
            int perTick = Math.max(1, plant.getWaterRequirement() / 6);
            int available = Math.max(0, plant.getMoistureLevel());
            int consume = Math.min(perTick, available);
            if (consume > 0) {
                plant.decreaseMoistureLevel(consume);
            }
            logger.info("{} | moisture={} | requirement={}",
                    plant.getName(), plant.getMoistureLevel(), plant.getWaterRequirement());
        }
        logger.info("---------------------------------------------------------------------");

        if (onConsumptionTick != null) {
            Platform.runLater(onConsumptionTick);
        }
        if (onTickUi != null) {
            Platform.runLater(onTickUi);
        }
    }
    public void tickDay() {
        logger.info("Daily watering actions: sprinklers + dryness check");

        // Once per day: run sprinklers to top plants up to requirement
        run();

        // Once per day: auto-water plants that are extremely dry
        autoWaterLowPlants();
    }

    // set a UI update runnable to be executed on JavaFX thread after each tick
    public void setOnTickUi(Runnable onTickUi) {
        this.onTickUi = onTickUi;
    }
    public void setOnConsumptionTick(Runnable r) {
        this.onConsumptionTick = r;
    }

    private void autoWaterLowPlants() {
        logger.info("Checking for dry plants...");

        for (Plant plant : garden.getPlantsList()) {
            if (plant == null) continue;

            if (plant.getMoistureLevel() <=2) {
                int waterNeeded = plant.getWaterRequirement() - plant.getMoistureLevel();
                logger.info("Auto-watering " + plant.getName() + " | moisture=" + plant.getMoistureLevel() + " | Water requirement=" + plant.getWaterRequirement());
                plant.increaseMoistureLevel(waterNeeded);
            }
        }
        logger.info("---------------------------------------------------------------------");
        if (onTickUi != null) {
            Platform.runLater(onTickUi);
        }
    }

    //when rain is detected
    public void rain(int rainIntensity) {
        logger.info("Hey!! It is raining");
        for(Plant plant: garden.getPlantsList()){
                plant.increaseMoistureLevel(rainIntensity);
            logger.info("Plant: " + plant.getName() + " | " +" Moisture level after Raining: "  + " | "+plant.getMoistureLevel() +" | "+"Water requirement: " + plant.getWaterRequirement() );

        }
        logger.info("---------------------------------------------------------------------");
    }



}
