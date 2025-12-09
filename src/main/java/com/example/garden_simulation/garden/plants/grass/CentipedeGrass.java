package com.example.garden_simulation.garden.plants.grass;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to Centipede Grass
public class CentipedeGrass extends Grass{
    private static final String NAME = "Centipede Grass";
    private static final int WATER_REQUIREMENT = 12;
    private static final int MIN_TEMPERATURE = 55;
    private static final int MAX_TEMPERATURE = 90;
    private static final List<Pest> PARASITES = List.of(Pest.GRUBS, Pest.FUNGAL_LEAF_SPOTS);
    private static final String NOTES = "Low maintenance, acidic soil preference";

    private CentipedeGrass(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Grass", NAME, CentipedeGrass::create);
    }

    /// Creates an instance of CentipedeGrass at (x, y)
    public static CentipedeGrass create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new CentipedeGrass(x, y);
    }
}
