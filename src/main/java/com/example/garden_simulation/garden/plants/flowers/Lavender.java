package com.example.garden_simulation.garden.plants.flowers;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Lavender plant
public class Lavender extends Flower{
    private static final String NAME = "Lavender";
    private static final int WATER_REQUIREMENT = 10;
    private static final int MIN_TEMPERATURE = 50;
    private static final int MAX_TEMPERATURE = 90;
    private static final List<Pest> PARASITES = List.of(Pest.SPIDER_MITES, Pest.LEAF_HOPPERS);
    private static final String NOTES = "Drought tolerant, fragrant, prefers well-drained soil";

    private Lavender(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Flower", NAME, Lavender::create);
    }

    /// Creates an instance of Lavender at (x, y)
    public static Lavender create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Lavender(x, y);
    }
}
