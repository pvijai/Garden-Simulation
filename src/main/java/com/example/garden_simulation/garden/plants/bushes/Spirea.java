package com.example.garden_simulation.garden.plants.bushes;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Spirea bush
public class Spirea extends Bush{
    private static final String NAME = "Spirea";
    private static final int WATER_REQUIREMENT = 19;
    private static final int MIN_TEMPERATURE = 25;
    private static final int MAX_TEMPERATURE = 87;
    private static final List<Pest> PARASITES = List.of(Pest.APHIDS, Pest.LEAF_MINERS);
    private static final String NOTES = "Low maintenance, cascading flowers";

    private Spirea(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Bush", NAME, Spirea::create);
    }

    /// Creates an instance of Spirea at (x, y)
    public static Spirea create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Spirea(x, y);
    }
}
