package com.example.garden_simulation.garden.plants.succulents;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to Aloe Vera
public class AloeVera extends Succulent{
    private static final String NAME = "AloeVera";
    private static final int WATER_REQUIREMENT = 5;
    private static final int MIN_TEMPERATURE = 50;
    private static final int MAX_TEMPERATURE = 95;
    private static final List<Pest> PARASITES = List.of(Pest.MEALYBUGS, Pest.SCALE_INSECTS, Pest.ROOT_ROT, Pest.APHIDS, Pest.MITES);
    private static final String NOTES = "Very drought-resistant";

    private AloeVera(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Succulent", NAME, AloeVera::create);
    }

    /// Creates an instance of AloeVera at (x, y)
    public static AloeVera create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new AloeVera(x, y);
    }
}
