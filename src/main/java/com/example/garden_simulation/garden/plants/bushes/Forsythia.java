package com.example.garden_simulation.garden.plants.bushes;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Forsythia bush
public class Forsythia extends Bush{
    private static final String NAME = "Forsythia";
    private static final int WATER_REQUIREMENT = 20;
    private static final int MIN_TEMPERATURE = 28;
    private static final int MAX_TEMPERATURE = 88;
    private static final List<Pest> PARASITES = List.of(Pest.APHIDS, Pest.SCALE_INSECTS);
    private static final String NOTES = "Early spring yellow flowers, fast growing";

    private Forsythia(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Bush", NAME, Forsythia::create);
    }

    /// Creates an instance of Forsythia at (x, y)
    public static Forsythia create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Forsythia(x, y);
    }
}
