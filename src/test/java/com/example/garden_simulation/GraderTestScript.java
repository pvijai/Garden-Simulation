package com.example.garden_simulation;

import com.example.garden_simulation.api.GertenSimulationAPI;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;

/**
 * Grader Test Script for Garden Simulation System
 * 
 * This script simulates exactly what the grader would use to test the system.
 * It follows the API specification from "Gardening System APIs.pdf":
 * 
 * <p><b>Operational Overview:</b></p>
 * <ul>
 *   <li>Upon calling initializeGarden(), the simulation's clock starts (beginning of first day)</li>
 *   <li>Each hour post-initialization represents a new day in the simulation</li>
 *   <li>A script randomly invokes rain(), temperature(), or parasite() every hour</li>
 *   <li>After 24 simulated hours (24 days), getState() is invoked to assess performance</li>
 *   <li>All events are logged to log.txt</li>
 * </ul>
 * 
 * <p><b>Usage:</b></p>
 * <pre>
 *   java -cp target/classes:target/dependency/* com.example.garden_simulation.GraderTestScript
 * </pre>
 * 
 * <p>Or run via Maven:</p>
 * <pre>
 *   mvn exec:java -Dexec.mainClass="com.example.garden_simulation.GraderTestScript"
 * </pre>
 * 
 * <p>Or compile and run directly:</p>
 * <pre>
 *   javac -cp "target/classes:target/dependency/*" src/test/java/com/example/garden_simulation/GraderTestScript.java
 *   java -cp "target/classes:target/dependency/*:src/test/java" com.example.garden_simulation.GraderTestScript
 * </pre>
 */
public class GraderTestScript {
    
    private static final Logger logger = LogManager.getLogger(GraderTestScript.class);
    
