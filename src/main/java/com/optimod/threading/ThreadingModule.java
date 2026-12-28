package com.optimod.threading;

import com.optimod.config.OptimodConfig;
import com.optimod.core.OptimodModule;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Provides a bounded daemon thread pool for safe, non-game-state background work
 * (diagnostics, config I/O, async telemetry). Never mutates Minecraft world/entity state.
 */
public final class ThreadingModule implements OptimodModule {
    private ExecutorService executor;
    private boolean active = false;

    @Override
    public String id() {
        return "threading";
    }

    @Override
    public String displayName() {
        return "Safe Background Threading";
    }

    @Override
    public boolean isEnabledByConfig(OptimodConfig config) {
        return config.enableThreadingModule;
    }

    @Override
    public void initialize(OptimodConfig config) {
        int workers = config.threading.maxBackgroundWorkers;
        AtomicInteger counter = new AtomicInteger(1);
        ThreadFactory factory = runnable -> {
            Thread thread = new Thread(runnable, "optimod-worker-" + counter.getAndIncrement());
            thread.setDaemon(true);
            thread.setPriority(Thread.NORM_PRIORITY - 1);
            return thread;
        };
        this.executor = Executors.newFixedThreadPool(workers, factory);
        this.active = true;
    }

    public Future<?> submit(Runnable task) {
        if (!active || executor == null || executor.isShutdown()) {
            throw new IllegalStateException("ThreadingModule is not active");
        }
        return executor.submit(task);
    }

    @Override
    public void shutdown() {
        active = false;
        if (executor != null) {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(2, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    @Override
    public boolean isActive() {
        return active;
    }
}
