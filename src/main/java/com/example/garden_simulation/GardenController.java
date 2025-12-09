package com.example.garden_simulation;

import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.pest_system.Pest;
import com.example.garden_simulation.garden.pest_system.PestControlSystem;
import com.example.garden_simulation.garden.pest_system.PestRegistry;
import com.example.garden_simulation.garden.plants.Plant;
import com.example.garden_simulation.garden.temperature_system.TempControlSystem;
import com.example.garden_simulation.garden.watering_system.WaterSystem;

import com.example.garden_simulation.ui.*;
import com.example.garden_simulation.ui.utilities.GradientProgressBar;
import com.example.garden_simulation.ui.utilities.NewPlantDialog;
import com.example.garden_simulation.ui.utilities.SimulationClock;

import com.example.garden_simulation.ui.utilities.UiLog;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.LoggerConfig;

import java.io.IOException;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/// Main class controlling and delegating all UI elements in the garden
public class GardenController extends Application {

    private static final Logger logger = LogManager.getLogger(GardenController.class);

    private GridPane grid;
    private WaterSystem waterSystem;
    private PestControlSystem pestControlSystem;
    private TempControlSystem tempControlSystem;
    private TempController tempController;
    private RainController rainController;
    private BorderPane rootPane;
    private PestController pestController;
    private GardenGrid gridView;
    private SimulationClock simulationClock;
    private Garden garden;

    private Schedular schedular;
    private TextArea logArea;

    private boolean showLog = false;
    private VBox logBox;

    private boolean paused = false;

    /// Initializes and starts the garden UI
    @Override
    public void start(Stage stage) throws IOException {
        logger.info("Starting Bloom Garden application");

        rootPane = new BorderPane();
        rootPane.setPadding(new Insets(20));

        grid = new GridPane();

        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setWrapText(true);
        logArea.setPrefWidth(500);
        logArea.setPrefHeight(850);
        logArea.setStyle("""
            -fx-font-family: Consolas, monospace;
            -fx-font-size: 14px;
        """);

        logBox = new VBox(new Label("Simulation Log"), logArea);
        logBox.setSpacing(4);
        logBox.setVisible(false);
        logBox.setPadding(new Insets(5));
        logBox.setPrefWidth(500);
        logBox.setPrefHeight(800);
        rootPane.setCenter(grid);

        attachUiLogger();
        initializeGarden();

        stage.setScene(new Scene(rootPane, 800, 800));
        stage.setTitle("Welcome to Bloom Garden");
        stage.show();
    }

    /// Initializes all necessary fields to start the garden simulation
    public void initializeGarden() throws IOException {
        logger.info("-- Starting Garden Simulation ---");

        garden = new Garden(8, 8);
        waterSystem = new WaterSystem(garden);
        pestControlSystem = new PestControlSystem(garden);
        tempControlSystem = new TempControlSystem(garden);

        Map<Plant, GradientProgressBar> parasiteBars = new HashMap<>();

        rainController = new RainController(this, rootPane, waterSystem);
        pestController = new PestController(this, pestControlSystem);
        tempController = new TempController(tempControlSystem, grid);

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
                this::refreshGrid,
                this::setShowLog,
                this::pauseSimulation,
                this::resumeSimulation,
                this::restartSimulation
        );

        rootPane.setTop(controlBarView.getNode());

        // Initialize garden from CSV and run first watering pass
        garden.initGarden();
        waterSystem.run();

        refreshGrid();

        // Simulation clock
        simulationClock = new SimulationClock(
                controlBarView.getRuntimeLabel(),
                controlBarView.getDayLabel()
        );
        simulationClock.startRuntimeClock();


