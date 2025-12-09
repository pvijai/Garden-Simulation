package com.example.garden_simulation.garden.plants.trees;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to an Oak tree
public class Oak extends Tree{
    private static final String NAME = "Oak";
    private static final int WATER_REQUIREMENT = 40;
    private static final int MIN_TEMPERATURE = 30;
    private static final int MAX_TEMPERATURE = 100;
    private static final List<Pest> PARASITES = List.of(Pest.APHIDS, Pest.BORERS, Pest.GALL_WASPS, Pest.GYPSY_MOTHS);
    private static final String NOTES = "Very sturdy; deep roots";

    private Oak(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Tree", NAME, Oak::create);
    }

    /// Creates an instance of Oak at (x, y)
    public static Oak create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Oak(x, y);
    }
}
