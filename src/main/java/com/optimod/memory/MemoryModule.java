package com.optimod.memory;

import com.optimod.compat.CompatibilityReport;
import com.optimod.compat.KnownMod;
import com.optimod.config.OptimodConfig;
import com.optimod.core.OptimodModule;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Memory optimization module providing bounded, thread-safe object pooling
 * to reduce short-lived allocations and GC pressure without risking leaks.
 */
public final class MemoryModule implements OptimodModule {
    private boolean active = false;
    private int maxPoolSize = 256;
    private boolean poolingEnabled = true;

    @Override
    public String id() {
        return "memory";
    }

    @Override
    public String displayName() {
        return "Memory & GC Optimization";
    }

    @Override
    public boolean isEnabledByConfig(OptimodConfig config) {
        return config.enableMemoryModule;
    }

    @Override
    public boolean shouldDisableForCompatibility(CompatibilityReport report) {
        return report.isAreaCoveredByAnotherMod(KnownMod.FeatureArea.MEMORY);
    }

    @Override
    public String compatibilityDisableReason(CompatibilityReport report) {
        String mod = report.findCoveringModName(KnownMod.FeatureArea.MEMORY);
        return mod != null ? mod + " already optimizes memory usage" : null;
    }

    @Override
    public void initialize(OptimodConfig config) {
        this.poolingEnabled = config.memory.enableObjectPooling;
        this.maxPoolSize = config.memory.maxPoolSize;
        this.active = true;
    }

    @Override
    public void shutdown() {
        this.active = false;
    }

    @Override
    public boolean isActive() {
        return active;
    }

    public <T> BoundedObjectPool<T> createPool(Supplier<T> factory, Consumer<T> resetter) {
        return new BoundedObjectPool<>(factory, resetter, poolingEnabled ? maxPoolSize : 0);
    }

    /**
     * Lock-free bounded pool that never grows past {@code capacity}.
     */
    public static final class BoundedObjectPool<T> {
        private final ConcurrentLinkedQueue<T> queue = new ConcurrentLinkedQueue<>();
        private final AtomicInteger size = new AtomicInteger(0);
        private final Supplier<T> factory;
        private final Consumer<T> resetter;
        private final int capacity;

        public BoundedObjectPool(Supplier<T> factory, Consumer<T> resetter, int capacity) {
            this.factory = factory;
            this.resetter = resetter;
            this.capacity = Math.max(0, capacity);
        }

        public T acquire() {
            if (capacity == 0) {
                return factory.get();
            }
            T item = queue.poll();
            if (item != null) {
                size.decrementAndGet();
                return item;
            }
            return factory.get();
        }

        public void release(T item) {
            if (item == null || capacity == 0) {
                return;
            }
            if (size.get() >= capacity) {
                return;
            }
            resetter.accept(item);
            if (size.incrementAndGet() <= capacity) {
                queue.offer(item);
            } else {
                size.decrementAndGet();
            }
        }

        public int currentSize() {
            return Math.max(0, size.get());
        }

        public int capacity() {
            return capacity;
        }
    }
}
