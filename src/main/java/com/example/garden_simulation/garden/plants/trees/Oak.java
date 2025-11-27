package com.example.garden_simulation.garden.plants.trees;

import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

public class Oak extends Tree{
    private static final String NAME = "Oak";
    private static final int WATER_REQUIREMENT = 40;
    private static final int MIN_TEMPERATURE = 30;
    private static final int MAX_TEMPERATURE = 100;
    private static final List<String> PARASITES = List.of("Oak Wilt Fungus", "Gypsy Moths", "Gall Wasps", "Aphids", "Borers");
    private static final String NOTES = "Very sturdy; deep roots";

    private Oak(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }
    static {
        PlantFactory.register("Tree", NAME, Oak::create);
    }

    public static Oak create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Oak(x, y);
    }
}