        // Start the background tick
        startCentralScheduler(garden);
    }
    private void setShowLog() {
        showLog = !showLog;
        logBox.setVisible(showLog);
        if(showLog){
            rootPane.setRight(logBox);

        }
        else{
            rootPane.setRight(null);
        }
    }

    /// Render the grid
    public void refreshGrid() {
        gridView.refreshGrid();
    }

    /// Returns the application's grid pane
    public GridPane getGridPane() {
        return grid;
    }

    /// Initializes and starts the scheduler for time-based operations
    private void startCentralScheduler(Garden garden) {

        schedular = Schedular.getInstance();

        // hourly: water consumption tick
        schedular.setOnHourTick(() -> {
            waterSystem.tickHour();
            tempControlSystem.tickHour();
            Platform.runLater(() -> {
                simulationClock.onConsumptionTick();
                tempController.refreshTemperature();
                refreshGrid();
            });
        });

        AtomicInteger dayCounter = new AtomicInteger(0);
        Random random = new Random();

        // daily: update plant zero-health days, plus one random event
        schedular.setOnDayTick(() -> {
            int day = dayCounter.incrementAndGet();
            logger.info("=== Simulated Day {} begins ===", day);

            // This is here to kill the pests the following day instead of immediately after the attack
            // This will give a chance for the UI to show the pest tag on the attacked plants
            pestControlSystem.setPauseClearing(true);
            boolean pestPresent=pestControlSystem.tickDay();

            if(pestPresent){
                Platform.runLater(() -> {
                pestController.playGasEffect();
                pestController.startPestTreatment();
                logger.info("Daily pest control finished.");
                logger.info("-----------------------------------------------------------");
                });
            }
            // schedule random daily event
            // one random API event per day, like the spec
            int eventType = random.nextInt(3); // 0 rain, 1 temp, 2 parasite
            //int eventType = 2;

            switch (eventType) {

                case 0 -> {
                    int rainAmount = 5 + random.nextInt(16); // 5–20
                    logger.info("Day {}: rain({})", day, rainAmount);
                    Platform.runLater(() -> rainController.simulateRainEvent(rainAmount));
                }
                case 1 -> {
                    int temp = 40 + random.nextInt(81); // 40–120
                    logger.info("Day {}: temperature({})", day, temp);
                    //Platform.runLater(() -> tempController.setTemperature(temp));
                    tempControlSystem.setTemperature(temp);
                }
                case 2 -> {
                    String parasiteName = pickRandomParasite( random);
                    if (parasiteName != null) {
                        logger.info("Day {}: parasite(\"{}\")", day, parasiteName);
                        pestControlSystem.applyParasiteAttack(parasiteName);
                        Platform.runLater(this::refreshGrid);
                    } else {
                        logger.info("Day {}: no parasites configured; skipping parasite event", day);
                    }
                }
            }
            waterSystem.tickDay();
            tempControlSystem.tickDay();

            // update plants' consecutiveZeroHealthDays and death
            garden.tickDay();


            // keep updating temperature daily regardless of the event
            Platform.runLater(() -> {
                tempController.refreshTemperature();
                refreshGrid();
            });

            logger.info("=== Simulated Day {} end ===", day);
            if(day == 24){
                garden.getState();
            }
        });

        schedular.start();
    }

    /// Picks a random parasite from the available parasites in the pest registry
    private String pickRandomParasite(Random random) {
        final List<String> allParasites = new ArrayList<>(PestRegistry.PEST_CONTROL_MAP.keySet()).stream().map(Pest::toString).toList();
        if (allParasites.isEmpty()) return null;
        return allParasites.get(random.nextInt(allParasites.size()));
    }

    /// Stops the scheduler and simulation clock
    @Override
    public void stop() {
        // Ensure background tasks are shut down when the app exits
        if (schedular != null) {
            schedular.stop();
        }
        if (simulationClock != null) {
            simulationClock.stop();
        }
    }

    /// Pauses the simulation and leaves it available to resume
    public void pauseSimulation() {
        if (paused) return;
        paused = true;
        logger.info("Simulation paused");
        if (schedular != null) schedular.pause();
        if (simulationClock != null) simulationClock.pause();
    }

    /// Resumes the simulation from the paused state
    public void resumeSimulation() {
        if (!paused) return;
        paused = false;
        logger.info("Simulation resumed");
        if (schedular != null) schedular.resume();
        if (simulationClock != null) simulationClock.resume();
    }

    /// Clears the current simulation and builds a new one
    private void restartSimulation() {
        logger.info("Restarting simulation...");

        // stop current background things
        stop();

        paused = false;

        logArea.clear();
        logArea.appendText("=== Simulation restarted ===\n");

        // Clear grid
        grid.getChildren().clear();

        // Rebuild everything
        try {
            initializeGarden();
        } catch (IOException e) {
            logger.error("Failed to restart simulation", e);
        }
    }

    /// Attaches the logger to be able to be displayed in the UI
    private void attachUiLogger() {
        LoggerContext ctx = (LoggerContext) org.apache.logging.log4j.LogManager.getContext(false);
        Configuration config = ctx.getConfiguration();

        UiLog appender = new UiLog(
                "UiLogAppender",
                null,
                null,          // you can plug in a Layout if you want
                false,
                logArea
        );
        appender.start();
        config.addAppender(appender);

        // Attach to all existing loggers
        for (LoggerConfig loggerConfig : config.getLoggers().values()) {
            loggerConfig.addAppender(appender, Level.INFO, null);
        }
        // Also attach to root logger
        config.getRootLogger().addAppender(appender, Level.INFO, null);

        ctx.updateLoggers();
    }

}
