package com.example.garden_simulation.garden.plants.flowers;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Petunia plant
public class Petunia extends Flower{
    private static final String NAME = "Petunia";
    private static final int WATER_REQUIREMENT = 17;
    private static final int MIN_TEMPERATURE = 52;
    private static final int MAX_TEMPERATURE = 86;
    private static final List<Pest> PARASITES = List.of(Pest.APHIDS, Pest.THRIPS, Pest.CATERPILLARS);
    private static final String NOTES = "Continuous bloomer, good for containers";

    private Petunia(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Flower", NAME, Petunia::create);
    }

    /// Creates an instance of Petunia at (x, y)
    public static Petunia create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Petunia(x, y);
    }
}
