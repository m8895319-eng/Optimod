package com.optimod;

import com.optimod.compat.CompatibilityManager;
import com.optimod.compat.CompatibilityReport;
import com.optimod.compat.KnownMod;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompatibilityManagerTest {

    @Test
    void detectsOverlappingOptimizationMods() {
        Map<String, String> installed = Map.of(
                "sodium", "0.9.2+mc26.3",
                "lithium", "0.26.3+mc26.3"
        );
        CompatibilityManager manager = new CompatibilityManager(id -> Optional.ofNullable(installed.get(id)));

        CompatibilityReport report = manager.scan();

        assertTrue(report.isDetected(KnownMod.SODIUM));
        assertTrue(report.isDetected(KnownMod.LITHIUM));
        assertFalse(report.isDetected(KnownMod.FERRITECORE));
        assertTrue(report.isAreaCoveredByAnotherMod(KnownMod.FeatureArea.RENDERING));
        assertTrue(report.isAreaCoveredByAnotherMod(KnownMod.FeatureArea.CHUNKS));
        assertTrue(report.isAreaCoveredByAnotherMod(KnownMod.FeatureArea.ENTITIES));
        assertFalse(report.isAreaCoveredByAnotherMod(KnownMod.FeatureArea.MEMORY));
    }
}
