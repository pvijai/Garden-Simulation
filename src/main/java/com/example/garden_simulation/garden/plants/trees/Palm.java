package com.example.garden_simulation.garden.plants.trees;

import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.plants.PlantFactory;

import java.util.List;

public class Palm extends Tree{
    private static final String NAME = "Palm";
    private static final int WATER_REQUIREMENT = 26;
    private static final int MIN_TEMPERATURE = 40;
    private static final int MAX_TEMPERATURE = 105;
    private static final List<Pest> PARASITES = List.of(Pest.PALM_WEEVIL, Pest.SCALE_INSECTS, Pest.MITES, Pest.FUSARIUM_WILT);
    private static final String NOTES = "Tropical, salt tolerant";

    private Palm(int x, int y) {
        super(x, y, NAME, PARASITES, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE, NOTES);
    }
    static {
        PlantFactory.register("Tree", NAME, Palm::create);
    }

    public static Palm create(int x, int y) {
        if (!isValid(NAME, WATER_REQUIREMENT, MIN_TEMPERATURE, MAX_TEMPERATURE)) {
            return null;
        }
        return new Palm(x, y);
    }
}
