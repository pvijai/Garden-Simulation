package com.example.garden_simulation.garden.temperature_system;

import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.plants.Plant;
import javafx.application.Platform;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 */
public class TempControlSystem {
    private static final Logger logger = LogManager.getLogger(TempControlSystem.class);

    private static final int TEMP_TICK = 10;

    private final Garden garden;

    private boolean heat;

    private boolean cool;

    private int targetTemp;

    private int currentTemp;

    private Runnable onTickUi;

    public TempControlSystem(Garden garden) {
        this.garden = garden;
        this.heat = false;
        this.cool = false;
        this.targetTemp = 75;
        this.currentTemp = 75;
    }

    public boolean isHeating() {
        return heat;
    }

    public boolean isCooling() {
        return cool;
    }

    public int getTemperature() {
        return currentTemp;
    }

    public void setTemperature(int temp) {
        this.currentTemp = temp;
    }

    public void setOnTickUi(Runnable onTickUi) {
        this.onTickUi = onTickUi;
    }

    public void tickHour() {
        if (heat) {
            logger.info("Heating up the garden...");
            currentTemp += TEMP_TICK;
            logger.info("New temperature: {}, Target temperature: {}", currentTemp, targetTemp);
            if (currentTemp >= targetTemp) {
                logger.info("Target temperature reached. Heating Stopped.");
                heat = false;
                refreshAllPlants();
            }
        } else if (cool)  {
            logger.info("Cooling down the garden...");
            currentTemp -= TEMP_TICK;
            logger.info("New temperature: {}, Target temperature: {}", currentTemp, targetTemp);
            if (currentTemp <= targetTemp) {
                logger.info("Target temperature reached. Cooling Stopped.");
                cool = false;
                refreshAllPlants();
            }
        }
        if (onTickUi != null) {
            Platform.runLater(onTickUi);
        }
    }

    private void refreshAllPlants() {
        for (Plant p : garden.getPlantsList()) {
            p.refreshHeatIndex();
        }
    }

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

        if (tooCold > tooHot && heat == false) {
            heat = true;
            cool = false;
            targetTemp = minTemp;
            logger.info("Heating started.");
        } else if (tooHot > tooCold && cool == false) {
            cool = true;
            heat = false;
            targetTemp = maxTemp;
            logger.info("Cooling started.");
        } else if (!heat && !cool){
            heat = false;
            cool = false;
            logger.info("The garden does not need temperature control at this time.");
        }
        if (onTickUi != null) {
            Platform.runLater(onTickUi);
        }
        logger.info("-----------------------------------------------------------");
    }

}
