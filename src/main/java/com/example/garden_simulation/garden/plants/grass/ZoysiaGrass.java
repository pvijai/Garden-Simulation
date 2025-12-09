package com.example.garden_simulation.garden.plants.grass;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to Zoysia Grass
public class ZoysiaGrass extends Grass{
    private static final String NAME = "Zoysia Grass";
    private static final int WATER_REQUIREMENT = 11;
    private static final int MIN_TEMPERATURE = 52;
    private static final int MAX_TEMPERATURE = 90;
    private static final List<Pest> PARASITES = List.of(Pest.GRUBS, Pest.MITES, Pest.BILLBUGS);
    private static final String NOTES = "Drought resistant, forms dense turf";

    private ZoysiaGrass(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Grass", NAME, ZoysiaGrass::create);
    }

    /// Creates an instance of ZoysiaGrass at (x, y)
    public static ZoysiaGrass create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new ZoysiaGrass(x, y);
    }
}
