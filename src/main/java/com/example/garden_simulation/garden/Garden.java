package com.example.garden_simulation.garden;
import com.example.garden_simulation.garden.plants.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/// The Garden object contains all information about the plants within the garden
public class Garden {
    private static final Logger logger = LogManager.getLogger(Garden.class);
    private final int width;
    private final int length;
    private final Plant[][] gardenPlants;

    public Garden(int width, int length) {
        this.width = width;
        this.length = length;
        this.gardenPlants = new Plant[width][length];
    }

    /// Loads the garden plants from the predefined CSV file
    public void loadFromCsv() throws IOException {
        logger.info("Loading plants...");
        try (BufferedReader br = Files.newBufferedReader(Path.of("src/main/java/com/example/garden_simulation/garden/plants/plants.csv"))) {
            String line;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] f = line.split(",");

                if (f.length < 3) {
                    throw new IOException("Invalid CSV row, expected 3 columns: " + line);
                }
                String name = f[0].trim();

                int x = Integer.parseInt(f[1].trim());
                int y = Integer.parseInt(f[2].trim());

                Plant plant = PlantFactory.create(name, x, y);
                if (plant == null) {
                    logger.warn("Skipping plant '{}' at ({}, {}) due to creation failure", name, x, y);
                    continue;
                }
                gardenPlants[x][y] = plant;
            }
        }
    }

    /// Returns the 2-dimensional array representing the grid of plants in the garden
    public Plant[][] getGardenPlants() {
        return gardenPlants;
    }

    /// Returns a list of all the plant names in the garden as strings
    public List<String> getPlantNames() {
        List<String> plantNames = new ArrayList<>();
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < length; j++) {
                if (gardenPlants[i][j] != null) {
                    plantNames.add(gardenPlants[i][j].getName());
                }
            }
        }
        return plantNames;
    }

    /// Returns a list of each plant's water requirement currently in the garden
    public List<Integer> getPlantWaterRequirements(){
        List<Integer> plantWaterRequirements = new ArrayList<>();
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < length; j++) {
                if (gardenPlants[i][j] != null) {
                    plantWaterRequirements.add(gardenPlants[i][j].getWaterRequirement());
                }
            }
        }
        return plantWaterRequirements;
    }

    /// Returns a list of each plant's parasite vulnerabilities currently in the garden
    public List<List<String>> getPlantParasites(){
        List<List<String>> plantParasites = new ArrayList<>();
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < length; j++) {
                if (gardenPlants[i][j] != null) {
                    plantParasites.add(gardenPlants[i][j].getParasiteNames());
                }
            }
        }
        return plantParasites;
    }

    /// Initializes the garden from the predefined CSV file
    /// Also catches any possible exceptions
    public void initGarden() {
        try {
            loadFromCsv();
        } catch (IOException e) {
            logger.error("Error in loading CSV file: {}", e.getMessage(), e);
            // Continue operating even if CSV loading fails - garden may be empty or partially loaded
        } catch (Exception e) {
            logger.error("Unexpected error initializing garden", e);
            logger.error("Exiting program... Critical error in garden initialization");
            System.exit(1); // exit the program if the garden initialization fails
        }
    }

    /// Returns the map of plant information as defined by the required API
    public Map<String, Object> getPlants(){
        Map<String, Object> map = new HashMap<>();
        map.put("plants", getPlantNames());
        map.put("waterRequirement", getPlantWaterRequirements());
        map.put("parasites", getPlantParasites());
        return map;
    }

    /// Returns a list of the plants in the garden
    public List<Plant> getPlantsList() {
        List<Plant> plants = new ArrayList<>();
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < length; j++) {
                if (gardenPlants[i][j] != null) {
                    plants.add(gardenPlants[i][j]);
                }
            }
        }
        return plants;
    }

    /// Inserts a plant into the garden at its defined (x, y) coordinates
    public void putPlant(Plant plant) {
        gardenPlants[plant.getX()][plant.getY()] = plant;
    }

    /// Updates each plant at the beginning of the day and logs if any plants have died
    public void tickDay() {
        for (Plant p : getPlantsList()) {
            p.updateDaily();
            if (p.isDead()) {
                logger.info("Plant {} has died (health was zero for more than {} days)", p.getName(), p.getMaxSurvivalDays());
            }
        }
    }


     /// Logs the current state of all plants in the garden.
     /// This method dumps detailed information about each plant including health, moisture, parasites, and death status.
    public void getState() {
        logger.info("=== Garden State Snapshot ===");
        try {
            for (Plant p : getPlantsList()) {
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
