package com.example.garden_simulation.garden.plants.trees;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Willow tree
public class Willow extends Tree{
    private static final String NAME = "Willow";
    private static final int WATER_REQUIREMENT = 38;
    private static final int MIN_TEMPERATURE = 20;
    private static final int MAX_TEMPERATURE = 90;
    private static final List<Pest> PARASITES = List.of(Pest.WILLOW_BEETLE, Pest.APHIDS, Pest.CATERPILLARS, Pest.CANKER);
    private static final String NOTES = "Loves water, weeping form";

    private Willow(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Tree", NAME, Willow::create);
    }

    /// Creates an instance of Willow at (x, y)
    public static Willow create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Willow(x, y);
    }
}
