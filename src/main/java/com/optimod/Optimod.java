package com.optimod;

import com.optimod.chunks.ChunksModule;
import com.optimod.compat.CompatibilityManager;
import com.optimod.compat.CompatibilityReport;
import com.optimod.config.ConfigManager;
import com.optimod.config.OptimodConfig;
import com.optimod.core.ModuleManager;
import com.optimod.diagnostics.DiagnosticsManager;
import com.optimod.entities.EntitiesModule;
import com.optimod.memory.MemoryModule;
import com.optimod.threading.ThreadingModule;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.Optional;

/**
 * Common entrypoint for Optimod (runs on both client and dedicated server).
 */
public final class Optimod implements ModInitializer {
    public static final String MOD_ID = "optimod";
    public static final Logger LOGGER = LoggerFactory.getLogger("Optimod");

    private static ConfigManager configManager;
    private static CompatibilityReport compatibilityReport;
    private static final ModuleManager MODULE_MANAGER = new ModuleManager();
    private static final DiagnosticsManager DIAGNOSTICS = new DiagnosticsManager();

    @Override
    public void onInitialize() {
        FabricLoader loader = FabricLoader.getInstance();
        Path configPath = loader.getConfigDir().resolve("optimod.json");
        configManager = new ConfigManager(configPath);
        OptimodConfig config = configManager.load();

        CompatibilityManager compatManager = new CompatibilityManager(modId ->
                loader.getModContainer(modId)
                        .map(c -> c.getMetadata().getVersion().getFriendlyString()));
        compatibilityReport = compatManager.scan();

        MODULE_MANAGER.register(new MemoryModule());
        MODULE_MANAGER.register(new ChunksModule());
        MODULE_MANAGER.register(new EntitiesModule());
        MODULE_MANAGER.register(new ThreadingModule());

        MODULE_MANAGER.initializeAll(config, compatibilityReport);

        if (config.diagnostics.logStartupSummary) {
            String version = loader.getModContainer(MOD_ID)
                    .map(c -> c.getMetadata().getVersion().getFriendlyString())
                    .orElse("unknown");
            DIAGNOSTICS.logStartupSummary(version, compatibilityReport, MODULE_MANAGER);
        }

        Runtime.getRuntime().addShutdownHook(new Thread(MODULE_MANAGER::shutdownAll, "optimod-shutdown"));
    }

    public static OptimodConfig getConfig() {
        return configManager != null ? configManager.getConfig() : new OptimodConfig();
    }

    public static Optional<CompatibilityReport> getCompatibilityReport() {
        return Optional.ofNullable(compatibilityReport);
    }

    public static ModuleManager getModuleManager() {
        return MODULE_MANAGER;
    }

    public static DiagnosticsManager getDiagnostics() {
        return DIAGNOSTICS;
    }
}
