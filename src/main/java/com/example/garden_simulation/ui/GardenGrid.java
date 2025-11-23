package com.example.garden_simulation.ui;

import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.HealthMonitor;
import com.example.garden_simulation.garden.plants.Plant;
import com.example.garden_simulation.ui.utilities.GradientProgressBar;
import com.example.garden_simulation.ui.utilities.NewPlantDialog;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.util.Map;
import java.util.Objects;

public class GardenGrid {

    private final Garden garden;
    private final GridPane grid;
    private final Map<Plant, GradientProgressBar> parasiteBars;
    private final NewPlantDialog plantDialog;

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

    // Helper method to force rotation of progress bar
    private Node createVerticalGradientBar(double value, String gradientCss) {
        GradientProgressBar bar = new GradientProgressBar(value, gradientCss);
        bar.setPrefWidth(50);   // horizontal length before rotation
        bar.setMinWidth(50);
        bar.setMaxWidth(50);

        bar.setRotate(-90);

        StackPane holder = new StackPane(bar);
        holder.setPrefSize(8, 50);  // skinny + tall
        holder.setMinSize(8, 50);
        holder.setMaxSize(8, 50);
        holder.setAlignment(Pos.CENTER);

        return holder;
    }


    private VBox createPlantNode(Plant p) {
        ImageView icon = new ImageView(getIconForPlant(p));
        icon.setFitWidth(40);
        icon.setFitHeight(40);
        icon.setPreserveRatio(true);

        final String mono = "linear-gradient(to right, #e3f2fd 0%, #1e88e5 100%)";

        // Bottom: health
        GradientProgressBar healthBar =
                new GradientProgressBar(p.getHealthIndex(),
                        "linear-gradient(to right, #d32f2f 0%, #fbc02d 50%, #388e3c 100%)");
        healthBar.setPrefWidth(55);

        // Top: parasites
        GradientProgressBar parasiteBar =
                new GradientProgressBar(p.getParasiteIndex(),
                        "linear-gradient(to right, #e8d8c3 0%, #a47551 100%)");
        parasiteBar.setPrefWidth(50);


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
        surround.setCenter(icon);
       // if(!p.getParasites().isEmpty()){
            surround.setTop(parasiteBar);
       // }
        surround.setBottom(healthBar);
        surround.setLeft(waterBar);
        surround.setRight(heatBar);

        surround.setPadding(new Insets(2));
        surround.setPrefSize(70, 70);
        surround.setMinSize(70, 70);

        // Create monitor on demand (no shared field)
        surround.setOnMouseClicked(e -> new HealthMonitor(p).showInfo());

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
                } else {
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
}
