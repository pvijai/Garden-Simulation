package com.example.garden_simulation.garden.plants.bushes;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Butterfly bush
public class ButterflyBush extends Bush{
    private static final String NAME = "Butterfly Bush";
    private static final int WATER_REQUIREMENT = 16;
    private static final int MIN_TEMPERATURE = 30;
    private static final int MAX_TEMPERATURE = 90;
    private static final List<Pest> PARASITES = List.of(Pest.APHIDS, Pest.SPIDER_MITES);
    private static final String NOTES = "Attracts butterflies, drought tolerant";

    private ButterflyBush(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Bush", NAME, ButterflyBush::create);
    }

    /// Creates an instance of ButterflyBush at (x, y)
    public static ButterflyBush create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new ButterflyBush(x, y);
    }
}
