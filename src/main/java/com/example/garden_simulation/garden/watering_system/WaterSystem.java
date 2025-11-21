package com.example.garden_simulation.garden.watering_system;

import com.example.garden_simulation.GardenController;
import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.plants.Plant;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import javafx.application.Platform;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class WaterSystem {
    private static final Logger logger = LogManager.getLogger(WaterSystem.class);

    private final Garden garden;

    // Background scheduler (non-blocking)
    private ScheduledExecutorService scheduler;

    // A scheduled future handler for each scheduled job
    private ScheduledFuture<?> tickHandleWaterConsumption;
    private ScheduledFuture<?> tickHandleWaterRunning;

    // To refresh UI after each tick
    private Runnable onTickUi;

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

    // Non-blocking consumption; called by background scheduler
    private void consumeWater() {
        // snapshot to avoid concurrent modification if plants are added/removed while ticking
        List<Plant> plants = new ArrayList<>(garden.getPlantsList());
        for (Plant plant : plants) {
            int perTick = Math.max(1, plant.getWaterRequirement() / 6); // 6 equal parts; at least 1
            int available = Math.max(0, plant.getMoistureLevel());
            int consume = Math.min(perTick, available);
            if (consume > 0) {
                plant.decreaseMoistureLevel(consume);
            }
        }
        logger.debug("Per-tick water consumption (1/6 requirement) applied");

        // Optional UI update or other action on JavaFX thread
        if (onTickUi != null) {
            Platform.runLater(onTickUi);
        }

    }

    // Start background ticking
    public synchronized void startConsumption() {
        if (scheduler == null || scheduler.isShutdown()) {
            scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "WaterSystem-Tick");
                t.setDaemon(true);
                return t;
            });
        }

        //change to 10 minutes to consume 1/6 water per plant for simulation
        tickHandleWaterConsumption = scheduler.scheduleAtFixedRate(
            this::safeWaterConsumptionTick, 0, 10, TimeUnit.SECONDS
        );
        //change to 60 minutes to simulate daily sprinklers running for simulation
        tickHandleWaterRunning = scheduler.scheduleAtFixedRate(
                this::safeWaterRunTick, 0, 60, TimeUnit.SECONDS
        );
        logger.info("Started water consumption in background");
    }

    // Stop background ticking
    public synchronized void stopThread() {
        if (tickHandleWaterConsumption != null) {
            tickHandleWaterConsumption.cancel(false);
            tickHandleWaterConsumption = null;
        }
        if (tickHandleWaterRunning != null) {
            tickHandleWaterRunning.cancel(false);
            tickHandleWaterRunning = null;
        }
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
            scheduler = null;
        }
        logger.info("Stopped water consumption");
    }

    // set a UI update runnable to be executed on JavaFX thread after each tick
    public void setOnTickUi(Runnable onTickUi) {
        this.onTickUi = onTickUi;
    }

    // Protect tick against unexpected exceptions
    private void safeWaterConsumptionTick() {
        try {
            consumeWater();
        } catch (Throwable t) {
            logger.error("Error during water consumption tick", t);
        }
    }
    // Protect tick against unexpected exceptions

    private void safeWaterRunTick() {
        try {
            run();
        } catch (Throwable t) {
            logger.error("Error during running water sprinklers", t);
        }
    }
    //water plants based on "getPlantWaterRequirements" method
    public void waterDryPlants() {
        logger.info("Auto water dry plants");

        for (Plant plant : garden.getPlantsList()) {
            if (plant == null) continue;

            if (plant.getMoistureLevel() < plant.getWaterRequirement() ) {
                logger.info("Plant: " + plant.getName() +" "+"Water requirement: " + plant.getWaterRequirement() + " "+" Moisture level before watering: " + plant.getMoistureLevel() );

                int waterNeeded = plant.getWaterRequirement() - plant.getMoistureLevel();
                if (waterNeeded > 0) {
                    plant.increaseMoistureLevel(waterNeeded);
                    logger.info("Auto-watered plant: " + plant.getName());
                }
            }
            logger.info("Plant: " + plant.getName() + " " +" Moisture level after Watering: "  + " "+plant.getMoistureLevel() );

        }
    }

    //when rain is detected
    public void waterByRain(int rainIntensity) {
        logger.info("Hey!! It is raining");
        for(Plant plant: garden.getPlantsList()){
                plant.increaseMoistureLevel(plant.getMoistureLevel()+rainIntensity);
            logger.info("Plant: " + plant.getName() + " " +" Moisture level after Raining: "  + " "+plant.getMoistureLevel() +" "+"Water requirement: " + plant.getWaterRequirement() );

        }
        }

}
