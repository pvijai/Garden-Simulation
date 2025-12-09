package com.example.garden_simulation.garden.plants.bushes;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Boxwood bush
public class Boxwood extends Bush{
    private static final String NAME = "Boxwood";
    private static final int WATER_REQUIREMENT = 18;
    private static final int MIN_TEMPERATURE = 25;
    private static final int MAX_TEMPERATURE = 85;
    private static final List<Pest> PARASITES = List.of(Pest.LEAF_MINERS, Pest.SCALE_INSECTS, Pest.MITES);
    private static final String NOTES = "Evergreen, popular for hedges";

    private Boxwood(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Bush", NAME, Boxwood::create);
    }

    /// Creates an instance of Boxwood at (x, y)
    public static Boxwood create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Boxwood(x, y);
    }
}
