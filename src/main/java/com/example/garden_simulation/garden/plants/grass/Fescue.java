package com.example.garden_simulation.garden.plants.grass;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to Fescue grass
public class Fescue extends Grass{
    private static final String NAME = "Fescue";
    private static final int WATER_REQUIREMENT = 13;
    private static final int MIN_TEMPERATURE = 45;
    private static final int MAX_TEMPERATURE = 85;
    private static final List<Pest> PARASITES = List.of(Pest.GRUBS, Pest.BILLBUGS, Pest.FUNGAL_LEAF_SPOTS);
    private static final String NOTES = "Shade tolerant, cool season grass";

    private Fescue(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Grass", NAME, Fescue::create);
    }

    /// Creates an instance of Fescue at (x, y)
    public static Fescue create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Fescue(x, y);
    }
}