    public static void main(String[] args) {
        logger.info("========================================");
        logger.info("Grader Test Script - Garden Simulation");
        logger.info("========================================");
        
        try {
            // Create API instance
            GertenSimulationAPI api = new GertenSimulationAPI();
            logger.info("API instance created successfully");
            
            // Step 1: Initialize garden (this starts the simulation clock)
            logger.info("========================================");
            logger.info("Step 1: Initializing garden...");
            logger.info("========================================");
            api.initializeGarden();
            logger.info("Garden initialization complete. Simulation clock started.");
            
            // Step 2: Get initial plant information
            logger.info("========================================");
            logger.info("Step 2: Retrieving plant information...");
            logger.info("========================================");
            Map<String, Object> plants = api.getPlants();
            
            @SuppressWarnings("unchecked")
            List<String> plantNames = (List<String>) plants.get("plants");
            @SuppressWarnings("unchecked")
            List<Integer> waterRequirements = (List<Integer>) plants.get("waterRequirement");
            @SuppressWarnings("unchecked")
            List<List<String>> parasites = (List<List<String>>) plants.get("parasites");
            
            logger.info("Found {} plants in garden", plantNames.size());
            
            // Collect available parasites from plant vulnerabilities
            Set<String> availableParasites = new HashSet<>();
            for (List<String> plantParasites : parasites) {
                if (plantParasites != null) {
                    availableParasites.addAll(plantParasites);
                }
            }
            logger.info("Available parasites for testing: {}", availableParasites.size());
            List<String> parasiteList = new ArrayList<>(availableParasites);
            
            if (parasiteList.isEmpty()) {
                logger.warn("No parasites found in plant vulnerabilities. Parasite attacks will be skipped.");
            } else {
                logger.info("Sample parasites: {}", 
                    String.join(", ", parasiteList.subList(0, Math.min(5, parasiteList.size()))));
            }
            
            // Step 3: Simulate 24 days
            // The scheduler runs automatically - we wait for each day to complete
            // and then call a random event for that day
            logger.info("========================================");
            logger.info("Step 3: Starting 24-day simulation...");
            logger.info("Scheduler is running automatically");
            logger.info("Waiting for each day to complete, then invoking random event");
            logger.info("========================================");
            
            Random random = new Random();
            int rainEvents = 0;
            int temperatureEvents = 0;
            int parasiteEvents = 0;
            
            // Wait for first day to start (scheduler needs to complete initialization)
            logger.info("Waiting for scheduler to begin first day...");
            Thread.sleep(com.example.garden_simulation.Schedular.TICK_INTERVAL * 6 + 2000); // Wait for first day
            
            for (int day = 1; day <= 24; day++) {
                logger.info("--- Waiting for Day {} to complete ---", day);
                
                // Wait for the scheduler to complete this day
                // Each day = 6 ticks = 6 * TICK_INTERVAL milliseconds
                long dayTimeout = com.example.garden_simulation.Schedular.TICK_INTERVAL * 6 * 2; // 2x buffer for safety
                try {
                    boolean dayReached = api.waitForDay(day, dayTimeout);
                    if (!dayReached) {
                        logger.warn("Timeout waiting for day {} - continuing anyway", day);
                    }
                } catch (InterruptedException e) {
                    logger.error("Thread interrupted while waiting for day {}", day, e);
                    Thread.currentThread().interrupt();
                    break;
                }
                
                logger.info("--- Day {} completed - invoking random event ---", day);
                
                // Randomly select event type: 0 = rain, 1 = temperature, 2 = parasite
                //int eventType = random.nextInt(3);
                int eventType = 2;
                
                try {
                    switch (eventType) {
                        case 0 -> {
                            // Rain event
                            // Amount based on water requirements (5-20 range as per spec)
                            int rainAmount = 5 + random.nextInt(16); // 5-20
                            logger.info("Day {}: Invoking rain({})", day, rainAmount);
                            api.rain(rainAmount);
                            rainEvents++;
                        }
                        case 1 -> {
                            // Temperature event
                            // Range: 40-120°F as per API specification
                            int temperature = 40 + random.nextInt(81); // 40-120
                            logger.info("Day {}: Invoking temperature({})", day, temperature);
                            api.temperature(temperature);
                            temperatureEvents++;
                        }
                        case 2 -> {
                            // Parasite event
                            if (!parasiteList.isEmpty()) {
                                String parasiteName = parasiteList.get(random.nextInt(parasiteList.size()));
                                logger.info("Day {}: Invoking parasite(\"{}\")", day, parasiteName);
                                api.parasite(parasiteName);
                                parasiteEvents++;
                            } else {
                                logger.info("Day {}: Skipping parasite event (no parasites available)", day);
                                // Fallback to rain if no parasites
                                int rainAmount = 5 + random.nextInt(16);
                                logger.info("Day {}: Fallback - Invoking rain({})", day, rainAmount);
                                api.rain(rainAmount);
                                rainEvents++;
                            }
                        }
                    }
                    
                } catch (Exception e) {
                    logger.error("Error during day {} event", day, e);
                    // Continue with next day even if this one fails
                }
            }
            
            logger.info("========================================");
            logger.info("24-day simulation complete");
            logger.info("Event summary:");
            logger.info("  Rain events: {}", rainEvents);
            logger.info("  Temperature events: {}", temperatureEvents);
            logger.info("  Parasite events: {}", parasiteEvents);
            logger.info("========================================");
            
            // Step 4: Get final state after 24 days
            logger.info("========================================");
            logger.info("Step 4: Invoking getState() to assess performance...");
            logger.info("========================================");
            api.getState();
            logger.info("Final state logged successfully");
            
            // Step 5: Summary
            // Step 5: Stop scheduler (cleanup)
            logger.info("========================================");
            logger.info("Step 5: Stopping scheduler...");
            logger.info("========================================");
            api.stopScheduler();
            logger.info("Scheduler stopped");
            
            logger.info("========================================");
            logger.info("Test Script Completed Successfully");
            logger.info("========================================");
            logger.info("All events have been logged to log.txt");
            logger.info("Check log.txt for detailed results and garden state");
            logger.info("========================================");
            
        } catch (Exception e) {
            logger.error("Fatal error in grader test script", e);
            System.exit(1);
        }
    }
}

