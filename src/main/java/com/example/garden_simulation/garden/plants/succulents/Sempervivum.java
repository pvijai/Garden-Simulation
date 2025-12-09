package com.example.garden_simulation.garden.plants.succulents;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to Sempervivum
public class Sempervivum extends Succulent{
    private static final String NAME = "Sempervivum";
    private static final int WATER_REQUIREMENT = 4;
    private static final int MIN_TEMPERATURE = 45;
    private static final int MAX_TEMPERATURE = 90;
    private static final List<Pest> PARASITES = List.of(Pest.MEALYBUGS, Pest.APHIDS, Pest.ROOT_ROT);
    private static final String NOTES = "Hens and chicks, very cold hardy";

    private Sempervivum(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Succulent", NAME, Sempervivum::create);
    }

    /// Creates an instance of Sempervivum at (x, y)
    public static Sempervivum create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Sempervivum(x, y);
    }
}
