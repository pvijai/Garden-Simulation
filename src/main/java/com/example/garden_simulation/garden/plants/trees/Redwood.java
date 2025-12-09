package com.example.garden_simulation.garden.plants.trees;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Redwood tree
public class Redwood extends Tree{
    private static final String NAME = "Redwood";
    private static final int WATER_REQUIREMENT = 35;
    private static final int MIN_TEMPERATURE = 20;
    private static final int MAX_TEMPERATURE = 85;
    private static final List<Pest> PARASITES = List.of(Pest.BARK_BEETLES, Pest.ROOT_ROT, Pest.CANKER);
    private static final String NOTES = "Giant sequoia, fire resistant bark";

    private Redwood(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Tree", NAME, Redwood::create);
    }

    /// Creates an instance of Redwood at (x, y)
    public static Redwood create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Redwood(x, y);
    }
}
