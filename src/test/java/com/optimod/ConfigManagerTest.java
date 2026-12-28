package com.optimod;

import com.optimod.config.ConfigManager;
import com.optimod.config.OptimodConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigManagerTest {

    @Test
    void createsDefaultConfigWhenMissing(@TempDir Path tempDir) {
        Path configPath = tempDir.resolve("optimod.json");
        ConfigManager manager = new ConfigManager(configPath);

        OptimodConfig config = manager.load();

        assertTrue(Files.exists(configPath));
        assertTrue(config.autoMode);
        assertTrue(config.safeCompatibilityMode);
        assertTrue(config.enableMemoryModule);
    }

    @Test
    void persistsAndClampsModifiedValues(@TempDir Path tempDir) {
        Path configPath = tempDir.resolve("optimod.json");
        ConfigManager manager = new ConfigManager(configPath);
        OptimodConfig config = manager.load();
        config.enableRenderingModule = false;
        config.memory.maxPoolSize = 999999;
        config.validate();
        manager.save();

        ConfigManager reloadedManager = new ConfigManager(configPath);
        OptimodConfig reloaded = reloadedManager.load();

        assertFalse(reloaded.enableRenderingModule);
        assertEquals(4096, reloaded.memory.maxPoolSize);
    }
}
