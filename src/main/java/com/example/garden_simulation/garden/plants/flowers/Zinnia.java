package com.example.garden_simulation.garden.plants.flowers;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Zinnia plant
public class Zinnia extends Flower{
    private static final String NAME = "Zinnia";
    private static final int WATER_REQUIREMENT = 16;
    private static final int MIN_TEMPERATURE = 54;
    private static final int MAX_TEMPERATURE = 92;
    private static final List<Pest> PARASITES = List.of(Pest.APHIDS, Pest.SPIDER_MITES, Pest.JAPANESE_BEETLES);
    private static final String NOTES = "Heat tolerant, attracts butterflies";

    private Zinnia(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Flower", NAME, Zinnia::create);
    }

    /// Creates an instance of Zinnia at (x, y)
    public static Zinnia create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Zinnia(x, y);
    }
}
