package com.example.garden_simulation.garden.plants.bushes;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Holly bush
public class Holly extends Bush{
    private static final String NAME = "Holly";
    private static final int WATER_REQUIREMENT = 20;
    private static final int MIN_TEMPERATURE = 35;
    private static final int MAX_TEMPERATURE = 90;
    private static final List<Pest> PARASITES = List.of(Pest.SCALE_INSECTS, Pest.LEAF_MINERS, Pest.MITES, Pest.WHITEFLIES);
    private static final String NOTES = "Hardy across climates";

    private Holly(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Bush", NAME, Holly::create);
    }

    /// Creates an instance of Holly at (x, y)
    public static Holly create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Holly(x, y);
    }
}
