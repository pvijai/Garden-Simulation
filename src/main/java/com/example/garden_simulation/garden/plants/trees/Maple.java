package com.example.garden_simulation.garden.plants.trees;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Maple tree
public class Maple extends Tree{
    private static final String NAME = "Maple";
    private static final int WATER_REQUIREMENT = 28;
    private static final int MIN_TEMPERATURE = 25;
    private static final int MAX_TEMPERATURE = 90;
    private static final List<Pest> PARASITES = List.of(Pest.APHIDS, Pest.SCALE_INSECTS, Pest.TAR_SPOT_FUNGUS, Pest.BORERS);
    private static final String NOTES = "Vibrant fall colors, sap for syrup";

    private Maple(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Tree", NAME, Maple::create);
    }

    /// Creates an instance of Maple at (x, y)
    public static Maple create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Maple(x, y);
    }
}
