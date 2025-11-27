package com.example.garden_simulation.garden.plants.flowers;

import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

public class Sunflower extends Flower{
    private static final String NAME = "Sunflower";
    private static final int WATER_REQUIREMENT = 20;
    private static final int MIN_TEMPERATURE = 50;
    private static final int MAX_TEMPERATURE = 95;
    private static final List<String> PARASITES = List.of("Sunflower Moth", "Aphids", "Cutworms", "White Mold", "Sunflower Beetle");
    private static final String NOTES = "Needs full sun; drought-tolerant once grown";

    private Sunflower(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }
    static {
        PlantFactory.register("Flower", NAME, Sunflower::create);
    }
    public static Sunflower create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Sunflower(x, y);
    }
}
