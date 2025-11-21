package com.example.garden_simulation;

import javafx.application.Application;

/*public static void main(String[] args) {
    Garden garden = new Garden(8, 8);
    garden.initGarden();
    System.out.println(garden.getPlants().toString());
    WaterSystem waterSystem = new WaterSystem(garden);
    waterSystem.run();
    garden.getPlantsList().forEach(Plant::printPlantHealth);
    waterSystem.run();
    garden.getPlantsList().forEach(Plant::printPlantHealth);
    //garden.printGarden();
    //  Application.launch(HelloApplication.class, args);


} */
public class Launcher {
    public static void main(String[] args) {
        Application.launch(GardenController.class, args);
    }

}
