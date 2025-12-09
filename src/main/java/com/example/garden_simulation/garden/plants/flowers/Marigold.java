package com.example.garden_simulation.garden.plants.flowers;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Marigold plant
public class Marigold extends Flower{
    private static final String NAME = "Marigold";
    private static final int WATER_REQUIREMENT = 14;
    private static final int MIN_TEMPERATURE = 48;
    private static final int MAX_TEMPERATURE = 88;
    private static final List<Pest> PARASITES = List.of(Pest.SPIDER_MITES, Pest.APHIDS, Pest.SLUGS);
    private static final String NOTES = "Pest-repellent properties, vibrant colors";

    private Marigold(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Flower", NAME, Marigold::create);
    }

    /// Creates an instance of Marigold at (x, y)
    public static Marigold create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Marigold(x, y);
    }
}
