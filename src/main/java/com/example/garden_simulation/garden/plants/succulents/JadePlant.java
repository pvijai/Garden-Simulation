package com.example.garden_simulation.garden.plants.succulents;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to a Jade Plant
public class JadePlant extends Succulent{
    private static final String NAME = "Jade Plant";
    private static final int WATER_REQUIREMENT = 4;
    private static final int MIN_TEMPERATURE = 48;
    private static final int MAX_TEMPERATURE = 90;
    private static final List<Pest> PARASITES = List.of(Pest.MEALYBUGS, Pest.SCALE_INSECTS, Pest.SPIDER_MITES);
    private static final String NOTES = "Tree-like growth, symbolic of good luck";

    private JadePlant(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Succulent", NAME, JadePlant::create);
    }

    /// Creates an instance of JadePlant at (x, y)
    public static JadePlant create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new JadePlant(x, y);
    }
}
