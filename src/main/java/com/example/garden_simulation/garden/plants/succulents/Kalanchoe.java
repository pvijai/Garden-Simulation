package com.example.garden_simulation.garden.plants.succulents;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to Kalanchoe
public class Kalanchoe extends Succulent{
    private static final String NAME = "Kalanchoe";
    private static final int WATER_REQUIREMENT = 5;
    private static final int MIN_TEMPERATURE = 52;
    private static final int MAX_TEMPERATURE = 90;
    private static final List<Pest> PARASITES = List.of(Pest.MEALYBUGS, Pest.APHIDS, Pest.SCALE_INSECTS);
    private static final String NOTES = "Blooms frequently, mother of thousands variety";

    private Kalanchoe(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Succulent", NAME, Kalanchoe::create);
    }

    /// Creates an instance of Kalanchoe at (x, y)
    public static Kalanchoe create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Kalanchoe(x, y);
    }
}
