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
        for(Plant plant: garden.getPlantsList()){
            if(plant.getMoistureLevel() < plant.getWaterRequirement()){
                plant.increaseMoistureLevel(plant.getWaterRequirement() - plant.getMoistureLevel());
            }
        }

    }

    //water plants based on "getPlantWaterRequirements" method
    public void waterAllPlants(int waterAmount) {
        logger.info("Manually watering all plants");

        for (Plant p : garden.getPlantsList()) {
            if (p == null) continue;

            int remainingWater = p.getWaterRequirement() - p.getMoistureLevel();
            if (remainingWater > 0) {
                int actualWater = Math.min(waterAmount, remainingWater);
                p.increaseMoistureLevel(actualWater);
            }
        }
    }
}
