package com.example.garden_simulation.ui.utilities;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import org.apache.logging.log4j.Logger;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;

/// Shows the active runtime of the simulation
public class SimulationClock {

    // parameters for the simulation clock
    private final Label runtimeLabel;
    private final Label dayLabel;
    private Instant simStart;
    private final AtomicInteger consumptionTicks = new AtomicInteger(0);
    private final AtomicInteger simulatedDays = new AtomicInteger(1); // one indexed instead of zero

    private Timeline runtimeTimeline;

    public SimulationClock(Label runtimeLabel, Label dayLabel) {
        this.runtimeLabel = runtimeLabel;
        this.dayLabel = dayLabel;
        this.dayLabel.setText("Day: 1");
    }

    /// Starts the runtime clock
    public void startRuntimeClock() {
        simStart = Instant.now();

        runtimeTimeline = new Timeline(
                new KeyFrame(javafx.util.Duration.seconds(1), e -> updateRuntimeLabel())
        );
        runtimeTimeline.setCycleCount(Timeline.INDEFINITE);
        runtimeTimeline.play();
    }

    /// Updates the clock to a more current value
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

    /// Increments the number of consumption ticks that have happened
    /// Also updates the Simulated Day counter if necessary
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

    /// Stops the clock
    public void stop() {
        if (runtimeTimeline != null) {
            runtimeTimeline.stop();
        }
    }

    /// Pauses the clock
    public void pause() {
        if (runtimeTimeline != null) {
            runtimeTimeline.pause();
        }
    }

    /// Starts the clock from a paused state
    public void resume() {
        if (runtimeTimeline != null) {
            runtimeTimeline.play();
        }
    }

}
