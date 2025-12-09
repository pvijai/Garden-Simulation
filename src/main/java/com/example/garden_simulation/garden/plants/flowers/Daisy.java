package com.example.garden_simulation.garden.plants.flowers;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Daisy plant
public class Daisy extends Flower{
    private static final String NAME = "Daisy";
    private static final int WATER_REQUIREMENT = 16;
    private static final int MIN_TEMPERATURE = 42;
    private static final int MAX_TEMPERATURE = 82;
    private static final List<Pest> PARASITES = List.of(Pest.APHIDS, Pest.LEAF_MINERS, Pest.SLUGS);
    private static final String NOTES = "Hardy perennial, spreads easily";

    private Daisy(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Flower", NAME, Daisy::create);
    }

    /// Creates an instance of Daisy at (x, y)
    public static Daisy create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Daisy(x, y);
    }
}
