package com.example.garden_simulation.garden.plants.bushes;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Camellia bush
public class Camellia extends Bush{
    private static final String NAME = "Camellia";
    private static final int WATER_REQUIREMENT = 26;
    private static final int MIN_TEMPERATURE = 38;
    private static final int MAX_TEMPERATURE = 75;
    private static final List<Pest> PARASITES = List.of(Pest.SCALE_INSECTS, Pest.APHIDS, Pest.SPIDER_MITES);
    private static final String NOTES = "Winter-blooming, prefers partial shade";

    private Camellia(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Bush", NAME, Camellia::create);
    }

    /// Creates an instance of Camellia at (x, y)
    public static Camellia create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Camellia(x, y);
    }
}
