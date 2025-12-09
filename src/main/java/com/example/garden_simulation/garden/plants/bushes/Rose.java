package com.example.garden_simulation.garden.plants.bushes;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Rose bush
public class Rose extends Bush{
    private static final String NAME = "Rose";
    private static final int WATER_REQUIREMENT = 25;
    private static final int MIN_TEMPERATURE = 40;
    private static final int MAX_TEMPERATURE = 85;
    private static final List<Pest> PARASITES = List.of(Pest.APHIDS, Pest.SPIDER_MITES, Pest.THRIPS, Pest.JAPANESE_BEETLES);
    private static final String NOTES = "Thorny stems, fragrant flowers";

    private Rose(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Bush", NAME, Rose::create);
    }

    /// Creates an instance of Rose at (x, y)
    public static Rose create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Rose(x, y);
    }
}
