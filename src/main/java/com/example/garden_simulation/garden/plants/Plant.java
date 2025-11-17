package com.example.garden_simulation.garden.plants;

import java.util.ArrayList;
import java.util.List;

public abstract class Plant {
    final private int x;
    final private int y;
    final private String name;
    final private List<String> parasites;
    private final List<String> attackedBy;
    private int moistureLevel;
    final private int waterRequirement;

    final private int minTemperature;
    final private int maxTemperature;

    public Plant(int x, int y, String name, List<String> parasites, int waterRequirement, int minTemperature, int maxTemperature) {
        this.x = x;
        this.y = y;
        this.name = name;
        this.parasites = parasites;
        this.waterRequirement = waterRequirement;
        this.minTemperature = minTemperature;
        this.maxTemperature = maxTemperature;
        this.moistureLevel = 0; //water plants once they are planted
        this.attackedBy = new ArrayList<>(); //all plants start healthy
    }
    public int getX() {
        return x;
    }
    public int getY() {
        return y;
    }

    public String getName() {
        return name;
    }

    public List<String> getParasites() {
        return parasites;
    }

    public int getMoistureLevel() {
        return moistureLevel;
    }

    public int getWaterRequirement() {
        return waterRequirement;
    }

    public int getMinTemperature() {
        return minTemperature;
    }

    public int getMaxTemperature() {
        return maxTemperature;
    }
    public void increaseMoistureLevel(int amount) {
        this.moistureLevel += amount;
    }
    public void decreaseMoistureLevel(int amount) {
        this.moistureLevel -= amount;
    }
    public List<String> getAttackedBy() {
        return attackedBy;
    }
    public void addParasiteAttack(List<String> attackedBy) {
        this.attackedBy.addAll(attackedBy);
    }
    public void addParasiteAttack(String attackedBy) {
        this.attackedBy.add(attackedBy);
    }
    public void killParasites(List<String> parasites) {
        this.attackedBy.removeAll(parasites);
    }
    public void killParasites(String parasite) {
        this.attackedBy.remove(parasite);
    }
    public void printPlantHealth() {
        System.out.println(this.name + " has " + this.moistureLevel+" / " + this.waterRequirement + " moisture level" );
    }

    public double getMoistureLevelIndex() {
        return (double)this.moistureLevel / this.waterRequirement;
    }
    public double getHeatLevelIndex() {
        return 0;
    }
    public double getParasiteIndex() {
        return 1 - (double)this.attackedBy.size() / this.parasites.size();
    }
    public double getHealthIndex() {
        return (getMoistureLevelIndex() + getHeatLevelIndex() + getParasiteIndex()) / 3;
    }
}
