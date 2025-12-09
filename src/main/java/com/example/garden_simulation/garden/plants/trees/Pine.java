package com.example.garden_simulation.garden.plants.trees;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Pine tree
public class Pine extends Tree{
    private static final String NAME = "Pine";
    private static final int WATER_REQUIREMENT = 25;
    private static final int MIN_TEMPERATURE = 15;
    private static final int MAX_TEMPERATURE = 95;
    private static final List<Pest> PARASITES = List.of(Pest.PINE_BARK_BEETLE,  Pest.NEEDLE_CAST_FUNGUS, Pest.APHIDS, Pest.ROOT_ROT);
    private static final String NOTES = "Very sturdy; deep roots";

    private Pine(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Tree", NAME, Pine::create);
    }

    /// Creates an instance of Pine at (x, y)
    public static Pine create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Pine(x, y);
    }
}
