package com.example.garden_simulation.garden.plants.succulents;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

/// Contains all important attributes unique to Agave
public class Agave extends Succulent{
    private static final String NAME = "Agave";
    private static final int WATER_REQUIREMENT = 6;
    private static final int MIN_TEMPERATURE = 55;
    private static final int MAX_TEMPERATURE = 110;
    private static final List<Pest> PARASITES = List.of(Pest.AGAVE_SNOUT_WEEVIL, Pest.SCALE_INSECTS, Pest.FUNGAL_LEAF_SPOTS, Pest.MITES);
    private static final String NOTES = "Thrives in very hot climates";

    private Agave(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }

    static {
        PlantFactory.register("Succulent", NAME, Agave::create);
    }

    /// Creates an instance of Agave at (x, y)
    public static Agave create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Agave(x, y);
    }
}
