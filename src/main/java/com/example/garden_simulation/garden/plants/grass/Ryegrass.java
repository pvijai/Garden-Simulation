package com.example.garden_simulation.garden.plants.grass;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to Ryegrass
public class Ryegrass extends Grass{
    private static final String NAME = "Ryegrass";
    private static final int WATER_REQUIREMENT = 14;
    private static final int MIN_TEMPERATURE = 42;
    private static final int MAX_TEMPERATURE = 85;
    private static final List<Pest> PARASITES = List.of(Pest.GRUBS, Pest.FUNGAL_LEAF_SPOTS, Pest.BILLBUGS);
    private static final String NOTES = "Fast germination, often used for overseeding";

    private Ryegrass(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Grass", NAME, Ryegrass::create);
    }

    /// Creates an instance of Ryegrass at (x, y)
    public static Ryegrass create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Ryegrass(x, y);
    }
}
