package com.example.garden_simulation.garden.watering_system;

import com.example.garden_simulation.GardenController;
import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.plants.Plant;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WaterSystem {
    private static final Logger logger = LogManager.getLogger(WaterSystem.class);

    private Garden garden;
    public WaterSystem(Garden garden) {
        this.garden = garden;
    }
    public void run(){
        logger.info("Watering all plants based on the watering requirements at the start of the day");

        for(Plant plant: garden.getPlantsList()){
            if(plant.getMoistureLevel() < plant.getWaterRequirement()){
                plant.increaseMoistureLevel(plant.getWaterRequirement() - plant.getMoistureLevel());
            }
        }

    }

    //water plants based on "getPlantWaterRequirements" method
    public void waterDryPlants() {
        logger.info("Auto water dry plants");

        for (Plant plant : garden.getPlantsList()) {
            if (plant == null) continue;

            if (plant.getMoistureLevel() < plant.getWaterRequirement() ) {
                logger.info("Plant: " + plant.getName() +" "+"Water requirement: " + plant.getWaterRequirement() + " "+" Moisture level before watering: " + plant.getMoistureLevel() + "");

                int waterNeeded = plant.getWaterRequirement() - plant.getMoistureLevel();
                if (waterNeeded > 0) {
                    plant.increaseMoistureLevel(waterNeeded);
                    logger.info("Auto-watered plant: " + plant.getName());
                }
            }
            logger.info("Plant: " + plant.getName() + " " +" Moisture level after Watering: "  + " "+plant.getMoistureLevel() + "");

        }
    }

    //when rain is detected
    public void waterByRain() {
        logger.info("Hey!! It is raining");

    }
}
