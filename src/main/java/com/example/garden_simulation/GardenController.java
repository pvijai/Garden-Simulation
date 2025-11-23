package com.example.garden_simulation;

import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.plants.Plant;
import com.example.garden_simulation.garden.watering_system.WaterSystem;

import com.example.garden_simulation.ui.*;
import com.example.garden_simulation.ui.utilities.GradientProgressBar;
import com.example.garden_simulation.ui.utilities.NewPlantDialog;
import com.example.garden_simulation.ui.utilities.SimulationClock;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class GardenController extends Application {

    private static final Logger logger = LogManager.getLogger(GardenController.class);

    private GridPane grid;
    private WaterSystem waterSystem;
    private TempController tempController;
    private BorderPane rootPane;

    private GardenGrid gridView;
    private SimulationClock simulationClock;

    @Override
    public void start(Stage stage) throws IOException {
        logger.info("Starting Bloom Garden application");

        rootPane = new BorderPane();
        rootPane.setPadding(new Insets(20));

        grid = new GridPane();
        rootPane.setCenter(grid);

        initializeGarden();

        stage.setScene(new Scene(rootPane, 800, 800));
        stage.setTitle("Welcome to Bloom Garden");
        stage.show();
    }

    public void initializeGarden() throws IOException {
        logger.info("-- Starting Garden Simulation ---");

        Garden garden = new Garden(8, 8);
        waterSystem = new WaterSystem(garden);

        Map<Plant, GradientProgressBar> parasiteBars = new HashMap<>();

        // Controllers you already have
        RainController rainController = new RainController(this, rootPane, waterSystem, garden);
        PestController pestController = new PestController(this, garden, parasiteBars);
        tempController = new TempController(this, garden, grid);

        NewPlantDialog plantDialog = new NewPlantDialog(garden, logger, this::refreshGrid);

        // Grid UI
        gridView = new GardenGrid(
                garden,
                grid,
                parasiteBars,
                plantDialog
        );

        // Top control buttons
        ControlBar controlBarView = new ControlBar(
                waterSystem,
                rainController,
                pestController,
                tempController,
                this::refreshGrid
        );

        rootPane.setTop(controlBarView.getNode());

        //Initially load the garden from CSV file
        garden.loadFromCsv();
        refreshGrid();

        // Simulation clock
        simulationClock = new SimulationClock(
                controlBarView.getRuntimeLabel(),
                controlBarView.getDayLabel(),
                logger
        );
        simulationClock.startRuntimeClock();

        // Wire UI refresh to run after each non-blocking tick
        waterSystem.setOnTickUi(this::refreshGrid);

        // count “days” based on water consumption ticks
        waterSystem.setOnConsumptionTick(simulationClock::onWaterConsumptionTick);

        // Start the background tick
        waterSystem.startConsumption();
    }

    //render the grid
    public void refreshGrid() {
        gridView.refreshGrid();
    }

    public GridPane getGridPane() {
        return grid;
    }

    @Override
    public void stop() {
        // Ensure background tasks are shut down when the app exits
        if (waterSystem != null) {
            waterSystem.stopThread();
        }
        if (tempController != null) {
            tempController.stop();
        }
        if (simulationClock != null) {
            simulationClock.stop();
        }
    }
}
