package com.optimod.compat;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Immutable snapshot of detected optimization mods and overlapping feature areas.
 */
public final class CompatibilityReport {
    private final Map<KnownMod, String> detectedMods;
    private final Set<KnownMod.FeatureArea> coveredAreas;

    public CompatibilityReport(Map<KnownMod, String> detectedMods) {
        this.detectedMods = Collections.unmodifiableMap(new EnumMap<>(detectedMods));
        EnumSet<KnownMod.FeatureArea> areas = EnumSet.noneOf(KnownMod.FeatureArea.class);
        for (KnownMod mod : detectedMods.keySet()) {
            areas.addAll(mod.coveredAreas);
        }
        this.coveredAreas = Collections.unmodifiableSet(areas);
    }

    public boolean isDetected(KnownMod mod) {
        return detectedMods.containsKey(mod);
    }

    public boolean isAreaCoveredByAnotherMod(KnownMod.FeatureArea area) {
        return coveredAreas.contains(area);
    }

    public String getModVersion(KnownMod mod) {
        return detectedMods.get(mod);
    }

    public Map<KnownMod, String> getDetectedMods() {
        return detectedMods;
    }

    public Set<KnownMod.FeatureArea> getCoveredAreas() {
        return coveredAreas;
    }

    public String findCoveringModName(KnownMod.FeatureArea area) {
        for (KnownMod mod : detectedMods.keySet()) {
            if (mod.coveredAreas.contains(area)) {
                return mod.displayName + " (" + detectedMods.get(mod) + ")";
            }
        }
        return null;
    }
}
