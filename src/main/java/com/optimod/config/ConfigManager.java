package com.optimod.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads, validates, and saves {@link OptimodConfig} as UTF-8 JSON.
 */
public final class ConfigManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("Optimod/Config");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private final Path configPath;
    private OptimodConfig config = new OptimodConfig();

    public ConfigManager(Path configPath) {
        this.configPath = configPath;
    }

    public OptimodConfig load() {
        if (Files.exists(configPath)) {
            try (Reader reader = Files.newBufferedReader(configPath, StandardCharsets.UTF_8)) {
                OptimodConfig loaded = GSON.fromJson(reader, OptimodConfig.class);
                if (loaded != null) {
                    loaded.validate();
                    this.config = loaded;
                    LOGGER.info("[Optimod] Loaded configuration from {}", configPath);
                    return this.config;
                }
            } catch (Exception e) {
                LOGGER.warn("[Optimod] Failed to read config from {}, falling back to defaults: {}",
                        configPath, e.getMessage());
            }
        }
        this.config = new OptimodConfig();
        this.config.validate();
        save();
        return this.config;
    }

    public void save() {
        try {
            Path parent = configPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (Writer writer = Files.newBufferedWriter(configPath, StandardCharsets.UTF_8)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            LOGGER.error("[Optimod] Failed to save configuration to {}: {}", configPath, e.getMessage());
        }
    }

    public OptimodConfig getConfig() {
        return config;
    }

    public Path getConfigPath() {
        return configPath;
    }
}
