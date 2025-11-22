package com.example.garden_simulation;

import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.HealthMonitor;
import com.example.garden_simulation.garden.plants.Plant;
import com.example.garden_simulation.garden.watering_system.WaterSystem;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.io.IOException;

import javafx.util.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javafx.scene.control.ProgressBar;

public class GardenController extends Application {

    private static final Logger logger = LogManager.getLogger(GardenController.class);

    private Garden garden;
    private GridPane grid;
    private HealthMonitor monitor;
    private WaterSystem waterSystem;
    private RainController rainController;
    private PestController pestController;
    private TempController tempController;
    private BorderPane rootPane;
    private  Map<Plant, ProgressBar> parasiteBars;

    @Override
    public void start(Stage stage) throws IOException {
        logger.info("Starting Bloom Garden application");
        rootPane = new BorderPane();
        rootPane.setPadding(new Insets(20));
        grid = new GridPane();
        grid.setPadding(new Insets(20, 20, 20, 20));
        grid.setStyle("-fx-background-color: #006400;");
        grid.setHgap(10);
        grid.setVgap(10);
        rootPane.setCenter(grid);

        HBox controls = createControls();
        rootPane.setTop(controls);

        initializeGarden();

        stage.setScene(new Scene(rootPane, 800, 800));
        stage.setTitle("Welcome to Bloom Garden");
        stage.show();
    }

    public void initializeGarden()throws IOException{
        logger.info("initializeGarden method is invoked");
        garden = new Garden(8, 8);
        waterSystem=new WaterSystem(garden);
        rainController = new RainController(this,rootPane,waterSystem,garden);
        parasiteBars = new HashMap<>();
        pestController=new PestController(this,garden,parasiteBars);
        tempController = new TempController(this, garden, grid);

        //Initially load the garden from CSV file
        garden.loadFromCsv();
        refreshGrid();
        // Wire UI refresh to run after each non-blocking tick
        waterSystem.setOnTickUi(this::refreshGrid);
        // Start the background tick
        waterSystem.startConsumption();
    }

