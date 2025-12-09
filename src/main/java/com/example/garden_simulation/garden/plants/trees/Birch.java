package com.example.garden_simulation.garden.plants.trees;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Birch tree
public class Birch extends Tree{
    private static final String NAME = "Birch";
    private static final int WATER_REQUIREMENT = 32;
    private static final int MIN_TEMPERATURE = 15;
    private static final int MAX_TEMPERATURE = 85;
    private static final List<Pest> PARASITES = List.of(Pest.BRONZE_BIRCH_BORER, Pest.LEAF_MINERS, Pest.APHIDS);
    private static final String NOTES = "White peeling bark, prefers cool climates";

    private Birch(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Tree", NAME, Birch::create);
    }

    /// Creates an instance of Birch at (x, y)
    public static Birch create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Birch(x, y);
    }
}
