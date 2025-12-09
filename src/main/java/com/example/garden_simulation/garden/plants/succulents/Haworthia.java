package com.example.garden_simulation.garden.plants.succulents;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to Haworthia
public class Haworthia extends Succulent{
    private static final String NAME = "Haworthia";
    private static final int WATER_REQUIREMENT = 4;
    private static final int MIN_TEMPERATURE = 52;
    private static final int MAX_TEMPERATURE = 90;
    private static final List<Pest> PARASITES = List.of(Pest.MEALYBUGS, Pest.SCALE_INSECTS, Pest.ROOT_ROT);
    private static final String NOTES = "Prefers shade, striped patterns";

    private Haworthia(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Succulent", NAME, Haworthia::create);
    }

    /// Creates an instance of Haworthia at (x, y)
    public static Haworthia create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Haworthia(x, y);
    }
}
