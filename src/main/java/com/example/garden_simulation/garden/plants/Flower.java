package com.example.garden_simulation.garden.plants;

import java.util.List;

public class Flower extends Plant {
    public Flower(int x, int y,String name, List<String> parasites, int waterRequirement, int minTemperature, int maxTemperature) {
        super(x, y, name, parasites, waterRequirement, minTemperature, maxTemperature);
    }
}
