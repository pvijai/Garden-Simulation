package com.example.garden_simulation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Central simulation time source.
 * One "tick" here represents one simulated hour.
 * After 6 ticks we consider that 1 simulated day has passed
 */
public class Schedular {
    // 10 seconds real time = 1 simulated 1/6th day
    // For Submission this should be set to 10 minutes which is 600_000
    public static final long TICK_INTERVAL = 10_000L;
    private volatile boolean paused = false;


    private static final Logger logger = LogManager.getLogger(Schedular.class);

    private final ScheduledExecutorService executor;
    private final long tickMillis;
    private final AtomicInteger tickCount = new AtomicInteger(0);

    private Runnable onHourTick;   // called every simulated hour
    private Runnable onDayTick;    // called every simulated day (6 hours)

    public Schedular() {
        this.tickMillis = TICK_INTERVAL;
        this.executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "SimulationScheduler");
            t.setDaemon(true);
            return t;
        });
    }

    public void setOnHourTick(Runnable onHourTick) {
        this.onHourTick = onHourTick;
    }

    public void setOnDayTick(Runnable onDayTick) {
        this.onDayTick = onDayTick;
    }

    public void start() {
        executor.scheduleAtFixedRate(this::safeTick, tickMillis, tickMillis, TimeUnit.MILLISECONDS);
        logger.info("SimulationScheduler started ({} ms per simulated hour)", tickMillis);
    }

    public void stop() {
        executor.shutdownNow();
        logger.info("SimulationScheduler stopped");
    }

    private void safeTick() {
        try {
            tick();
        } catch (Throwable t) {
            logger.error("Error during simulation tick", t);
        }
    }

    private void tick() {
        if (paused) {
            return;
        }
        int tick = tickCount.incrementAndGet();

        if (onHourTick != null) {
            onHourTick.run();
        }

        // 6 ticks = 1 simulated day
        if (tick % 6 == 0 && onDayTick != null) {
            onDayTick.run();
        }
    }
    public void pause() {
        paused = true;
        logger.info("Simulation paused");
    }

    public void resume() {
        paused = false;
        logger.info("Simulation resumed");
    }
    public void scheduleDelayed(Runnable task, long delayMillis) {
        executor.schedule(() -> {
            try {
                task.run();
            } catch (Throwable t) {
                logger.error("Error during delayed task", t);
            }
        }, delayMillis, TimeUnit.MILLISECONDS);
    }

}
