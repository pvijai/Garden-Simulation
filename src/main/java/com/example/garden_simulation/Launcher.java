import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.plants.Plant;
import com.example.garden_simulation.garden.watering_system.WaterSystem;
import javafx.application.Application;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public static void main(String[] args) {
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


}
public class Launcher {



}
