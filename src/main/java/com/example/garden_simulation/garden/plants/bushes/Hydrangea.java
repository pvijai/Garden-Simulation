package com.example.garden_simulation.garden.plants.bushes;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Hydrangea bush
public class Hydrangea extends Bush{
    private static final String NAME = "Hydrangea";
    private static final int WATER_REQUIREMENT = 28;
    private static final int MIN_TEMPERATURE = 35;
    private static final int MAX_TEMPERATURE = 80;
    private static final List<Pest> PARASITES = List.of(Pest.APHIDS, Pest.SCALE_INSECTS, Pest.MITES);
    private static final String NOTES = "Large flower clusters, color depends on soil pH";

    private Hydrangea(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Bush", NAME, Hydrangea::create);
    }

    /// Creates an instance of Hydrangea at (x, y)
    public static Hydrangea create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Hydrangea(x, y);
    }
}
