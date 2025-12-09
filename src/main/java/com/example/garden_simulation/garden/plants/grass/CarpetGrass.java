package com.example.garden_simulation.garden.plants.grass;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to Carpet Grass
public class CarpetGrass extends Grass{
    private static final String NAME = "Carpet Grass";
    private static final int WATER_REQUIREMENT = 14;
    private static final int MIN_TEMPERATURE = 48;
    private static final int MAX_TEMPERATURE = 88;
    private static final List<Pest> PARASITES = List.of(Pest.GRUBS, Pest.FUNGAL_LEAF_SPOTS);
    private static final String NOTES = "Wet soil tolerant, forms dense mat";

    private CarpetGrass(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Grass", NAME, CarpetGrass::create);
    }

    /// Creates an instance of CarpetGrass at (x, y)
    public static CarpetGrass create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new CarpetGrass(x, y);
    }
}
