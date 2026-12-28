package com.optimod.core;

import com.optimod.compat.CompatibilityReport;
import com.optimod.config.OptimodConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Registers, initializes, and shuts down Optimod modules independently.
 * Exceptions thrown by any module are isolated and logged cleanly.
 */
public final class ModuleManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("Optimod/ModuleManager");

    private final List<OptimodModule> modules = new ArrayList<>();
    private final Map<String, ModuleState> states = new LinkedHashMap<>();

    public void register(OptimodModule module) {
        modules.add(module);
        states.put(module.id(), ModuleState.REGISTERED);
    }

    public void initializeAll(OptimodConfig config, CompatibilityReport compatReport) {
        for (OptimodModule module : modules) {
            String id = module.id();
            if (!module.isEnabledByConfig(config)) {
                states.put(id, ModuleState.DISABLED_BY_CONFIG);
                LOGGER.info("[Optimod] Module '{}' disabled by configuration.", module.displayName());
                continue;
            }
            if (config.autoMode && module.shouldDisableForCompatibility(compatReport)) {
                states.put(id, ModuleState.DISABLED_BY_COMPAT);
                String reason = module.compatibilityDisableReason(compatReport);
                LOGGER.warn("[Optimod] Module '{}' disabled for compatibility: {}",
                        module.displayName(),
                        reason != null ? reason : "overlapping optimization detected");
                continue;
            }
            try {
                module.initialize(config);
                states.put(id, ModuleState.ACTIVE);
                LOGGER.info("[Optimod] Module '{}' initialized successfully.", module.displayName());
            } catch (Throwable t) {
                states.put(id, ModuleState.FAILED);
                LOGGER.error("[Optimod] Module '{}' failed to initialize and was isolated.",
                        module.displayName(), t);
            }
        }
    }

    public void shutdownAll() {
        for (int i = modules.size() - 1; i >= 0; i--) {
            OptimodModule module = modules.get(i);
            if (states.get(module.id()) == ModuleState.ACTIVE) {
                try {
                    module.shutdown();
                } catch (Throwable t) {
                    LOGGER.error("[Optimod] Error shutting down module '{}'.", module.displayName(), t);
                }
            }
        }
    }

    public Map<String, ModuleState> getStates() {
        return Collections.unmodifiableMap(states);
    }

    public List<OptimodModule> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public enum ModuleState {
        REGISTERED,
        ACTIVE,
        DISABLED_BY_CONFIG,
        DISABLED_BY_COMPAT,
        FAILED
    }
}
