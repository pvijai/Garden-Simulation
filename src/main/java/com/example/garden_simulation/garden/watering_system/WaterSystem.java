package com.example.garden_simulation.garden.watering_system;

import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.plants.Plant;

public class WaterSystem {
    final private Garden garden;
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


}
