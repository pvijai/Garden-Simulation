package com.example.garden_simulation.garden.plants.flowers;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Tulip plant
public class Tulip extends Flower{
    private static final String NAME = "Tulip";
    private static final int WATER_REQUIREMENT = 10;
    private static final int MIN_TEMPERATURE = 45;
    private static final int MAX_TEMPERATURE = 75;
    private static final List<Pest> PARASITES = List.of(Pest.MITES, Pest.APHIDS, Pest.SLUGS, Pest.GRAY_MOLD);
    private static final String NOTES = "Prefers cool springs";

    private Tulip(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Flower", NAME, Tulip::create);
    }

    /// Creates an instance of Tulip at (x, y)
    public static Tulip create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Tulip(x, y);
    }
}
