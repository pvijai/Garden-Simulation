package com.example.garden_simulation.garden.plants.succulents;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to Senecio
public class Senecio extends Succulent{
    private static final String NAME = "Senecio";
    private static final int WATER_REQUIREMENT = 4;
    private static final int MIN_TEMPERATURE = 50;
    private static final int MAX_TEMPERATURE = 95;
    private static final List<Pest> PARASITES = List.of(Pest.MEALYBUGS, Pest.APHIDS, Pest.SCALE_INSECTS);
    private static final String NOTES = "String of pearls, trailing varieties";

    private Senecio(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Succulent", NAME, Senecio::create);
    }

    /// Creates an instance of Senecio at (x, y)
    public static Senecio create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Senecio(x, y);
    }
}