    // Helper method to force rotation of progress bar
    private Node createVerticalBar(double progress, String accentColor) {
        ProgressBar bar = new ProgressBar(progress);
        bar.setPrefWidth(40);     // length before rotation  (becomes height)
        bar.setPrefHeight(10);     // thickness before rotation (becomes width)
        bar.setMinWidth(40);
        bar.setMinHeight(10);
        bar.setMaxWidth(40);
        bar.setMaxHeight(10);
        bar.setRotate(-90);
        bar.setStyle("-fx-accent: " + accentColor + ";");

        // Fixed-size container to force size
        StackPane holder = new StackPane(bar);
        holder.setPrefSize(10, 40);      // width, height of the vertical bar
        holder.setMinSize(10, 40);
        holder.setMaxSize(10, 40);
        holder.setAlignment(Pos.CENTER);

        return holder;
    }
    public String getParasiteColor(Plant p) {
        double index = p.getParasiteIndex();

        if (index > 0.7) return "green";
        else if (index > 0.4) return "orange";
        else return "red";
    }
    private VBox createPlantNode(Plant p) {
        ImageView icon = new ImageView(getIconForPlant(p));
        icon.setFitWidth(40);
        icon.setFitHeight(40);
        icon.setPreserveRatio(true);

        // Bottom: health
        ProgressBar healthBar = new ProgressBar(p.getHealthIndex());
        healthBar.setPrefWidth(60);
        healthBar.setPrefHeight(10);
        healthBar.setStyle("-fx-accent: green;");

        // Top: parasites
        ProgressBar parasiteBar = new ProgressBar(p.getParasiteIndex());
        parasiteBar.setPrefWidth(60);
        parasiteBar.setPrefHeight(10);
        parasiteBar.setStyle("-fx-accent: " + getParasiteColor(p) + ";");
        // store the bar for later updates
        parasiteBars.put(p, parasiteBar);

        // Left: water (vertical)
        Node waterBar = createVerticalBar(p.getMoistureLevelIndex(), "blue");

        // Right: heat (vertical)
        Node heatBar = createVerticalBar(p.getHeatLevelIndex(), "orange");

        // Arrange all the bars around the picture
        BorderPane surround = new BorderPane();
        surround.setCenter(icon);
        surround.setTop(parasiteBar);
        surround.setBottom(healthBar);
        surround.setLeft(waterBar);
        surround.setRight(heatBar);

        surround.setPadding(new Insets(2));
        surround.setPrefSize(70, 70);
        surround.setMinSize(70, 70);

        surround.setOnMouseClicked(e -> monitor.showInfo(p));

        VBox box = new VBox(surround);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private StackPane createEmptyNode(int x, int y) {
        StackPane cell = new StackPane();
        cell.setPrefSize(60, 60);
        cell.setStyle("""
        -fx-background-color: #C8A98E;
        -fx-border-color: #6B4F2A;
        -fx-border-width: 1;
        -fx-background-radius: 6;
        -fx-border-radius: 6;
    """);

        javafx.scene.control.Label plus = new javafx.scene.control.Label("+");
        plus.setStyle("""
        -fx-font-size: 28px;
        -fx-text-fill: #2F2F2F;
        -fx-font-weight: bold;
    """);

        cell.getChildren().add(plus);

        // Hover effect
        cell.setOnMouseEntered(e ->
                cell.setStyle("""
                -fx-background-color: #D9BC93;
                -fx-border-color: #6B4F2A;
                -fx-border-width: 1;
                -fx-background-radius: 6;
                -fx-border-radius: 6;
            """)
        );
        cell.setOnMouseExited(e ->
                cell.setStyle("""
                -fx-background-color: #C8A98E;
                -fx-border-color: #6B4F2A;
                -fx-border-width: 1;
                -fx-background-radius: 6;
                -fx-border-radius: 6;
            """)
        );
        cell.setOnMouseClicked(e -> showAddPlantDialog(x, y));

        return cell;
    }
    private void showAddPlantDialog(int x, int y) {

        javafx.scene.control.Dialog<Plant> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle("Add New Plant");
        dialog.setHeaderText("Enter plant information for spot (" + x + "," + y + ")");

        javafx.scene.control.ButtonType addBtn =
                new javafx.scene.control.ButtonType("Add Plant", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addBtn, javafx.scene.control.ButtonType.CANCEL);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        javafx.scene.control.TextField nameField = new javafx.scene.control.TextField();

        javafx.scene.control.ComboBox<String> typeBox = new javafx.scene.control.ComboBox<>();
        typeBox.getItems().addAll("Flower", "Tree", "Bush", "Grass");
        typeBox.setValue("Flower");

        javafx.scene.control.Spinner<Integer> waterSpinner =
                new javafx.scene.control.Spinner<>(6, 40, 10); // min 6 to simplify visualization
        waterSpinner.setEditable(true);

        javafx.scene.control.Spinner<Integer> minTempSpinner =
                new javafx.scene.control.Spinner<>(30, 100, 50);
        minTempSpinner.setEditable(true);

        javafx.scene.control.Spinner<Integer> maxTempSpinner =
                new javafx.scene.control.Spinner<>(40, 120, 85);
        maxTempSpinner.setEditable(true);

        javafx.scene.control.TextField parasitesField = new javafx.scene.control.TextField();
        parasitesField.setPromptText("semicolon separated");

        form.addRow(0, new javafx.scene.control.Label("Name:*"), nameField);
        form.addRow(1, new javafx.scene.control.Label("Type:"), typeBox);
        form.addRow(2, new javafx.scene.control.Label("Water/day:"), waterSpinner);
        form.addRow(3, new javafx.scene.control.Label("Min Temp (F):"), minTempSpinner);
        form.addRow(4, new javafx.scene.control.Label("Max Temp (F):"), maxTempSpinner);
        form.addRow(5, new javafx.scene.control.Label("Parasites:"), parasitesField);

        dialog.getDialogPane().setContent(form);

        // Disable add button until name is typed
        javafx.scene.Node okButton = dialog.getDialogPane().lookupButton(addBtn);
        okButton.setDisable(true);
        nameField.textProperty().addListener((obs, oldV, newV) ->
                okButton.setDisable(newV.trim().isEmpty())
        );

        dialog.setResultConverter(btn -> {
            if (btn == addBtn) {
                String name = nameField.getText().trim();
                String type = typeBox.getValue();
                int waterReq = waterSpinner.getValue();
                int minT = minTempSpinner.getValue();
                int maxT = maxTempSpinner.getValue();
                String parasites = parasitesField.getText().trim(); // may be empty
                // Add new parasites to the master dictionary
                if (!parasites.equalsIgnoreCase("none") && !parasites.isEmpty()) {
                    String[] parasiteArray = parasites.split(";");
                    for (String parasite : parasiteArray) {
                        parasite = parasite.trim();
                        if (!parasite.isEmpty() && !garden.parasiteDictionary.contains(parasite)) {
                            logger.info("Adding the parasite to the dictionary if it doesn't exist");
                            garden.parasiteDictionary.add(parasite);
                        }
                    }
                }
                return garden.createPlantFromInput(name, type, waterReq, minT, maxT, parasites, x, y);
            }
            return null;
        });

        dialog.showAndWait().ifPresent(plant -> {
            // Put plant into the garden grid
            garden.putPlant(plant);
            logger.info("Added plant {} at ({},{})", plant.getName(), x, y);
            refreshGrid();
        });
    }

    private HBox createControls() {
        HBox box = new HBox(12);
        box.setPadding(new Insets(10));

        Button waterBtn = new Button("💧 Water Plants");
        Button parasiteBtn = new Button("🪲  Pest Attack!");
        Button rainBtn = new Button("⚡");
        Button tempBtn = new Button("🌡️ Set Temperature");
        rainBtn.setStyle("-fx-font-size: 16px; -fx-background-radius: 5; -fx-background-color: lightblue;");
        //water collected by plants due to rainfall
        rainBtn.setOnAction(e -> rainController.simulateRainEvent());

         parasiteBtn.setOnAction(e->pestController.showParasiteDialog());
       waterBtn.setOnAction(e -> {
           waterSystem.run();
            refreshGrid();
        });
        tempBtn.setOnAction(e -> tempController.showTemperatureDialog());
        box.getChildren().addAll(waterBtn, rainBtn, parasiteBtn, tempBtn);
        return box;
    }
    //render the grid
    public void refreshGrid() {
        grid.getChildren().clear();

        Plant[][] plants = garden.getGardenPlants();
        int rowCount = plants.length;
        int colCount = plants[0].length;

        for (int i = 0; i < rowCount; i++) {
            for (int j = 0; j < colCount; j++) {
                Plant p = plants[i][j];
                if (p == null) {
                    grid.add(createEmptyNode(i, j), j, i);
                }
                else{
                    monitor = new HealthMonitor(p);
                    ImageView icon = new ImageView(getIconForPlant(p));
                    icon.setFitWidth(40);
                    icon.setFitHeight(40);
                    icon.setPreserveRatio(true);
                    icon.setOnMouseClicked(e -> monitor.showInfo(p));

                    // Place sequentially row by row
                    grid.add(createPlantNode(p), j, i);
                }

            }
        }
    }

    private Image getIconForPlant(Plant p) {
        String className = p.getClass().getSimpleName().toLowerCase();
        String file;
        switch (className) {
            case "flower":
                file = "icon/flower.png";
                break;
            case "tree":
                file = "icon/tree.png";
                break;
            case "bush":
                file = "icon/bush.png";
                break;
            case "grass":
                file = "icon/grass.png";
                break;
            default:
                file = "icon/plant.png";
        }

        return new Image(Objects.requireNonNull(
                getClass().getResourceAsStream("/" + file)
        ));
    }
    public Pane getGridPane() {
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
    }
}
