package com.optimod.entities;

import com.optimod.compat.CompatibilityReport;
import com.optimod.compat.KnownMod;
import com.optimod.config.OptimodConfig;
import com.optimod.core.OptimodModule;

/**
 * Entity optimization module.
 * Manages safe visibility-check interval policies for distant entities
 * without changing mob AI, physics, or combat logic.
 */
public final class EntitiesModule implements OptimodModule {
    private boolean active = false;
    private int distantEntityCheckIntervalTicks = 10;

    @Override
    public String id() {
        return "entities";
    }

    @Override
    public String displayName() {
        return "Entity Optimization";
    }

    @Override
    public boolean isEnabledByConfig(OptimodConfig config) {
        return config.enableEntitiesModule;
    }

    @Override
    public boolean shouldDisableForCompatibility(CompatibilityReport report) {
        return report.isAreaCoveredByAnotherMod(KnownMod.FeatureArea.ENTITIES);
    }

    @Override
    public String compatibilityDisableReason(CompatibilityReport report) {
        String mod = report.findCoveringModName(KnownMod.FeatureArea.ENTITIES);
        return mod != null ? mod + " already optimizes entity ticking" : null;
    }

    @Override
    public void initialize(OptimodConfig config) {
        this.distantEntityCheckIntervalTicks = config.entities.distantEntityCheckIntervalTicks;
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

    public int getDistantEntityCheckIntervalTicks() {
        return distantEntityCheckIntervalTicks;
    }
}
