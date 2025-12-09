package com.example.garden_simulation.garden.plants;

/// Used for validating the parameters of an instantiable Plant subclass
public abstract class Validator {
    /// Checks that the plant's parameters are within the valid ranges
    public static void validate(String plantName, int plantWaterRequirement, int plantMinTemperature, int plantMaxTemperature,
                                int minWater, int maxWater,
                                int minMinTemperature, int maxMinTemperature,
                                int minMaxTemperature, int maxMaxTemperature){
        if(plantWaterRequirement < minWater || plantWaterRequirement > maxWater) {
            throw new IllegalArgumentException("Invalid water requirement for plant " + plantName + " Acceptable values: " + minWater + " - " + maxWater +", Input value: " + plantWaterRequirement);
        }
        if(plantMinTemperature < minMinTemperature || plantMinTemperature > maxMinTemperature) {
            throw new IllegalArgumentException("Invalid minimum temperature for plant " + plantName + ". Acceptable values: " + minMinTemperature + " - " + maxMinTemperature + ", Input value: " + plantMinTemperature);
        }
        if(plantMaxTemperature < minMaxTemperature || plantMaxTemperature > maxMaxTemperature) {
            throw new IllegalArgumentException("Invalid maximum temperature for plant " + plantName + ". Acceptable values: " + minMaxTemperature + " - " + maxMaxTemperature + ", Input value: " + plantMaxTemperature);
        }
    }
}
