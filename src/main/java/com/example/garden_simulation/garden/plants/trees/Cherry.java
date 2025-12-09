package com.example.garden_simulation.garden.plants.trees;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Cherry tree
public class Cherry extends Tree{
    private static final String NAME = "Cherry";
    private static final int WATER_REQUIREMENT = 30;
    private static final int MIN_TEMPERATURE = 25;
    private static final int MAX_TEMPERATURE = 85;
    private static final List<Pest> PARASITES = List.of(Pest.APHIDS, Pest.CHERRY_SLUG, Pest.BORERS, Pest.BROWN_ROT);
    private static final String NOTES = "Spring blossoms, edible fruit";

    private Cherry(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Tree", NAME, Cherry::create);
    }

    /// Creates an instance of Cherry at (x, y)
    public static Cherry create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Cherry(x, y);
    }
}
