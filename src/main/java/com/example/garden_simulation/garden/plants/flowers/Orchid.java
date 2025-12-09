package com.example.garden_simulation.garden.plants.flowers;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to an Orchid plant
public class Orchid extends Flower{
    private static final String NAME = "Orchid";
    private static final int WATER_REQUIREMENT = 12;
    private static final int MIN_TEMPERATURE = 55;
    private static final int MAX_TEMPERATURE = 80;
    private static final List<Pest> PARASITES = List.of(Pest.MEALYBUGS, Pest.SCALE_INSECTS, Pest.SPIDER_MITES, Pest.THRIPS);
    private static final String NOTES = "High humidity needed, delicate roots";

    private Orchid(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Flower", NAME, Orchid::create);
    }

    /// Creates an instance of Orchid at (x, y)
    public static Orchid create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Orchid(x, y);
    }
}
