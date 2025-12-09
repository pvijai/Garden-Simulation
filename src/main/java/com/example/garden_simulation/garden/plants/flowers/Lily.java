package com.example.garden_simulation.garden.plants.flowers;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Lily plant
public class Lily extends Flower{
    private static final String NAME = "Lily";
    private static final int WATER_REQUIREMENT = 19;
    private static final int MIN_TEMPERATURE = 46;
    private static final int MAX_TEMPERATURE = 78;
    private static final List<Pest> PARASITES = List.of(Pest.APHIDS, Pest.LILY_BEETLES, Pest.SLUGS);
    private static final String NOTES = "Toxic to cats, fragrant trumpet flowers";

    private Lily(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Flower", NAME, Lily::create);
    }

    /// Creates an instance of Lily at (x, y)
    public static Lily create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Lily(x, y);
    }
}
