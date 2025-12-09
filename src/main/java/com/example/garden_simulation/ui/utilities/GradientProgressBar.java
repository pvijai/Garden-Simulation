package com.example.garden_simulation.ui.utilities;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;

/// A gradient progress bar used to represent actively changing elements in the UI
public class GradientProgressBar extends StackPane {

    private final DoubleProperty progress = new SimpleDoubleProperty(0);

    private final Region track = new Region();
    private final Region gradientFill = new Region();
    private final Rectangle clipRect = new Rectangle();

    public GradientProgressBar(double initialProgress, String gradientCss) {

        setPrefHeight(8);
        setMinHeight(8);
        setMaxHeight(8);

        track.setStyle("""
            -fx-background-color: #f2f2f2;
            -fx-background-radius: 4;
            -fx-border-radius: 4;
            -fx-border-color: #cccccc;
            -fx-border-width: 1;
        """);

        gradientFill.setStyle("""
            -fx-background-radius: 4;
            -fx-border-radius: 4;
            -fx-background-color: %s;
        """.formatted(gradientCss));

        // Fill both layers to full control size
        track.prefWidthProperty().bind(widthProperty());
        track.prefHeightProperty().bind(heightProperty());
        gradientFill.prefWidthProperty().bind(widthProperty());
        gradientFill.prefHeightProperty().bind(heightProperty());

        // Clip gradient to progress
        clipRect.heightProperty().bind(heightProperty());
        clipRect.widthProperty().bind(widthProperty().multiply(progress));
        clipRect.setArcWidth(8);
        clipRect.setArcHeight(8);
        gradientFill.setClip(clipRect);

        getChildren().addAll(track, gradientFill);

        setProgress(initialProgress);
    }

    /// Sets the amount that the bar should be filled
    public void setProgress(double value) {
        progress.set(value);
    }

}
