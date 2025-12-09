package com.example.garden_simulation.garden.plants.trees;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to an Apple tree
public class Apple extends Tree{
    private static final String NAME = "Apple";
    private static final int WATER_REQUIREMENT = 32;
    private static final int MIN_TEMPERATURE = 25;
    private static final int MAX_TEMPERATURE = 90;
    private static final List<Pest> PARASITES = List.of(Pest.APPLE_MAGGOT, Pest.CODLING_MOTH, Pest.APHIDS, Pest.FIRE_BLIGHT);
    private static final String NOTES = "Requires cross-pollination, spring blooms";

    private Apple(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Tree", NAME, Apple::create);
    }

    /// Creates an instance of Apple at (x, y)
    public static Apple create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Apple(x, y);
    }
}
