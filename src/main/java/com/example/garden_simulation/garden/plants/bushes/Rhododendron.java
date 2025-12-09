package com.example.garden_simulation.garden.plants.bushes;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Rhododendron bush
public class Rhododendron extends Bush{
    private static final String NAME = "Rhododendron";
    private static final int WATER_REQUIREMENT = 27;
    private static final int MIN_TEMPERATURE = 35;
    private static final int MAX_TEMPERATURE = 76;
    private static final List<Pest> PARASITES = List.of(Pest.LACE_BUGS, Pest.WEEVILS, Pest.SCALE_INSECTS);
    private static final String NOTES = "Large leathery leaves, prefers acidic soil";

    private Rhododendron(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Bush", NAME, Rhododendron::create);
    }

    /// Creates an instance of Rhododendron at (x, y)
    public static Rhododendron create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Rhododendron(x, y);
    }
}
