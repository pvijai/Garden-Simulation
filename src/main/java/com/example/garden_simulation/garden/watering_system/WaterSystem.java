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
    private ScheduledFuture<?> tickHandleDrynessCheck;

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

    // Non-blocking consumption; called by background scheduler
    private void consumeWater() {
        // snapshot to avoid concurrent modification if plants are added/removed while ticking
        logger.info("Consuming 1/6th of water per plant");

        List<Plant> plants = new ArrayList<>(garden.getPlantsList());
        for (Plant plant : plants) {
            int perTick = Math.max(1, plant.getWaterRequirement() / 6); // 6 equal parts; at least 1
            int available = Math.max(0, plant.getMoistureLevel());
            int consume = Math.min(perTick, available);
            if (consume > 0) {
                plant.decreaseMoistureLevel(consume);
            }
            logger.info(plant.getName() + " | moisture=" + plant.getMoistureLevel() + " | Water requirement=" + plant.getWaterRequirement());

        }
        logger.info("---------------------------------------------------------------------");
        logger.debug("Per-tick water consumption (1/6 requirement) applied");

        if (onConsumptionTick != null) {
            Platform.runLater(onConsumptionTick);
        }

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

        // 10 minutes to consume 1/6 water per plant for simulation. 60 minutes will simulate one full day
        tickHandleWaterConsumption = scheduler.scheduleAtFixedRate(
            this::safeWaterConsumptionTick, 0, 10, TimeUnit.MINUTES
        );
        // 60 minutes to simulate daily sprinklers running for simulation
        tickHandleWaterRunning = scheduler.scheduleAtFixedRate(
                this::safeWaterRunTick, 0, 60, TimeUnit.MINUTES
        );
        logger.info("Started water consumption in background");

        //checks every 20 minutes, (simulated 8 hours) if the moisture level is below 2 units
        tickHandleDrynessCheck = scheduler.scheduleAtFixedRate(
                this::safeDrynessCheckTick,
                0,
                20, TimeUnit.MINUTES
        );
        logger.info("Sprinkler system runs every minute");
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

        if (tickHandleDrynessCheck != null) {
            tickHandleDrynessCheck.cancel(false);
            tickHandleDrynessCheck = null;
        }
        logger.info("Stopped sprinkler");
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
   //sprinkler system
   private void safeDrynessCheckTick() {
       try {
           autoWaterLowPlants();
       } catch (Throwable t) {
           logger.error("Error during dryness check tick", t);
       }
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
    public void waterByRain(int rainIntensity) {
        logger.info("Hey!! It is raining");
        for(Plant plant: garden.getPlantsList()){
                plant.increaseMoistureLevel(rainIntensity);
            logger.info("Plant: " + plant.getName() + " | " +" Moisture level after Raining: "  + " | "+plant.getMoistureLevel() +" | "+"Water requirement: " + plant.getWaterRequirement() );

        }
        logger.info("---------------------------------------------------------------------");
        }
    // reduce moisture for overwatered plants
    // should we remove this? how can it happen in real life?
    // Maybe just not watering the plants after rain is enough
    public void removeExcessWater() {
        logger.info("Remove excess water from plants which are overwatered by rainfall");

        for (Plant plant : garden.getPlantsList()) {
            if (plant.getMoistureLevel() > plant.getWaterRequirement()) {
                int excess = plant.getMoistureLevel() - plant.getWaterRequirement();
                plant.decreaseMoistureLevel(excess);
                logger.info("Plant: " + plant.getName() + " | " +" Moisture level "  + " "+plant.getMoistureLevel() +" | "+"Water requirement: " + plant.getWaterRequirement() );

            }

        }
        logger.info("---------------------------------------------------------------------");

    }

    public void setOnConsumptionTick(Runnable r) {
        this.onConsumptionTick = r;
    }

}
