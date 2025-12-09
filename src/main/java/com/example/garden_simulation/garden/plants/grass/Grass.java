package com.example.garden_simulation.garden.plants.grass;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.Plant;
import com.example.garden_simulation.garden.plants.Validator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

/// Intermediate class containing constraints unique to all types of grasses in the garden
/// Subclasses of grass must have fields within the constraints to be valid
public abstract class Grass extends Plant {
    private static final String ICON_PATH = "/icon/grass.png";

    private static final Logger logger = LogManager.getLogger(Grass.class);

    private static final int MIN_WATER_REQUIREMENT = 10;
    private static final int MAX_WATER_REQUIREMENT = 15;
    private static final int MIN_MIN_TEMPERATURE = 40;
    private static final int MAX_MIN_TEMPERATURE = 60;
    private static final int MIN_MAX_TEMPERATURE = 85;
    private static final int MAX_MAX_TEMPERATURE = 100;

    public Grass(int x, int y, String name, List<Pest> parasites, int waterRequirement, int minTemperature, int maxTemperature, String notes) {
        super(x, y, name, parasites, waterRequirement, minTemperature, maxTemperature, ICON_PATH, notes);
        setMaxSurvivalDays(6);
    }

    /// Ensures a grass has valid values based on the constraint fields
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