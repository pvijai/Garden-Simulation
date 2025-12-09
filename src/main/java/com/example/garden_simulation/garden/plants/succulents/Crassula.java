package com.example.garden_simulation.garden.plants.succulents;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to Crassula
public class Crassula extends Succulent{
    private static final String NAME = "Crassula";
    private static final int WATER_REQUIREMENT = 5;
    private static final int MIN_TEMPERATURE = 50;
    private static final int MAX_TEMPERATURE = 95;
    private static final List<Pest> PARASITES = List.of(Pest.MEALYBUGS, Pest.APHIDS, Pest.SCALE_INSECTS);
    private static final String NOTES = "Includes jade plants, varied forms";

    private Crassula(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Succulent", NAME, Crassula::create);
    }

    /// Creates an instance of Crassula at (x, y)
    public static Crassula create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Crassula(x, y);
    }
}
