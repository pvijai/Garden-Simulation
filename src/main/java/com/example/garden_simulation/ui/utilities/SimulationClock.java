package com.example.garden_simulation.ui.utilities;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import org.apache.logging.log4j.Logger;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;

public class SimulationClock {

    // parameters for the simulation clock
    private final Label runtimeLabel;
    private final Label dayLabel;
    private final Logger logger;

    private Instant simStart;
    private final AtomicInteger consumptionTicks = new AtomicInteger(0);
    private final AtomicInteger simulatedDays = new AtomicInteger(0);

    private Timeline runtimeTimeline;

    public SimulationClock(Label runtimeLabel, Label dayLabel, Logger logger) {
        this.runtimeLabel = runtimeLabel;
        this.dayLabel = dayLabel;
        this.logger = logger;
    }

    public void startRuntimeClock() {
        simStart = Instant.now();

        runtimeTimeline = new Timeline(
                new KeyFrame(javafx.util.Duration.seconds(1), e -> updateRuntimeLabel())
        );
        runtimeTimeline.setCycleCount(Timeline.INDEFINITE);
        runtimeTimeline.play();
    }

    private void updateRuntimeLabel() {
        Duration elapsed = Duration.between(simStart, Instant.now());
        long totalSeconds = elapsed.getSeconds();
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        runtimeLabel.setText(
                String.format("Runtime: %02d:%02d:%02d", hours, minutes, seconds)
        );
    }

    public void onConsumptionTick() {
        int ticks = consumptionTicks.incrementAndGet();

        // 6 ticks = 1 simulated day (because you consume 1/6 water per tick)
        // This is easier for clock calculation whenever we want to run simulation faster or slower
        // no need to calculate the clock from simulated clock
        if (ticks % 6 == 0) {
            int day = simulatedDays.incrementAndGet();
            dayLabel.setText("Day: " + day);
        }
    }

    public void stop() {
        if (runtimeTimeline != null) {
            runtimeTimeline.stop();
        }
    }
    public void pause() {
        if (runtimeTimeline != null) {
            runtimeTimeline.pause();
        }
    }

    public void resume() {
        if (runtimeTimeline != null) {
            runtimeTimeline.play();
        }
    }

}
