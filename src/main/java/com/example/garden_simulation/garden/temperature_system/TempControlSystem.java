package com.example.garden_simulation.garden.temperature_system;

import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.plants.Plant;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TempControlSystem {
    private static final Logger logger = LogManager.getLogger(TempControlSystem.class);

    private final Garden garden;

    private boolean heat;

    private boolean cool;

    private int targetTemp;

    private int currentTemp;

    public TempControlSystem(Garden garden) {
        this.garden = garden;
        this.heat = false;
        this.cool = false;
        this.targetTemp = 0;
        this.currentTemp = 0;
    }

    public int getCurrentTemp() {
        return currentTemp;
    }

    public boolean isHeat() {
        return heat;
    }

    public boolean isCool() {
        return cool;
    }

    public int getTargetTemp() {
        return targetTemp;
    }

    public void applyTemperatureEffect(int temp) {
        this.currentTemp = temp;

        int tooCold = 0;
        int tooHot = 0;

        int minTemp = 0;
        int maxTemp = Integer.MAX_VALUE;

        for (Plant p : garden.getPlantsList()) {
            minTemp = Math.max(minTemp, p.getMinTemperature());
            maxTemp = Math.min(maxTemp, p.getMaxTemperature());

            if (temp < p.getMinTemperature()) {
                logger.info("Plant {} below minimum temperature ({}°F)",
                        p.getName(), p.getMinTemperature());
                p.setHeatIndex(Math.max(p.getHeatLevelIndex() - (1.0 / 3.0), 0.0));
                tooCold++;
            } else if (temp > p.getMaxTemperature()) {
                logger.info("Plant {} above maximum temperature ({}°F)",
                        p.getName(), p.getMaxTemperature());
                p.setHeatIndex(Math.max(p.getHeatLevelIndex() - (1.0 / 3.0), 0.0));
                tooHot++;
            } else {
                logger.info("Plant {} within acceptable temperature range: ({}°F, {}°F)",
                        p.getName(), p.getMinTemperature(), p.getMaxTemperature());
                p.setHeatIndex(Math.min(p.getHeatLevelIndex() + (1.0 / 3.0), 1.0));
            }
        }

        logger.info("Applied temperature effects for {}°F", temp);
        logger.info("{} plants were under their minimum temperature", tooCold);
        logger.info("{} plants were above their maximum temperature", tooHot);

        if (tooCold > tooHot) {
            heat = true;
            cool = false;
            targetTemp = minTemp;
        } else if (tooHot > tooCold) {
            cool = true;
            heat = false;
            targetTemp = maxTemp;
        } else {
            heat = false;
            cool = false;
            logger.info("The garden does not need temperature control at this time.");
        }

        logger.info("---------------------------------------------------------------------");
    }

}
