package com.example.garden_simulation.garden.plants.succulents;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to Echeveria
public class Echeveria extends Succulent{
    private static final String NAME = "Echeveria";
    private static final int WATER_REQUIREMENT = 4;
    private static final int MIN_TEMPERATURE = 50;
    private static final int MAX_TEMPERATURE = 95;
    private static final List<Pest> PARASITES = List.of(Pest.MEALYBUGS, Pest.APHIDS, Pest.SCALE_INSECTS, Pest.MITES);
    private static final String NOTES = "Rosette forming, various colors";

    private Echeveria(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Succulent", NAME, Echeveria::create);
    }

    /// Creates an instance of Echeveria at (x, y)
    public static Echeveria create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Echeveria(x, y);
    }
}
