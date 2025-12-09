package com.example.garden_simulation.garden.plants.flowers;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Pansy plant
public class Pansy extends Flower{
    private static final String NAME = "Pansy";
    private static final int WATER_REQUIREMENT = 18;
    private static final int MIN_TEMPERATURE = 40;
    private static final int MAX_TEMPERATURE = 75;
    private static final List<Pest> PARASITES = List.of(Pest.APHIDS, Pest.SLUGS, Pest.SPIDER_MITES);
    private static final String NOTES = "Cool weather flower, edible blooms";

    private Pansy(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Flower", NAME, Pansy::create);
    }

    /// Creates an instance of Pansy at (x, y)
    public static Pansy create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Pansy(x, y);
    }
}
