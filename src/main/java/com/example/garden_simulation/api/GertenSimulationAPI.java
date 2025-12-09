package com.example.garden_simulation.api;

import com.example.garden_simulation.Schedular;
import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.pest_system.PestControlSystem;
import com.example.garden_simulation.garden.plants.Plant;
import com.example.garden_simulation.garden.temperature_system.TempControlSystem;
import com.example.garden_simulation.garden.watering_system.WaterSystem;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;


/// High level wrapper class for the garden simulation
/// This class wraps the core systems that are included in our {@link Garden} class.
/// The subsystems include {@link WaterSystem}, {@link PestControlSystem} and {@link TempControlSystem}.
/// It exposes simple methods that can be called from the script for continuous simulation
public class GertenSimulationAPI {

    private static final Logger logger = LogManager.getLogger(GertenSimulationAPI.class);

    private final Garden garden;
    private final WaterSystem waterSystem;
    private final PestControlSystem pestControlSystem;
    private final TempControlSystem tempControlSystem;
    private Schedular scheduler;
    private final AtomicInteger dayCounter = new AtomicInteger(0);
    private final Object dayLock = new Object();
    private volatile int currentDay = 0;

    /// Default constructor that creates an 8x8 garden grid and initializes all the systems
    /// useful for running a shell script simulation
    public GertenSimulationAPI() {
        this.garden = new Garden(8, 8);
        this.waterSystem = new WaterSystem(garden);
        this.pestControlSystem = new PestControlSystem(garden);
        this.tempControlSystem = new TempControlSystem(garden);
    }



    /// Initializes a garden, loads the plants from csv file and runs the first watering system pass
    /// Called once the simulation starts to get all the plants and systems up and running
    /// Starts the scheduler for the systems to run automatically
    public void initializeGarden() {
        logger.info("[API] initializeGarden() called");
        try {
        garden.initGarden();      // uses loadFromCsv()
        waterSystem.run();
        logger.info("Garden initialized with {} plants", garden.getPlantsList().size());

            startScheduler();
            logger.info("Simulation scheduler started - clock is now running");

        } catch (Exception e) {
            logger.error("Error initializing garden", e);
            logger.error("Exiting program... Critical error in garden initialization");
            System.exit(1); // exit the program if the garden initialization fails
        }
    }

