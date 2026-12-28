package com.optimod.compat;

import java.util.Set;

/**
 * Registry of known optimization mods and the feature areas they cover.
 * Used to conditionally disable overlapping optimizations and prevent conflicts.
 */
public enum KnownMod {
    SODIUM("sodium", "Sodium", Set.of(FeatureArea.RENDERING, FeatureArea.CHUNKS)),
    LITHIUM("lithium", "Lithium", Set.of(FeatureArea.CHUNKS, FeatureArea.ENTITIES)),
    FERRITECORE("ferritecore", "FerriteCore", Set.of(FeatureArea.MEMORY)),
    IMMEDIATELYFAST("immediatelyfast", "ImmediatelyFast", Set.of(FeatureArea.RENDERING)),
    KRYPTON("krypton", "Krypton", Set.of(FeatureArea.NETWORKING)),
    IRIS("iris", "Iris", Set.of(FeatureArea.RENDERING));

    public final String modId;
    public final String displayName;
    public final Set<FeatureArea> coveredAreas;

    KnownMod(String modId, String displayName, Set<FeatureArea> coveredAreas) {
        this.modId = modId;
        this.displayName = displayName;
        this.coveredAreas = coveredAreas;
    }

    public enum FeatureArea {
        RENDERING,
        MEMORY,
        CHUNKS,
        ENTITIES,
        NETWORKING
    }
}
