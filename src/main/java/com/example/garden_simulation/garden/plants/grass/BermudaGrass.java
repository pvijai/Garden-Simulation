package com.example.garden_simulation.garden.plants.grass;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to Bermuda Grass
public class BermudaGrass extends Grass{
    private static final String NAME = "Bermuda Grass";
    private static final int WATER_REQUIREMENT = 12;
    private static final int MIN_TEMPERATURE = 55;
    private static final int MAX_TEMPERATURE = 95;
    private static final List<Pest> PARASITES = List.of(Pest.GRUBS, Pest.MITES, Pest.FUNGAL_LEAF_SPOTS, Pest.BILLBUGS);
    private static final String NOTES = "Heat tolerant, spreads rapidly";

    private BermudaGrass(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Grass", NAME, BermudaGrass::create);
    }

    /// Creates an instance of BermudaGrass at (x, y)
    public static BermudaGrass create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new BermudaGrass(x, y);
    }
}
