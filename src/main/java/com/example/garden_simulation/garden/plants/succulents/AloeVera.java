package com.example.garden_simulation.garden.plants.succulents;

import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

public class AloeVera extends Succulent{
    private static final String NAME = "AloeVera";
    private static final int WATER_REQUIREMENT = 5;
    private static final int MIN_TEMPERATURE = 50;
    private static final int MAX_TEMPERATURE = 95;
    private static final List<String> PARASITES = List.of("Mealybugs", "Scale", "Root Rot", "Aphids", "Spider Mites");
    private static final String NOTES = "Very drought-resistant";

    private AloeVera(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }
    static {
        PlantFactory.register("Succulent", NAME, AloeVera::create);
    }
    public static AloeVera create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new AloeVera(x, y);
    }
}
