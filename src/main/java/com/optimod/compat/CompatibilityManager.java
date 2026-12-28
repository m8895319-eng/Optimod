package com.optimod.compat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Detects installed optimization mods via a version lookup function
 * (in production, backed by {@code FabricLoader.getInstance()}).
 */
public final class CompatibilityManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("Optimod/Compatibility");

    private final Function<String, Optional<String>> modVersionLookup;

    public CompatibilityManager(Function<String, Optional<String>> modVersionLookup) {
        this.modVersionLookup = modVersionLookup;
    }

    public CompatibilityReport scan() {
        Map<KnownMod, String> detected = new EnumMap<>(KnownMod.class);
        for (KnownMod knownMod : KnownMod.values()) {
            try {
                Optional<String> version = modVersionLookup.apply(knownMod.modId);
                version.ifPresent(v -> detected.put(knownMod, v));
            } catch (Throwable t) {
                LOGGER.warn("[Optimod] Failed to query mod '{}': {}", knownMod.modId, t.getMessage());
            }
        }

        CompatibilityReport report = new CompatibilityReport(detected);
        if (!detected.isEmpty()) {
            LOGGER.info("[Optimod] Detected compatible optimization mods: {}", detected);
        } else {
            LOGGER.info("[Optimod] No overlapping optimization mods detected.");
        }
        return report;
    }
}
