package com.example.garden_simulation.api;

import com.example.garden_simulation.garden.Garden;

import com.example.garden_simulation.garden.pest_system.PestControlSystem;
import com.example.garden_simulation.garden.plants.Plant;
import com.example.garden_simulation.garden.temperature_system.TempControlSystem;
import com.example.garden_simulation.garden.watering_system.WaterSystem;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.*;

public class GertenSimulationAPI {

    private static final Logger logger = LogManager.getLogger(GertenSimulationAPI.class);

    private final Garden garden;
    private final WaterSystem waterSystem;
    private final PestControlSystem pestControlSystem;
    private final TempControlSystem tempControlSystem;

    public GertenSimulationAPI() {
        this.garden = new Garden(8, 8);
        this.waterSystem = new WaterSystem(garden);
        this.pestControlSystem = new PestControlSystem(garden);
        this.tempControlSystem = new TempControlSystem(garden);
    }
    public GertenSimulationAPI(Garden garden, WaterSystem waterSystem, PestControlSystem pestControlSystem, TempControlSystem tempControlSystem) {
        this.garden = garden;
        this.waterSystem = waterSystem;
        this.pestControlSystem = pestControlSystem;
        this.tempControlSystem = tempControlSystem;
    }


    public void initializeGarden() {
        logger.info("[API] initializeGarden() called");
        garden.initGarden();      // uses loadFromCsv()
        waterSystem.run();
        logger.info("Garden initialized with {} plants", garden.getPlantsList().size());
    }

    public Map<String, Object> getPlants() {
        logger.info("[API] getPlants() called");
        return garden.getPlants();
    }

    public void rain(int amount) {
        logger.info("[API] rain({}) called", amount);
        waterSystem.rain(amount);
    }

    public void temperature(int temp) {
        logger.info("[API] temperature({}) called", temp);

        tempControlSystem.applyTemperatureEffect(temp);

        logger.info("Temperature effects applied: {} F", temp);
    }


    public void parasite(String parasite) {
        logger.info("parasite({}) called", parasite);

        pestControlSystem.applyParasiteAttack(parasite);
    }


    public void getState() {
        logger.info("[API] getState() called – dumping garden state");
        logger.info("=== Garden State Snapshot ===");
        for (Plant p : garden.getPlantsList()) {
            logger.info("Plant: {} | health={} | moisture={}/{} | attackedBy={} | dead={}",
                    p.getName(),
                    p.getHealthIndex(),
                    p.getMoistureLevel(),
                    p.getWaterRequirement(),
                    p.getAttackedBy(),
                    p.isDead()
            );
        }
        logger.info("=== End Garden State Snapshot ===");
    }
}
