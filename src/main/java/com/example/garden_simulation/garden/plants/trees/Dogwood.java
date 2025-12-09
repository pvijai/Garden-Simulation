package com.example.garden_simulation.garden.plants.trees;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Dogwood tree
public class Dogwood extends Tree{
    private static final String NAME = "Dogwood";
    private static final int WATER_REQUIREMENT = 28;
    private static final int MIN_TEMPERATURE = 20;
    private static final int MAX_TEMPERATURE = 85;
    private static final List<Pest> PARASITES = List.of(Pest.DOGWOOD_BORER, Pest.ANTHRACNOSE, Pest.POWDERY_MILDEW);
    private static final String NOTES = "Showy spring flowers, understory tree";

    private Dogwood(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Tree", NAME, Dogwood::create);
    }

    /// Creates an instance of Dogwood at (x, y)
    public static Dogwood create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Dogwood(x, y);
    }
}