    /**
     * Starts the simulation scheduler that handles hourly and daily updates.
     * This is called automatically by initializeGarden().
     */
    private void startScheduler() {
        // Stop existing scheduler if one is already running
        if (scheduler != null) {
            logger.warn("Stopping existing scheduler before starting new one - Instance: {}", scheduler.hashCode());
            scheduler.stop();
            scheduler = null; // Clear reference
            try {
                // Wait for the old scheduler to fully stop and executor to terminate
                Thread.sleep(500); // Increased wait time
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        logger.info("Getting singleton scheduler instance");
        scheduler = Schedular.getInstance();

        // Hourly tick: water consumption and temperature updates
        scheduler.setOnHourTick(() -> {
            try {
                waterSystem.tickHour();
                tempControlSystem.tickHour();
                logger.debug("Hourly tick: water consumption and temperature updates applied");
            } catch (Exception e) {
                logger.error("Error during hourly tick", e);
            }
        });

        // Daily tick: full daily maintenance cycle
        scheduler.setOnDayTick(() -> {
            try {
                int day = dayCounter.incrementAndGet();
                logger.info("=== Simulated Day {} begins ===", day);

                // Pest control (detect and treat parasites)
                boolean pestPresent = pestControlSystem.tickDay();
                if (pestPresent) {
                    logger.info("Daily pest control finished.");
                }

                // Watering system (automatic daily watering and emergency watering)
                waterSystem.tickDay();

                // Temperature system (recalculate heat indices)
                tempControlSystem.tickDay();

                // Update plants' consecutiveZeroHealthDays and check for death
                garden.tickDay();

                logger.info("=== Simulated Day {} end ===", day);

                // Notify waiting threads that a day has completed
                synchronized (dayLock) {
                    currentDay = day;
                    dayLock.notifyAll();
                }

                // After 24 days, automatically call getState() as per specification
                if (day == 24) {
                    logger.info("24 days completed - invoking getState()");
                    getState();
                }
            } catch (Exception e) {
                logger.error("Error during daily tick", e);
            }
        });

        scheduler.start();
    }

    /**
     * Stops the simulation scheduler.
     * Useful for cleanup when simulation is complete.
     */
    public void stopScheduler() {
        if (scheduler != null) {
            scheduler.stop();
            logger.info("Simulation scheduler stopped");
        }
    }

    /**
     * Waits for the scheduler to complete the specified day.
     * This is useful for synchronizing test scripts with the scheduler.
     *
     * @param targetDay The day number to wait for (1-based)
     * @param timeoutMillis Maximum time to wait in milliseconds
     * @return true if the day was reached, false if timeout occurred
     * @throws InterruptedException if the thread is interrupted
     */
    public boolean waitForDay(int targetDay, long timeoutMillis) throws InterruptedException {
        synchronized (dayLock) {
            long startTime = System.currentTimeMillis();
            while (currentDay < targetDay) {
                long remaining = timeoutMillis - (System.currentTimeMillis() - startTime);
                if (remaining <= 0) {
                    return false; // Timeout
                }
                dayLock.wait(remaining);
            }
            return currentDay >= targetDay;
        }
    }

    /// Returns a snapshot of the current plants, their water requirements and their vulnerabilities

    public Map<String, Object> getPlants() {
        logger.info("[API] getPlants() called");
        return garden.getPlants();
    }

    ///  Invokes raining simulation over all the plants in the garden
    /// @param amount The amount of water to add to each plant's moisture level
    public void rain(int amount) {
        logger.info("[API] rain({}) called", amount);
        try {
            waterSystem.rain(amount);
        } catch (Exception e) {
            logger.error("Error applying rain", e);
            // Continue operating even if rain fails
        }
    }

    /// Invokes a temperature change to the garden
    /// updates each plants heat index based on the new temperature and decides whether cooling or heating is required
    /// @param temp The temperature value in Fahrenheit to affect the garden
    public void temperature(int temp) {
        logger.info("[API] temperature({}) called", temp);
        try {
            tempControlSystem.setTemperature(temp);
            tempControlSystem.tickDay();
            logger.info("Temperature effects applied: {} F", temp);
        } catch (Exception e) {
            logger.error("Error applying temperature change", e);
            // Continue operating even if temperature change fails
        }
    }

    /// Invokes a parasite attack on the garden's plants
    /// @param parasite The name of the attacking parasite
    public void parasite(String parasite) {
        logger.info("[API] parasite({}) called", parasite);
        try {
            pestControlSystem.applyParasiteAttack(parasite);
        } catch (Exception e) {
            logger.error("Error applying parasite attack", e);
            // Continue operating even if parasite attack fails
        }
    }

    /// Dumps the current state of the garden to the console
    /// logs each plant's info including its name, healthIndex, moisture level, attacked Parasites and whether it's alive or dead
    public void getState() {
        logger.info("[API] getState() called – dumping garden state");
        try {
            logger.info("=== Garden State Snapshot ===");
            for (Plant p : garden.getPlantsList()) {
                try {
                    logger.info("Plant: {} | health={} | moisture={}/{} | attackedBy={} | dead={}",
                            p.getName(),
                            p.getHealthIndex(),
                            p.getMoistureLevel(),
                            p.getWaterRequirement(),
                            p.getAttackedBy(),
                            p.isDead()
                    );
                } catch (Exception e) {
                    logger.error("Error logging state for plant: {}", p != null ? p.getName() : "null", e);
                    // Continue with next plant
                }
            }
            logger.info("=== End Garden State Snapshot ===");
        } catch (Exception e) {
            logger.error("Error getting garden state", e);
            // Continue operating even if getState fails
        }
    }
}
