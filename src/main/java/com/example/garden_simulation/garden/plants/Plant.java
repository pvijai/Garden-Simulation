package com.example.garden_simulation.garden.plants;

import java.util.ArrayList;
import java.util.List;

public abstract class Plant {
    final private int x;
    final private int y;
    final private String name;
    final private List<String> parasites;
    public final List<String> attackedBy;
    private int moistureLevel;
    final private int waterRequirement;
    final private int minTemperature;
    final private int maxTemperature;
    private double heatIndex;

    public Plant(int x, int y, String name, List<String> parasites, int waterRequirement, int minTemperature, int maxTemperature) {
        this.x = x;
        this.y = y;
        this.name = name;
        this.parasites = parasites;
        this.waterRequirement = waterRequirement;
        this.minTemperature = minTemperature;
        this.maxTemperature = maxTemperature;
        this.moistureLevel = 0; //water plants once they are planted
        this.heatIndex = 1; //plant is initially unaffected by temperature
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

    public double getMoistureLevelIndex() {
        return (double)this.moistureLevel / this.waterRequirement;
    }
    public void setHeatIndex(double heatIndex) {this.heatIndex = heatIndex;}
    public double getHeatLevelIndex() {
        return heatIndex;
    }
    public double getParasiteIndex() { // 1 for attack free, 0 if attacked by all vulnerabilities
        if (parasites == null || parasites.isEmpty()) {
            return 1;
        }
        return 1 - (double)this.attackedBy.size() / this.parasites.size();
    }
    public double getHealthIndex() {  // 1 for completely healthy, 0 for dying
        double healthParam=Math.max(0,getMoistureLevelIndex() + getHeatLevelIndex() + getParasiteIndex());
        return healthParam/3;
    }
    // Return parasites affecting this plant
    public List<String> getActivePests() {
        return attackedBy;
    }

    // Mark a parasite as active on this plant
    public void setAffectedByParasite(String parasite) {
        if (!attackedBy.contains(parasite)) {
            attackedBy.add(parasite);
        }
    }

    // Remove parasite effect
    public void removeActiveParasite(String parasite) {
        attackedBy.remove(parasite);
    }
}
