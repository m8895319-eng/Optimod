package com.optimod.diagnostics;

import com.optimod.compat.CompatibilityReport;
import com.optimod.core.ModuleManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.util.Map;

/**
 * Provides structured startup summaries and safe JVM memory snapshots.
 */
public final class DiagnosticsManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("Optimod/Diagnostics");
    private static final long BYTES_PER_MIB = 1024L * 1024L;

    public void logStartupSummary(String modVersion, CompatibilityReport compatReport, ModuleManager moduleManager) {
        LOGGER.info("==================================================");
        LOGGER.info("Optimod {} initialized (Java {})", modVersion, System.getProperty("java.version"));
        LOGGER.info("Detected optimization mods: {}", compatReport.getDetectedMods().size());
        for (Map.Entry<String, ModuleManager.ModuleState> entry : moduleManager.getStates().entrySet()) {
            LOGGER.info("  - Module '{}': {}", entry.getKey(), entry.getValue());
        }
        MemorySnapshot mem = captureMemorySnapshot();
        LOGGER.info("Heap usage: {} MiB used / {} MiB committed / {} MiB max",
                mem.usedMiB(), mem.committedMiB(), mem.maxMiB());
        LOGGER.info("==================================================");
    }

    public MemorySnapshot captureMemorySnapshot() {
        MemoryMXBean mxBean = ManagementFactory.getMemoryMXBean();
        MemoryUsage heap = mxBean.getHeapMemoryUsage();
        long usedMiB = heap.getUsed() / BYTES_PER_MIB;
        long committedMiB = heap.getCommitted() / BYTES_PER_MIB;
        long maxMiB = heap.getMax() > 0 ? heap.getMax() / BYTES_PER_MIB : -1L;
        return new MemorySnapshot(usedMiB, committedMiB, maxMiB);
    }

    public record MemorySnapshot(long usedMiB, long committedMiB, long maxMiB) {
    }
}
