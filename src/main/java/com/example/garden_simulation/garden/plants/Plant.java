package com.example.garden_simulation.garden.plants;

import com.example.garden_simulation.garden.pest_system.Pest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

/// Base abstract class representing all plants that will be created in the garden.
/// Each plant has:
/// 1. A fixed (x,y) position in our garden grid
/// 2. A plant name to make the logs more readable e.g.: "Sunflower", "Oak", "Daisy"
/// 3. A list of parasites it's vulnerable to.
/// 4. A list of parasites it's currently infected with.
/// 5. Its current moisture level, represented by an integer for simplicity.
/// 6. Its daily water requirement that's needed to survive.
/// 7. Its minimum and maximum acceptable temperature
/// 8. Its internal heat index to show how it's coping with the outside temperature.
/// 9. A flag to show whether it's alive or dead
/// 10. A string to represent the path to it's icon image
public abstract class Plant {
    private static final Logger logger = LogManager.getLogger(Plant.class);
    
    final private int x;
    final private int y;
    final private String name;
    final private List<Pest> parasites;
    public final List<Pest> attackedBy;
    private double moistureLevel;
    final private int waterRequirement;
    final private int minTemperature;
    final private int maxTemperature;
    private double heatIndex;
    private int consecutiveZeroHealthDays = 0;

    private int maxSurvivalDays = 2;
    private final String iconPath;
    private double healthIndex;
    private final String notes;
    private double sprinklerAmount;

    public Plant(int x, int y, String name, List<Pest> parasites, int waterRequirement, int minTemperature, int maxTemperature, String iconPath, String notes) {
        this.x = x;
        this.y = y;
        this.name = name;
        this.parasites = parasites;
        this.waterRequirement = waterRequirement;
        this.minTemperature = minTemperature;
        this.maxTemperature = maxTemperature;
        this.moistureLevel = 0; //plant starts with no moisture, water plants once they are planted
        this.heatIndex = 1; //plant is initially unaffected by temperature
        this.attackedBy = new ArrayList<>(); //all plants start healthy and uninfected
        this.iconPath = iconPath;
        this.notes = notes;
        this.healthIndex = 1;
        this.sprinklerAmount = 0;
    }

    /// plant's x coordinate in the grid
    public int getX() {
        return x;
    }

    /// plant's y coordinate in the grid
    public int getY() {
        return y;
    }

    /// Returns plants name
    public String getName() {
        return name;
    }

    /// Returns a list of parasites this plant is vulnerable to
    public List<Pest> getParasites() {
        return parasites;
    }

    /// Returns the names of the parasites this plant is vulnerable to
    /// as a list of strings
    public List<String> getParasiteNames() {
        return parasites.stream().map(Pest::toString).toList();
    }

    /// Returns current moisture level of the plant
    public double getMoistureLevel() {
        return moistureLevel;
    }

    /// Returns plant's daily water requirement
    public int getWaterRequirement() {
        return waterRequirement;
    }

    /// Returns plant's minimum acceptable temperature
    public int getMinTemperature() {
        return minTemperature;
    }

    /// Returns plant's maximum acceptable temperature
    public int getMaxTemperature() {
        return maxTemperature;
    }

    /// Increases the plant's moisture level by a given amount
    /// @param amount Integer amount to raise plant's moisture level
    public void increaseMoistureLevel(double amount) {
        this.moistureLevel += amount;
    }

    /// Decreases the plant's moisture level by a given amount
    /// @param amount Integer amount to decrease plant's moisture level
    public void decreaseMoistureLevel(double amount) {
        if (this.moistureLevel - amount < 0) {
            this.moistureLevel = 0;
        }else{
            this.moistureLevel -= amount;
        }
    }

    /// Returns a list of parasites that are currently infecting this plant
    public List<Pest> getAttackedBy() {
        return attackedBy;
    }

    /// Returns the names of the parasites this plant is being attacked by
    /// as a list of strings
    public List<String> getAttackedByStrings() {
        return attackedBy.stream().map(Pest::toString).toList();
    }

