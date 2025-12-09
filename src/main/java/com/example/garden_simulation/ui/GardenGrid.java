package com.example.garden_simulation.ui;

import com.example.garden_simulation.Schedular;
import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.plants.Plant;
import com.example.garden_simulation.ui.utilities.GradientProgressBar;
import com.example.garden_simulation.ui.utilities.NewPlantDialog;
import javafx.animation.FadeTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/// The UI Grid that shows the plants and plant statuses within the garden
public class GardenGrid {

    private final Garden garden;
    private final GridPane grid;
    private final Map<Plant, GradientProgressBar> parasiteBars;
    private final NewPlantDialog plantDialog;
    private final Map<String, Image> imageCache = new HashMap<>();

    public GardenGrid(Garden garden,
                          GridPane grid,
                          Map<Plant, GradientProgressBar> parasiteBars,
                          NewPlantDialog plantDialog) {

        this.garden = garden;
        this.grid = grid;
        this.parasiteBars = parasiteBars;
        this.plantDialog = plantDialog;

        grid.setPadding(new Insets(20, 20, 20, 20));
        grid.setStyle("-fx-background-color: #006400;");
        grid.setHgap(10);
        grid.setVgap(10);
    }

    /// Helper method to force rotation of progress bar
    private Node createVerticalGradientBar(double value, String gradientCss) {
        GradientProgressBar bar = new GradientProgressBar(value, gradientCss);
        bar.setPrefWidth(60);   // horizontal length before rotation
        bar.setMinWidth(60);
        bar.setMaxWidth(60);

        bar.setRotate(-90);

        StackPane holder = new StackPane(bar);
        holder.setPrefSize(8, 60);  // skinny + tall
        holder.setMinSize(8, 60);
        holder.setMaxSize(8, 60);
        holder.setAlignment(Pos.CENTER);

        return holder;
    }

    /// Attempts to retrieve an image from the cache before retrieving it from memory
    private Image getCachedImage(String path) {
        return imageCache.computeIfAbsent(path, k -> new Image(Objects.requireNonNull(getClass().getResourceAsStream(k))));
    }

    /// Creates a UI element representing a single plant in the garden and its current status
    private VBox createPlantNode(Plant p) {
        ImageView icon = new ImageView(getCachedImage(p.getIconPath()));
        icon.setFitWidth(50);
        icon.setFitHeight(50);
        icon.setPreserveRatio(true);

        StackPane centerStack = new StackPane(icon);
        centerStack.setAlignment(Pos.CENTER);

        // If this plant is attacked by any pest, show a badge & highlight
        if (!p.getAttackedBy().isEmpty()) {
            // Small pest badge in top-right corner
            ImageView pestBadgeIcon = new ImageView(getCachedImage("/icon/pest.png"));
            pestBadgeIcon.setFitWidth(25);
            pestBadgeIcon.setFitHeight(25);
            pestBadgeIcon.setPreserveRatio(true);

            StackPane.setAlignment(pestBadgeIcon, Pos.TOP_LEFT);
            centerStack.getChildren().add(pestBadgeIcon);

            // Tooltip listing the pests
            String pestsText = String.join(", ", p.getAttackedByStrings());
            Tooltip tooltip = new Tooltip("Under attack by: " + pestsText);
            Tooltip.install(centerStack, tooltip);
        }
        if(p.isDead()){
            //Dead icon on the plant icon to show it's dead
            ImageView pestBadgeIcon = new ImageView(getCachedImage("/icon/dead.png"));
            pestBadgeIcon.setFitWidth(25);
            pestBadgeIcon.setFitHeight(25);
            pestBadgeIcon.setPreserveRatio(true);

            StackPane.setAlignment(pestBadgeIcon, Pos.CENTER);
            centerStack.getChildren().add(pestBadgeIcon);
        }

        // Bottom: health
        GradientProgressBar healthBar =
                new GradientProgressBar(p.getHealthIndex(),
                        "linear-gradient(to right, #d32f2f 0%, #fbc02d 50%, #388e3c 100%)");
        healthBar.setPrefWidth(60);

        // Top: parasites
        GradientProgressBar parasiteBar =
                new GradientProgressBar(p.getParasiteIndex(),
                        "linear-gradient(to right, #e8d8c3 0%, #a47551 100%)");
        parasiteBar.setPrefWidth(60);


        // store the bar for later updates
        parasiteBars.put(p, parasiteBar);

        // Left: water (vertical)
        Node waterBar = createVerticalGradientBar(
                p.getMoistureLevelIndex(),
                "linear-gradient(to right, #e3f2fd 0%, #1e88e5 100%)"
        );

        // Right: heat (vertical)
        Node heatBar = createVerticalGradientBar(
                p.getHeatLevelIndex(),
                "linear-gradient(to right, #fff8e1 0%, #f9a825 100%)"
        );

        // Arrange all the bars around the picture
        BorderPane surround = new BorderPane();
        surround.setCenter(centerStack);
        surround.setTop(parasiteBar);
        surround.setBottom(healthBar);
        surround.setLeft(waterBar);
        surround.setRight(heatBar);

        surround.setPadding(new Insets(2));
        surround.setPrefSize(80, 80);
        surround.setMinSize(80, 80);

        if (!p.getAttackedBy().isEmpty()) {
            DropShadow glow = new DropShadow();
            glow.setColor(Color.web("#ff5252"));
            glow.setRadius(15);
            surround.setEffect(glow);
        } else {
            surround.setEffect(null);
        }

        // Create monitor on demand (no shared field)
        surround.setOnMouseClicked(e -> new HealthMonitorController(p).showInfo());

        VBox box = new VBox(surround);
        box.setAlignment(Pos.CENTER);

        if (p.getSprinklerAmount() > 0) {
            double intensity = Math.min(1.0, p.getSprinklerAmount() / (double) p.getWaterRequirement());
            playSprinklerEffect(surround, intensity, p);
        }


        return box;
    }

