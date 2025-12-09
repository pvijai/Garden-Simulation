package com.example.garden_simulation.garden.plants.grass;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to Bluegrass
public class Bluegrass extends Grass{
    private static final String NAME = "Bluegrass";
    private static final int WATER_REQUIREMENT = 15;
    private static final int MIN_TEMPERATURE = 50;
    private static final int MAX_TEMPERATURE = 85;
    private static final List<Pest> PARASITES = List.of(Pest.BILLBUGS, Pest.FUNGAL_LEAF_SPOTS, Pest.GRUBS, Pest.MITES);
    private static final String NOTES = "Common lawn grass";

    private Bluegrass(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Grass", NAME, Bluegrass::create);
    }

    /// Creates an instance of Bluegrass at (x, y)
    public static Bluegrass create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Bluegrass(x, y);
    }
}
