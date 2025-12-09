package com.example.garden_simulation.garden.plants.succulents;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.Plant;
import com.example.garden_simulation.garden.plants.Validator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

/// Intermediate class containing constraints unique to all types of succulents in the garden
/// Subclasses of succulent must have fields within the constraints to be valid
public abstract class Succulent extends Plant {
    private static final String ICON_PATH = "/icon/succulent.png";

    private static final Logger logger = LogManager.getLogger(Succulent.class);

    private static final int MIN_WATER_REQUIREMENT = 3;
    private static final int MAX_WATER_REQUIREMENT = 6;
    private static final int MIN_MIN_TEMPERATURE = 45;
    private static final int MAX_MIN_TEMPERATURE = 55;
    private static final int MIN_MAX_TEMPERATURE = 90;
    private static final int MAX_MAX_TEMPERATURE = 110;

    public Succulent(int x, int y, String name, List<Pest> parasites, int waterRequirement, int minTemperature, int maxTemperature, String notes) {
        super(x, y, name, parasites, waterRequirement, minTemperature, maxTemperature, ICON_PATH, notes);
        setMaxSurvivalDays(8);
    }

    /// Ensures a succulent has valid values based on the constraint fields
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
