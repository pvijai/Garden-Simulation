package com.example.garden_simulation.garden.temperature_system;

import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.plants.Plant;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/// Handles plant effects related to temperature and changing the temperature of the garden.
public class TempControlSystem {
    private static final Logger logger = LogManager.getLogger(TempControlSystem.class);

    private static final int TEMP_TICK = 10;

    private final Garden garden;

    private boolean heat;

    private boolean cool;

    private int targetTemp;

    private int currentTemp;

    public TempControlSystem(Garden garden) {
        this.garden = garden;
        this.heat = false;
        this.cool = false;
        this.targetTemp = 75;
        this.currentTemp = 75;
    }

    /// Gets if heating is currently happening
    public boolean isHeating() {
        return heat;
    }

    /// Gets if cooling is currently happening
    public boolean isCooling() {
        return cool;
    }

    /// Gets the current temperature of the garden
    public int getTemperature() {
        return currentTemp;
    }

    /// Sets the temperature of the garden
    public void setTemperature(int temp) {
        this.currentTemp = temp;
    }

    /// Heats or cools the garden based on internal fields
    /// Stops heating or cooling if target temperature is reached
    public void tickHour() {
        if (heat) {
            logger.info("Heating up the garden...");
            currentTemp += Math.min(TEMP_TICK, targetTemp - currentTemp);
            logger.info("New temperature: {}, Target temperature: {}", currentTemp, targetTemp);
            if (currentTemp >= targetTemp) {
                logger.info("Target temperature reached. Heating Stopped.");
                heat = false;
                refreshAllPlants();
            }
        } else if (cool)  {
            logger.info("Cooling down the garden...");
            currentTemp -= Math.min(TEMP_TICK, currentTemp - targetTemp);
            logger.info("New temperature: {}, Target temperature: {}", currentTemp, targetTemp);
            if (currentTemp <= targetTemp) {
                logger.info("Target temperature reached. Cooling Stopped.");
                cool = false;
                refreshAllPlants();
            }
        }
    }

    /// Resets all plant's heat indices to 1
    private void refreshAllPlants() {
        for (Plant p : garden.getPlantsList()) {
            p.refreshHeatIndex();
        }
    }

    /// Starts heating or cooling the garden based on the current temperature
    /// Called at the start of each day and when the temperature of the garden is changed
    public void tickDay() {
        int tooCold = 0;
        int tooHot = 0;

        int minTemp = 0;
        int maxTemp = Integer.MAX_VALUE;

        for (Plant p : garden.getPlantsList()) {
            minTemp = Math.max(minTemp, p.getMinTemperature());
            maxTemp = Math.min(maxTemp, p.getMaxTemperature());

            if (currentTemp < p.getMinTemperature()) {
                p.decrementHeatIndex();
                tooCold++;
            } else if (currentTemp > p.getMaxTemperature()) {
                p.decrementHeatIndex();
                tooHot++;
            } else {
                p.refreshHeatIndex();
            }
        }

        logger.info("Applied temperature effects for {}°F", currentTemp);
        logger.info("{} plants were under their minimum temperature", tooCold);
        logger.info("{} plants were above their maximum temperature", tooHot);

        if (tooCold > tooHot && !heat) {
            heat = true;
            cool = false;
            targetTemp = minTemp;
            logger.info("Heating started.");
        } else if (tooHot > tooCold && !cool) {
            cool = true;
            heat = false;
            targetTemp = maxTemp;
            logger.info("Cooling started.");
        } else if (!heat && !cool){
            logger.info("The garden does not need temperature control at this time.");
        }
        logger.info("-----------------------------------------------------------");
    }

}
