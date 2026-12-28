package com.optimod.chunks;

import com.optimod.compat.CompatibilityReport;
import com.optimod.compat.KnownMod;
import com.optimod.config.OptimodConfig;
import com.optimod.core.OptimodModule;

/**
 * Chunk optimization module.
 * Coordinates safe throttling of non-critical deferred chunk tasks
 * without altering world generation or server chunk semantics.
 */
public final class ChunksModule implements OptimodModule {
    private boolean active = false;
    private int maxDeferredChunkTasksPerTick = 8;

    @Override
    public String id() {
        return "chunks";
    }

    @Override
    public String displayName() {
        return "Chunk Optimization";
    }

    @Override
    public boolean isEnabledByConfig(OptimodConfig config) {
        return config.enableChunksModule;
    }

    @Override
    public boolean shouldDisableForCompatibility(CompatibilityReport report) {
        return report.isAreaCoveredByAnotherMod(KnownMod.FeatureArea.CHUNKS);
    }

    @Override
    public String compatibilityDisableReason(CompatibilityReport report) {
        String mod = report.findCoveringModName(KnownMod.FeatureArea.CHUNKS);
        return mod != null ? mod + " already optimizes chunk processing" : null;
    }

    @Override
    public void initialize(OptimodConfig config) {
        this.maxDeferredChunkTasksPerTick = config.chunks.maxDeferredChunkTasksPerTick;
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

    public int getMaxDeferredChunkTasksPerTick() {
        return maxDeferredChunkTasksPerTick;
    }
}
