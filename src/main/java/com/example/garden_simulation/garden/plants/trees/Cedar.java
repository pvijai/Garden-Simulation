package com.example.garden_simulation.garden.plants.trees;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Cedar tree
public class Cedar extends Tree{
    private static final String NAME = "Cedar";
    private static final int WATER_REQUIREMENT = 25;
    private static final int MIN_TEMPERATURE = 15;
    private static final int MAX_TEMPERATURE = 90;
    private static final List<Pest> PARASITES = List.of(Pest.CEDAR_APPLE_RUST, Pest.BAGWORMS, Pest.SCALE_INSECTS);
    private static final String NOTES = "Aromatic wood, evergreen";

    private Cedar(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Tree", NAME, Cedar::create);
    }

    /// Creates an instance of Cedar at (x, y)
    public static Cedar create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Cedar(x, y);
    }
}
