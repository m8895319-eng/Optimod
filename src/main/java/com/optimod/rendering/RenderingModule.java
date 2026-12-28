package com.optimod.rendering;

import com.optimod.compat.CompatibilityReport;
import com.optimod.compat.KnownMod;
import com.optimod.config.OptimodConfig;
import com.optimod.core.OptimodModule;

/**
 * Client-side rendering optimization module.
 * Automatically disabled when Sodium, ImmediatelyFast, or Iris is present
 * to guarantee zero rendering conflicts.
 */
public final class RenderingModule implements OptimodModule {
    private boolean active = false;

    @Override
    public String id() {
        return "rendering";
    }

    @Override
    public String displayName() {
        return "Rendering Optimization";
    }

    @Override
    public boolean isEnabledByConfig(OptimodConfig config) {
        return config.enableRenderingModule;
    }

    @Override
    public boolean shouldDisableForCompatibility(CompatibilityReport report) {
        return report.isAreaCoveredByAnotherMod(KnownMod.FeatureArea.RENDERING);
    }

    @Override
    public String compatibilityDisableReason(CompatibilityReport report) {
        String mod = report.findCoveringModName(KnownMod.FeatureArea.RENDERING);
        return mod != null ? mod + " already handles rendering optimizations" : null;
    }

    @Override
    public void initialize(OptimodConfig config) {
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
}
