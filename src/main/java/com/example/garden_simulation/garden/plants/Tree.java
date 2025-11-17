package com.example.garden_simulation.garden.plants;

import java.util.List;

public class Tree extends Plant {
    public Tree(int x, int y,String name, List<String> parasites, int waterRequirement, int minTemperature, int maxTemperature) {
        super(x, y, name, parasites, waterRequirement, minTemperature, maxTemperature);
    }
}