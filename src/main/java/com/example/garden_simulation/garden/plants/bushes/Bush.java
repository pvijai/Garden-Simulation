package com.example.garden_simulation.garden.plants.bushes;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.Plant;
import com.example.garden_simulation.garden.plants.Validator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

/// Intermediate class containing constraints unique to all types of bushes in the garden
/// Subclasses of bush must have fields within the constraints to be valid
public abstract class Bush extends Plant {
    private static final String ICON_PATH = "/icon/bush.png";

    private static final Logger logger = LogManager.getLogger(Bush.class);

    private static final int MIN_WATER_REQUIREMENT = 10;
    private static final int MAX_WATER_REQUIREMENT = 30;
    private static final int MIN_MIN_TEMPERATURE = 20;
    private static final int MAX_MIN_TEMPERATURE = 55;
    private static final int MIN_MAX_TEMPERATURE = 75;
    private static final int MAX_MAX_TEMPERATURE = 95;

    public Bush(int x, int y, String name, List<Pest> parasites, int waterRequirement, int minTemperature, int maxTemperature, String notes) {
        super(x, y, name, parasites, waterRequirement, minTemperature, maxTemperature, ICON_PATH, notes);
        setMaxSurvivalDays(4);
    }

    /// Ensures a bush has valid values based on the constraint fields
    public static boolean isValid(String name, int water, int minT, int maxT) {
        try {
            Validator.validate(name, water, minT, maxT, MIN_WATER_REQUIREMENT, MAX_WATER_REQUIREMENT, MIN_MIN_TEMPERATURE, MAX_MIN_TEMPERATURE, MIN_MAX_TEMPERATURE, MAX_MAX_TEMPERATURE);
            return true;
        } catch (IllegalArgumentException e) {
            logger.error(e.getMessage());
            return false;
        }
    }
}