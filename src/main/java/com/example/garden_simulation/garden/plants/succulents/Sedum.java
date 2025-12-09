package com.example.garden_simulation.garden.plants.succulents;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to Sedum
public class Sedum extends Succulent{
    private static final String NAME = "Sedum";
    private static final int WATER_REQUIREMENT = 3;
    private static final int MIN_TEMPERATURE = 45;
    private static final int MAX_TEMPERATURE = 100;
    private static final List<Pest> PARASITES = List.of(Pest.MEALYBUGS, Pest.APHIDS, Pest.SCALE_INSECTS);
    private static final String NOTES = "Ground cover type, very cold hardy";

    private Sedum(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Succulent", NAME, Sedum::create);
    }

    /// Creates an instance of Sedum at (x, y)
    public static Sedum create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Sedum(x, y);
    }
}
