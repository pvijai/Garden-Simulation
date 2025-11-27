package com.example.garden_simulation.garden.plants.trees;

import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

public class Pine extends Tree{
    private static final String NAME = "Pine";
    private static final int WATER_REQUIREMENT = 25;
    private static final int MIN_TEMPERATURE = 15;
    private static final int MAX_TEMPERATURE = 95;
    private static final List<String> PARASITES = List.of("Pine Bark Beetle", "Sawflies", "Needle Cast Fungus", "Aphids", "Root Rot");
    private static final String NOTES = "Very sturdy; deep roots";
    static {
        PlantFactory.register("Tree", NAME, Pine::create);
    }

    private Pine(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }
    public static Pine create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Pine(x, y);
    }
}
