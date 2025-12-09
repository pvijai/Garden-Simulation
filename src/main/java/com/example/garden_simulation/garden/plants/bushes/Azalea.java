package com.example.garden_simulation.garden.plants.bushes;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to an Azalea bush
public class Azalea extends Bush{
    private static final String NAME = "Azalea";
    private static final int WATER_REQUIREMENT = 18;
    private static final int MIN_TEMPERATURE = 45;
    private static final int MAX_TEMPERATURE = 75;
    private static final List<Pest> PARASITES = List.of(Pest.AZALEA_LACE_BUGS, Pest.SPIDER_MITES, Pest.ROOT_ROT, Pest.LEAF_MINERS, Pest.POWDERY_MILDEW);
    private static final String NOTES = "Prefers acidic soil";

    private Azalea(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Bush", NAME, Azalea::create);
    }

    /// Creates an instance of Azalea at (x, y)
    public static Azalea create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Azalea(x, y);
    }
}
