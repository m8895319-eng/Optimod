package com.optimod;

import com.optimod.compat.CompatibilityReport;
import com.optimod.config.OptimodConfig;
import com.optimod.core.ModuleManager;
import com.optimod.rendering.RenderingModule;
import net.fabricmc.api.ClientModInitializer;

import java.util.Collections;

/**
 * Client-only entrypoint for Optimod.
 * Registers rendering optimization module independently of server modules.
 */
public final class OptimodClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModuleManager moduleManager = Optimod.getModuleManager();
        RenderingModule renderingModule = new RenderingModule();
        moduleManager.register(renderingModule);

        OptimodConfig config = Optimod.getConfig();
        CompatibilityReport report = Optimod.getCompatibilityReport()
                .orElseGet(() -> new CompatibilityReport(Collections.emptyMap()));

        ModuleManager clientOnly = new ModuleManager();
        clientOnly.register(renderingModule);
        clientOnly.initializeAll(config, report);
    }
}
