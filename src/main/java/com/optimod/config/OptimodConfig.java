package com.optimod.config;

/**
 * Persistent configuration schema for Optimod.
 * Serialized to config/optimod.json using Gson.
 */
public final class OptimodConfig {
    public int configVersion = 1;

    // General modes
    public boolean autoMode = true;
    public boolean safeCompatibilityMode = true;
    public boolean verboseLogging = false;

    // Module toggles
    public boolean enableRenderingModule = true;
    public boolean enableMemoryModule = true;
    public boolean enableChunksModule = true;
    public boolean enableEntitiesModule = true;
    public boolean enableThreadingModule = true;

    // Memory optimization settings
    public MemorySettings memory = new MemorySettings();

    // Chunk optimization settings
    public ChunkSettings chunks = new ChunkSettings();

    // Entity optimization settings
    public EntitySettings entities = new EntitySettings();

    // Threading settings
    public ThreadingSettings threading = new ThreadingSettings();

    // Diagnostics settings
    public DiagnosticsSettings diagnostics = new DiagnosticsSettings();

    public void validate() {
        if (configVersion <= 0) {
            configVersion = 1;
        }
        if (memory == null) {
            memory = new MemorySettings();
        }
        if (chunks == null) {
            chunks = new ChunkSettings();
        }
        if (entities == null) {
            entities = new EntitySettings();
        }
        if (threading == null) {
            threading = new ThreadingSettings();
        }
        if (diagnostics == null) {
            diagnostics = new DiagnosticsSettings();
        }
        memory.validate();
        chunks.validate();
        entities.validate();
        threading.validate();
        diagnostics.validate();
    }

    public static final class MemorySettings {
        public boolean enableObjectPooling = true;
        public int maxPoolSize = 256;
        public boolean trackGcPressure = true;

        void validate() {
            if (maxPoolSize < 16) maxPoolSize = 16;
            if (maxPoolSize > 4096) maxPoolSize = 4096;
        }
    }

    public static final class ChunkSettings {
        public boolean enableLoadThrottling = true;
        public int maxDeferredChunkTasksPerTick = 8;

        void validate() {
            if (maxDeferredChunkTasksPerTick < 1) maxDeferredChunkTasksPerTick = 1;
            if (maxDeferredChunkTasksPerTick > 64) maxDeferredChunkTasksPerTick = 64;
        }
    }

    public static final class EntitySettings {
        public boolean enableVisibilityCullingPolicy = true;
        public int distantEntityCheckIntervalTicks = 10;

        void validate() {
            if (distantEntityCheckIntervalTicks < 1) distantEntityCheckIntervalTicks = 1;
            if (distantEntityCheckIntervalTicks > 40) distantEntityCheckIntervalTicks = 40;
        }
    }

    public static final class ThreadingSettings {
        public int maxBackgroundWorkers = Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors() / 2));

        void validate() {
            int maxAllowed = Math.max(1, Runtime.getRuntime().availableProcessors());
            if (maxBackgroundWorkers < 1) maxBackgroundWorkers = 1;
            if (maxBackgroundWorkers > maxAllowed) maxBackgroundWorkers = maxAllowed;
        }
    }

    public static final class DiagnosticsSettings {
        public boolean logStartupSummary = true;
        public int memoryReportIntervalSeconds = 300;

        void validate() {
            if (memoryReportIntervalSeconds < 30) memoryReportIntervalSeconds = 30;
            if (memoryReportIntervalSeconds > 3600) memoryReportIntervalSeconds = 3600;
        }
    }
}
