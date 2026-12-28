package com.optimod.core;

import com.optimod.compat.CompatibilityReport;
import com.optimod.config.OptimodConfig;

/**
 * Contract implemented by every independent Optimod module.
 * Failure in one module must never crash or prevent other modules from running.
 */
public interface OptimodModule {
    String id();

    String displayName();

    boolean isEnabledByConfig(OptimodConfig config);

    default boolean shouldDisableForCompatibility(CompatibilityReport report) {
        return false;
    }

    default String compatibilityDisableReason(CompatibilityReport report) {
        return null;
    }

    void initialize(OptimodConfig config);

    default void shutdown() {
        // Optional cleanup hook
    }

    boolean isActive();
}
