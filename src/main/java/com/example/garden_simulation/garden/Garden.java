package com.example.garden_simulation.garden;
import com.example.garden_simulation.garden.plants.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Garden {
    private final int width;
    private final int length;
    private final Plant[][] garden;
    public Garden(int width, int length) {
        this.width = width;
        this.length = length;
        this.garden = new Plant[width][length];
    }


    public Plant[][] loadFromCsv() throws IOException {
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

                switch (type) {
                    case "Tree":
                        garden[x][y] = new Tree(x,y,name, parasites, requiredWaterPerDay, minTemp, maxTemp);
                        break;
                    case "Flower":
                        garden[x][y] = new Flower(x,y,name, parasites, requiredWaterPerDay, minTemp, maxTemp);
                        break;
                    case "Bush":
                        garden[x][y] = new Bush(x,y,name, parasites, requiredWaterPerDay, minTemp, maxTemp);
                        break;
                    case "Grass":
                        garden[x][y] = new Grass(x,y,name, parasites, requiredWaterPerDay, minTemp, maxTemp);
                        break;
                }
            }
        }
        return garden;
    }

    public List<String> getPlantNames() {
        List<String> plantNames = new ArrayList<>();
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < length; j++) {
                if (garden[i][j] != null) {
                    plantNames.add(garden[i][j].getName());
                }
            }
        }
        return plantNames;
    }
    public List<Integer> getPlantWaterRequirements(){
        List<Integer> plantWaterRequirements = new ArrayList<>();
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < length; j++) {
                if (garden[i][j] != null) {
                    plantWaterRequirements.add(garden[i][j].getWaterRequirement());
                }
            }
        }
        return plantWaterRequirements;
    }
    //water plants based on "getPlantWaterRequirements" method
    public void waterAllPlants(int waterAmount) {
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < length; j++) {
                Plant p = garden[i][j];
                if (p != null) {
                    int remainingWater = p.getWaterRequirement() - p.getMoistureLevel();
                    if (remainingWater > 0) {
                        int actualWater = Math.min(waterAmount, remainingWater);
                        p.increaseMoistureLevel(actualWater);
                    }
                }
            }
        }
    }

    public List<List<String>> getPlantParasites(){
        List<List<String>> plantParasites = new ArrayList<>();
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < length; j++) {
                if (garden[i][j] != null) {
                    plantParasites.add(garden[i][j].getParasites());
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
        return this.garden;
    }
    public void printGarden() {
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < length; j++) {
                if (garden[i][j] != null) {
                    System.out.print(garden[i][j].getName() + " ");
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
                if (garden[i][j] != null) {
                    plants.add(garden[i][j]);
                }
            }
        }
        return plants;
    }
}
