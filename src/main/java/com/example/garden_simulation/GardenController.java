package com.example.garden_simulation;

import com.example.garden_simulation.api.GertenSimulationAPI;
import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.pest_system.PestControlSystem;
import com.example.garden_simulation.garden.plants.Plant;
import com.example.garden_simulation.garden.watering_system.WaterSystem;

import com.example.garden_simulation.ui.*;
import com.example.garden_simulation.ui.utilities.GradientProgressBar;
import com.example.garden_simulation.ui.utilities.NewPlantDialog;
import com.example.garden_simulation.ui.utilities.SimulationClock;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class GardenController extends Application {

    private static final Logger logger = LogManager.getLogger(GardenController.class);

    private GridPane grid;
    private WaterSystem waterSystem;
    private TempController tempController;
    private RainController rainController;
    private BorderPane rootPane;

    private GardenGrid gridView;
    private SimulationClock simulationClock;
    private GertenSimulationAPI api;

    private Schedular schedular;
    private List<String> allParasites = Collections.emptyList();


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

        rainController = new RainController(this, rootPane, waterSystem);
        PestController pestController = new PestController(this, garden);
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

        api = new GertenSimulationAPI(
                garden,
                waterSystem,
                new PestControlSystem(garden),
                tempController.getTempControlSystem()
        );
        api.initializeGarden();
        buildParasiteList(api.getPlants());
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
        startCentralScheduler(garden);
    }

    //render the grid
    public void refreshGrid() {
        gridView.refreshGrid();
    }

    public GridPane getGridPane() {
        return grid;
    }

    private void buildParasiteList(Map<String, Object> plantDetails) {
        Object parasitesObj = plantDetails.get("parasites");
        if (!(parasitesObj instanceof List<?> outer)) {
            allParasites = Collections.emptyList();
            return;
        }
        List<String> all = new ArrayList<>();
        for (Object row : outer) {
            if (row instanceof List<?> inner) {
                for (Object p : inner) {
                    if (p instanceof String s && !s.isBlank()) {
                        all.add(s);
                    }
                }
            }
        }
        allParasites = all;
    }
    private void startCentralScheduler(Garden garden) {
        // 10 seconds real time = 1 simulated hour
        // For Submission this should be set to 10 minutes which is 600_000
        schedular = new Schedular(1_000L);

        // hourly: water consumption tick
        schedular.setOnHourTick(() -> {
            waterSystem.tickHour();
        });

        AtomicInteger dayCounter = new AtomicInteger(0);
        Random random = new Random();

        // daily: update plant zero-health days, plus one random event
        schedular.setOnDayTick(() -> {
            int day = dayCounter.incrementAndGet();
            logger.info("=== Simulated Day {} begins ===", day);

            waterSystem.tickDay();

            // update plants' consecutiveZeroHealthDays and death
            garden.tickDay();


            // one random API event per day, like the spec
            int eventType = random.nextInt(3); // 0 rain, 1 temp, 2 parasite

            switch (eventType) {
                case 0 -> {
                    int rainAmount = 5 + random.nextInt(16); // 5–20
                    logger.info("Day {}: rain({})", day, rainAmount);
                    Platform.runLater(() -> rainController.simulateRainEvent(rainAmount));
                }
                case 1 -> {
                    int temp = 40 + random.nextInt(81); // 40–120
                    logger.info("Day {}: temperature({})", day, temp);
                    Platform.runLater(() -> tempController.setTemperature(temp));
                }
                case 2 -> {
                    String parasiteName = pickRandomParasite( random);
                    if (parasiteName != null) {
                        logger.info("Day {}: parasite(\"{}\")", day, parasiteName);
                        api.parasite(parasiteName);
                        Platform.runLater(this::refreshGrid);
                    } else {
                        logger.info("Day {}: no parasites configured; skipping parasite event", day);
                    }
                }
            }

            logger.info("=== Simulated Day {} end ===", day);
            if(day == 24){
                api.getState();
            }
        });

        schedular.start();
    }


    private String pickRandomParasite(Random random) {
        if (allParasites == null || allParasites.isEmpty()) return null;
        return allParasites.get(random.nextInt(allParasites.size()));
    }


    @Override
    public void stop() {
        // Ensure background tasks are shut down when the app exits
        if (schedular != null) {
            schedular.stop();
        }
        if (tempController != null) {
            tempController.stop();
        }
        if (simulationClock != null) {
            simulationClock.stop();
        }
    }
}
