package com.example.garden_simulation.garden.plants.grass;

import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

public class Bluegrass extends Grass{
    private static final String NAME = "Bluegrass";
    private static final int WATER_REQUIREMENT = 15;
    private static final int MIN_TEMPERATURE = 50;
    private static final int MAX_TEMPERATURE = 85;
    private static final List<String> PARASITES = List.of("Billbugs", "Leaf Spot", "Necrotic Ring Spot", "Grubs", "Mites");
    private static final String NOTES = "Common lawn grass";

    private Bluegrass(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }
    static {
        PlantFactory.register("Grass", NAME, Bluegrass::create);
    }
    public static Bluegrass create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Bluegrass(x, y);
    }
}
