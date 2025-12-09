package com.example.garden_simulation.garden.watering_system;

import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.plants.Plant;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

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

    public WaterSystem(Garden garden) {
        this.garden = garden;
    }

    /// Waters all plants based on moisture level and water requirements
    public void run(){
        logger.info("Watering all plants based on the watering requirements");

        for(Plant plant: garden.getPlantsList()){
            if(plant.getMoistureLevel() < plant.getWaterRequirement()){
                double waterNeeded = plant.getWaterRequirement() - plant.getMoistureLevel();
                plant.increaseMoistureLevel(waterNeeded);
                plant.setSprinklerAmount(waterNeeded);
            }
        }
    }

    /// 1 hour should represent 1 full day in real life
    /// tick hour represents simulated 4 hours
    /// 1 simulated hour should be run in 10 minutes
    public void tickHour() {
        logger.info("Consuming 1/6th of water per plant");

        List<Plant> plants = new ArrayList<>(garden.getPlantsList());
        for (Plant plant : plants) {
            double perTickWaterToConsume =  (double) plant.getWaterRequirement() / 6;
                plant.decreaseMoistureLevel(perTickWaterToConsume);

//            logger.info("{} | moisture={} | requirement={}",
//                    plant.getName(), plant.getMoistureLevel(), plant.getWaterRequirement());
        }
      //  logger.info("---------------------------------------------------------------------");

    }

    /// Runs at the start of each day: replenishes all plant's water levels
    public void tickDay() {
        logger.info("Daily watering actions: sprinklers + dryness check");

        // Once per day: run sprinklers to top plants up to requirement
        run();

        // Once per day: auto-water plants that are extremely dry
        autoWaterLowPlants();
    }

    /// Waters extremely dry plants based on moisture level and water requirements
    private void autoWaterLowPlants() {
        logger.info("Checking for dry plants...");

        for (Plant plant : garden.getPlantsList()) {
            if (plant == null) continue;

            if (plant.getMoistureLevel() <=2) {
                double waterNeeded = plant.getWaterRequirement() - plant.getMoistureLevel();
                logger.info("Auto-watering " + plant.getName() + " | moisture=" + plant.getMoistureLevel() + " | Water requirement=" + plant.getWaterRequirement());
                plant.increaseMoistureLevel(waterNeeded);
            }
        }
        logger.info("---------------------------------------------------------------------");
    }

    /// Simulates a rain event
    public void rain(int rainIntensity) {
        logger.info("Hey!! It is raining");
        for(Plant plant: garden.getPlantsList()){
                plant.increaseMoistureLevel(rainIntensity);
            logger.info("Plant: " + plant.getName() + " | " +" Moisture level after Raining: "  + " | "+plant.getMoistureLevel() +" | "+"Water requirement: " + plant.getWaterRequirement() );

        }
        logger.info("---------------------------------------------------------------------");
    }



}
