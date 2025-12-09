package com.example.garden_simulation.garden.plants.bushes;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Lilac bush
public class Lilac extends Bush{
    private static final String NAME = "Lilac";
    private static final int WATER_REQUIREMENT = 22;
    private static final int MIN_TEMPERATURE = 30;
    private static final int MAX_TEMPERATURE = 82;
    private static final List<Pest> PARASITES = List.of(Pest.SCALE_INSECTS, Pest.BORERS, Pest.LEAF_MINERS);
    private static final String NOTES = "Fragrant spring blooms, cold hardy";

    private Lilac(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Bush", NAME, Lilac::create);
    }

    /// Creates an instance of Lilac at (x, y)
    public static Lilac create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Lilac(x, y);
    }
}
