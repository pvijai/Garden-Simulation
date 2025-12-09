package com.example.garden_simulation.garden.plants.grass;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to Buffalo Grass
public class BuffaloGrass extends Grass{
    private static final String NAME = "Buffalo Grass";
    private static final int WATER_REQUIREMENT = 10;
    private static final int MIN_TEMPERATURE = 50;
    private static final int MAX_TEMPERATURE = 95;
    private static final List<Pest> PARASITES = List.of(Pest.GRUBS, Pest.MITES);
    private static final String NOTES = "Native prairie grass, very drought tolerant";

    private BuffaloGrass(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Grass", NAME, BuffaloGrass::create);
    }

    /// Creates an instance of BuffaloGrass at (x, y)
    public static BuffaloGrass create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new BuffaloGrass(x, y);
    }
}
