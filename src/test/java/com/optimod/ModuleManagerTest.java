package com.optimod;

import com.optimod.compat.CompatibilityReport;
import com.optimod.compat.KnownMod;
import com.optimod.config.OptimodConfig;
import com.optimod.core.ModuleManager;
import com.optimod.core.OptimodModule;
import com.optimod.rendering.RenderingModule;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModuleManagerTest {

    @Test
    void isolatesFailingModuleFromHealthyModules() {
        ModuleManager manager = new ModuleManager();
        manager.register(new OptimodModule() {
            @Override public String id() { return "failing"; }
            @Override public String displayName() { return "Failing"; }
            @Override public boolean isEnabledByConfig(OptimodConfig config) { return true; }
            @Override public void initialize(OptimodConfig config) { throw new RuntimeException("boom"); }
            @Override public boolean isActive() { return false; }
        });
        OptimodModule healthy = new OptimodModule() {
            private boolean active;
            @Override public String id() { return "healthy"; }
            @Override public String displayName() { return "Healthy"; }
            @Override public boolean isEnabledByConfig(OptimodConfig config) { return true; }
            @Override public void initialize(OptimodConfig config) { active = true; }
            @Override public boolean isActive() { return active; }
        };
        manager.register(healthy);

        manager.initializeAll(new OptimodConfig(), new CompatibilityReport(Collections.emptyMap()));

        assertEquals(ModuleManager.ModuleState.FAILED, manager.getStates().get("failing"));
        assertEquals(ModuleManager.ModuleState.ACTIVE, manager.getStates().get("healthy"));
        assertTrue(healthy.isActive());
    }

    @Test
    void disablesRenderingModuleWhenSodiumIsDetected() {
        ModuleManager manager = new ModuleManager();
        manager.register(new RenderingModule());
        CompatibilityReport report = new CompatibilityReport(Map.of(KnownMod.SODIUM, "0.9.2+mc26.3"));

        manager.initializeAll(new OptimodConfig(), report);

        assertEquals(ModuleManager.ModuleState.DISABLED_BY_COMPAT, manager.getStates().get("rendering"));
    }
}
