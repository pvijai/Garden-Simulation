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

public class Garden {
    private static final Logger logger = LogManager.getLogger(Garden.class);
    private final int width;
    private final int length;
    private final Plant[][] gardenPlants;
    public List<String> parasiteDictionary;
    public Plant[][] getGardenPlants() {
        return gardenPlants;
    }

    public Garden(int width, int length) {
        this.width = width;
        this.length = length;
        parasiteDictionary=new ArrayList<>();
        this.gardenPlants = new Plant[width][length];
    }

    public void loadFromCsv() throws IOException {
        logger.info("Loading plants...");
        try (BufferedReader br = Files.newBufferedReader(Path.of("src/main/java/com/example/garden_simulation/garden/plants/plants.csv"))) {
            String line;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] f = line.split(",");

                if (f.length < 8) {
                    throw new IOException("Invalid CSV row, expected 8 columns: " + line);
                }
                int x = Integer.parseInt(f[0].trim());
                int y = Integer.parseInt(f[1].trim());
                String name = f[2].trim();
                String type = f[3].trim();
                int requiredWaterPerDay = Integer.parseInt(f[4].trim());
                int minTemp = Integer.parseInt(f[5].trim());
                int maxTemp = Integer.parseInt(f[6].trim());
                String parasitesString = f[7].trim();
                List<String> parasites = parasitesString.equalsIgnoreCase("none")
                        ? new ArrayList<>() :
                        List.of(parasitesString.split(";"));

                // Add each parasite only if not already in the dictionary
                for (String parasite : parasites) {
                    parasite = parasite.trim();
                    if (!parasite.isEmpty() && !parasiteDictionary.contains(parasite)) {
                        parasiteDictionary.add(parasite);
                    }
                }
                switch (type) {
                    case "Tree":
                        gardenPlants[x][y] = new Tree(x,y,name, parasites, requiredWaterPerDay, minTemp, maxTemp);
                        break;
                    case "Flower":
                        gardenPlants[x][y] = new Flower(x,y,name, parasites, requiredWaterPerDay, minTemp, maxTemp);
                        break;
                    case "Bush":
                        gardenPlants[x][y] = new Bush(x,y,name, parasites, requiredWaterPerDay, minTemp, maxTemp);
                        break;
                    case "Grass":
                        gardenPlants[x][y] = new Grass(x,y,name, parasites, requiredWaterPerDay, minTemp, maxTemp);
                        break;
                }
            }
        }
    }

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

    public List<List<String>> getPlantParasites(){
        List<List<String>> plantParasites = new ArrayList<>();
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < length; j++) {
                if (gardenPlants[i][j] != null) {
                    plantParasites.add(gardenPlants[i][j].getParasites());
                }
            }
        }
        return plantParasites;
    }

    public void initGarden() {
        try {
            loadFromCsv();

        } catch (IOException e) {
            System.out.println("Error in loading CSV file: " + e.getMessage());
        }
    }
    public Map<String, Object> getPlants(){
        Map<String, Object> map = new HashMap<>();
        map.put("plants", getPlantNames());
        map.put("waterRequirements", getPlantWaterRequirements());
        map.put("parasites", getPlantParasites());
        return map;
    }
    public Plant[][] getGardenArray() {
        return this.gardenPlants;
    }
    public void printGarden() {
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < length; j++) {
                if (gardenPlants[i][j] != null) {
                    System.out.print(gardenPlants[i][j].getName() + " ");
                } else {
                    System.out.print("    ");
                }
            }
            System.out.println();
        }
    }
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

    public Plant createPlantFromInput(
            String name, String type, int waterReq,
            int minTemp, int maxTemp, String parasites,
            int x, int y
    ) {
        List<String> parasitesList = new ArrayList<>();
        if (!parasites.isEmpty() && !parasites.equalsIgnoreCase("none")) {
            for (String p : parasites.split(";")) {
                String t = p.trim();
                if (!t.isEmpty()) parasitesList.add(t);
            }
        }

        return switch (type.toLowerCase()) {
            case "flower" -> new Flower(x, y, name, parasitesList, waterReq, minTemp, maxTemp);
            case "tree" -> new Tree(x, y, name, parasitesList, waterReq, minTemp, maxTemp);
            case "bush" -> new Bush(x, y, name, parasitesList, waterReq, minTemp, maxTemp);
            case "grass" -> new Grass(x, y, name, parasitesList, waterReq, minTemp, maxTemp);
            default -> throw new IllegalArgumentException("Unknown plant type: " + type);
        };
    }

    public void putPlant(Plant plant) {
        gardenPlants[plant.getX()][plant.getY()] = plant;
    }
}
