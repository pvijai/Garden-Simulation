package com.example.garden_simulation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/// Central simulation time source (Singleton).
/// One "tick" here represents one simulated hour.
/// After 6 ticks we consider that 1 simulated day has passed
public class Schedular {
    // 10 seconds real time = 1 simulated 1/6th day
    // For Submission this should be set to 10 minutes which is 600_000
    public static final long TICK_INTERVAL = 600_000L;
    private volatile boolean paused = false;

    private static final Logger logger = LogManager.getLogger(Schedular.class);

    // Singleton instance
    private static volatile Schedular instance;
    private static final Object lock = new Object();

    private ScheduledExecutorService executor;
    private final long tickMillis;
    private final AtomicInteger tickCount = new AtomicInteger(0);
    private volatile boolean started = false;
    private ScheduledFuture<?> scheduledTask;

    private Runnable onHourTick;   // called every simulated hour
    private Runnable onDayTick;    // called every simulated day (6 hours)

    /// Private constructor to enforce singleton pattern.
    private Schedular() {
        this.tickMillis = TICK_INTERVAL;
        createExecutor();
    }

    /// Creates a new executor service. Called during initialization and after stop() if restarting.
    private void createExecutor() {
        if (executor != null && !executor.isShutdown()) {
            logger.warn("Creating new executor while old one is still active - shutting down old executor first");
            executor.shutdownNow();
        }
        this.executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "SimulationScheduler");
            t.setDaemon(true);
            return t;
        });
    }

    /// Gets the singleton instance of the scheduler.
    /// Thread-safe lazy initialization.
    /// @return The singleton Schedular instance
    public static Schedular getInstance() {
        if (instance == null) {
            synchronized (lock) {
                if (instance == null) {
                    instance = new Schedular();
                    logger.info("Created singleton Schedular instance");
                }
            }
        }
        return instance;
    }

    /// Sets what will happen when an hour tick happens
    public void setOnHourTick(Runnable onHourTick) {
        this.onHourTick = onHourTick;
    }

    /// Sets what will happen when a day tick happens
    public void setOnDayTick(Runnable onDayTick) {
        this.onDayTick = onDayTick;
    }

    /// Starts the ticking of the scheduler
    public void start() {
        if (started) {
            logger.warn("Scheduler already started - ignoring duplicate start() call. Thread: {}", Thread.currentThread().getName());
            return;
        }
        // If executor was shut down (from previous stop()), create a new one
        if (executor == null || executor.isShutdown()) {
            logger.info("Executor was shut down - creating new executor for restart");
            createExecutor();
        }
        logger.info("Starting scheduler - Thread: {}, Instance: {}", Thread.currentThread().getName(), this.hashCode());
        scheduledTask = executor.scheduleAtFixedRate(this::safeTick, tickMillis, tickMillis, TimeUnit.MILLISECONDS);
        started = true;
        logger.info("SimulationScheduler started ({} ms per simulated hour) - Instance: {}", tickMillis, this.hashCode());
    }

    /// Stops the ticking of the scheduler
    public void stop() {
        if (!started) {
            logger.debug("Scheduler not started, nothing to stop");
            return;
        }
        logger.info("Stopping scheduler - Instance: {}", this.hashCode());
        started = false; // Set this first to prevent new ticks
        if (scheduledTask != null) {
            scheduledTask.cancel(false);
            scheduledTask = null;
        }
        executor.shutdownNow();
        try {
            // Wait for executor to terminate
            if (!executor.awaitTermination(2, TimeUnit.SECONDS)) {
                logger.warn("Executor did not terminate within timeout - forcing shutdown");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Interrupted while waiting for executor termination");
        }
        logger.info("SimulationScheduler stopped - Instance: {}", this.hashCode());
    }

    /// Catches any error during a tick and continues execution
    private void safeTick() {
        try {
            tick();
        } catch (Throwable t) {
            logger.error("Error during simulation tick", t);
        }
    }

    /// Determines whether this tick is an hour tick or a day tick
    private void tick() {
        if (paused) {
            return;
        }
        int tick = tickCount.incrementAndGet();
        logger.debug("Scheduler tick #{} - Instance: {}", tick, this.hashCode());

        if (onHourTick != null) {
            onHourTick.run();
        }

        // 6 ticks = 1 simulated day
        if (tick % 6 == 0 && onDayTick != null) {
            onDayTick.run();
        }
    }

    /// Pauses all ticks in the scheduler
    public void pause() {
        paused = true;
        logger.info("Simulation paused");
    }

    /// Resumes scheduler ticking
    public void resume() {
        paused = false;
        logger.info("Simulation resumed");
    }


}