    /// Creates an empty plot in the garden
    private StackPane createEmptyNode(int x, int y) {
        StackPane cell = new StackPane();
        cell.setPrefSize(80, 80);
        cell.setStyle("""
                    -fx-background-color: #C8A98E;
                    -fx-border-color: #6B4F2A;
                    -fx-border-width: 1;
                    -fx-background-radius: 6;
                    -fx-border-radius: 6;
                """);

        Label plus = new Label("+");
        plus.setStyle("""
                    -fx-font-size: 28px;
                    -fx-text-fill: #2F2F2F;
                    -fx-font-weight: bold;
                """);

        cell.getChildren().add(plus);

        // Hover effect
        cell.setOnMouseEntered(e -> cell.setStyle("""
                    -fx-background-color: #D9BC93;
                    -fx-border-color: #6B4F2A;
                    -fx-border-width: 1;
                    -fx-background-radius: 6;
                    -fx-border-radius: 6;
                """));
        cell.setOnMouseExited(e -> cell.setStyle("""
                    -fx-background-color: #C8A98E;
                    -fx-border-color: #6B4F2A;
                    -fx-border-width: 1;
                    -fx-background-radius: 6;
                    -fx-border-radius: 6;
                """));

        // Click -> prompt user -> add plant
        cell.setOnMouseClicked(e -> plantDialog.showAddPlantDialog(x, y));

        return cell;
    }

    /// Render the grid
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
                } else {
                    // Place sequentially row by row
                    grid.add(createPlantNode(p), j, i);
                }
            }
        }
    }

    /// Plays the sprinkler effect while watering plants
    public void playSprinklerEffect(Node plantNode, double intensity, Plant p) {

        intensity = Math.max(0, Math.min(1, intensity));

        if (!(plantNode instanceof Pane container)) {
            return;
        }

        final double finalIntensity = intensity;

        javafx.application.Platform.runLater(() -> {
            int dropletCount = (int) (5 + finalIntensity * 100);

            Pane layer = new Pane();
            layer.setPickOnBounds(false);
            layer.setMouseTransparent(true);

            layer.prefWidthProperty().bind(container.widthProperty());
            layer.prefHeightProperty().bind(container.heightProperty());

            container.getChildren().add(layer);

            for (int i = 0; i < dropletCount; i++) {
                Circle drop = new Circle(2 + Math.random() * 2);
                drop.setFill(Color.rgb(135, 206, 250, 0.7));
                drop.setEffect(new DropShadow(5, Color.rgb(100, 149, 237, 0.8)));

                double startX = container.getWidth() / 2 + Math.random() * 20 - 10;
                double startY = container.getHeight() / 2 - 25 + Math.random() * 10;

                drop.setTranslateX(startX);
                drop.setTranslateY(startY);

                layer.getChildren().add(drop);

                TranslateTransition sprayUp =
                        new TranslateTransition(Duration.millis(Math.min(Schedular.TICK_INTERVAL/3, 2000)), drop); // max animation time should take 2 second to keep things moving smoothly
                sprayUp.setByY(-15 - Math.random() * 15);
                sprayUp.setByX(Math.random() * 20 - 10);

                TranslateTransition fall =
                        new TranslateTransition(Duration.millis(Math.min(Schedular.TICK_INTERVAL/3, 2000)), drop);
                fall.setByY(40 + Math.random() * 20);

                FadeTransition fade =
                        new FadeTransition(Duration.millis(Math.min(Schedular.TICK_INTERVAL/3, 2000)), drop);
                fade.setFromValue(1.0);
                fade.setToValue(0.6);

                SequentialTransition sequence =
                        new SequentialTransition(sprayUp, fall, fade);

                int finalI = i;
                sequence.setOnFinished(e -> {
                    layer.getChildren().remove(drop);
                    if (finalI == dropletCount - 1) {
                        container.getChildren().remove(layer);
                        p.setSprinklerAmount(0);

                    }
                });

                sequence.play();
            }
        });
    }


}
