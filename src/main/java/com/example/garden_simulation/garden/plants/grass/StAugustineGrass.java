package com.example.garden_simulation.garden.plants.grass;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to St. Augustine Grass
public class StAugustineGrass extends Grass{
    private static final String NAME = "St. Augustine Grass";
    private static final int WATER_REQUIREMENT = 15;
    private static final int MIN_TEMPERATURE = 58;
    private static final int MAX_TEMPERATURE = 95;
    private static final List<Pest> PARASITES = List.of(Pest.GRUBS, Pest.CINCH_BUGS, Pest.FUNGAL_LEAF_SPOTS);
    private static final String NOTES = "Warm season grass, salt tolerant";

    private StAugustineGrass(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Grass", NAME, StAugustineGrass::create);
    }

    /// Creates an instance of StAugustineGrass at (x, y)
    public static StAugustineGrass create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new StAugustineGrass(x, y);
    }
}