    /// Removes a parasite from the list of parasites infecting this plant
    /// @param parasite String name of the parasite to remove
    public void killParasites(String parasite) {
        this.attackedBy.remove(Pest.getPestFromName(parasite));
    }

    /// Marks a parasite as active on this plant
    /// @param parasite String name of the parasite to set active on the plant
    public void setAffectedByParasite(String parasite) {
        final Pest pest = Pest.getPestFromName(parasite);
        if (!attackedBy.contains(pest)) {
            attackedBy.add(pest);
        }
    }

    /// Returns a normalized value between 0 and 1 representing plant's moisture health
    public double getMoistureLevelIndex() {
        return Math.min(this.moistureLevel / this.waterRequirement, 1);
    }

    /// Reduces plant's internal heat index
    public void decrementHeatIndex() {
        this.heatIndex -= 1.0 / 3.0;
    }

    /// Resets plants' internal heat index to 1
    public void refreshHeatIndex() {
        this.heatIndex = 1;
    }

    /// Returns plant's internal heat index'
    public double getHeatLevelIndex() {
        return heatIndex;
    }

    /// Returns a normalized value between 0 and 1 representing plant's health
    /// The higher the value, the healthier the plant
    /// 1 for attack free, 0 if attacked by all vulnerabilities
    /// if the plant doesn't have any vulnerabilities, Its index will always be one.
    public double getParasiteIndex() {
        if (parasites == null || parasites.isEmpty()) { // essential for non zero division
            return 1;
        }
        return 1 - (double)this.attackedBy.size() / this.parasites.size();
    }

    /// Returns a normalized value between 0 and 1 representing plant's overall health'
    /// Depends on all moisture level, heat index and parasiteIndex
    /// Health index is 1 for a completely healthy plant and zero for a dying plant.
    public double getHealthIndex() {  // 1 for completely healthy, 0 for dying
        return healthIndex;
    }

    /// Updates the number of days the plant consumed with zero health level
    public void updateDaily() {
        if(isDead()) return;
        if(getMoistureLevelIndex() == 1 && getHeatLevelIndex() == 1 && getParasiteIndex() == 1){
            healthIndex = 1;
            consecutiveZeroHealthDays = 0;
            return;
        }
        healthIndex -= (1 - getMoistureLevelIndex()) / 3;
        healthIndex -= (1 - getHeatLevelIndex()) / 3;
        healthIndex -= (1 - getParasiteIndex()) / 3;
        healthIndex = Math.max(0, healthIndex);
        double h = getHealthIndex();
        if (h <= 0.0)
        {
            consecutiveZeroHealthDays++;
            logger.warn("Plant {} is dying! Consecutive Zero Health Days: {} | moistureIndex={} | heatIndex={} | parasiteIndex={}",
                    name, consecutiveZeroHealthDays, getMoistureLevelIndex(), getHeatLevelIndex(), getParasiteIndex());
        }
        else {
            consecutiveZeroHealthDays = 0;
        }


    }

    /// Returns true if the plant is dead, which happens if it had spent more days with zero health than it's allotted survival
    public boolean isDead() {
        return consecutiveZeroHealthDays >= maxSurvivalDays;
    }

    /// Returns the path where the plants icon image is saved
    public String getIconPath() {
        return iconPath;
    }

    /// Returns notes to be shown in plant details
    public String getNotes() {
        return notes;
    }

    /// Gets the amount of sprinkler effect needed in the UI
    public double getSprinklerAmount() {
        return sprinklerAmount;
    }

    /// Sets the amount of sprinkler effect needed in the UI
    public void setSprinklerAmount(double sprinklerAmount) {
        this.sprinklerAmount = sprinklerAmount;
    }

    /// Sets the maximum number of days that the plant can survive at 0 health
    public void setMaxSurvivalDays(int maxSurvivalDays) {
        this.maxSurvivalDays = maxSurvivalDays;
    }

    /// Gets the maximum number of days that the plant can survive at 0 health
    public int getMaxSurvivalDays() {
        return maxSurvivalDays;
    }

    /// Gets the number of days in a row that the plant has been at 0 health
    public int getConsecutiveZeroHealthDays() {
        return consecutiveZeroHealthDays;
    }
}
