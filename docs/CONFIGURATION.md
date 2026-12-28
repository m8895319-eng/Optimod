# Настройка Optimod

Файл конфигурации находится по пути `config/optimod.json` (пример — `config/optimod.example.json`).

## Основные параметры

- `autoMode` (`true` по умолчанию) — автоматически отключает модули, дублирующие установленные моды оптимизации.
- `safeCompatibilityMode` (`true` по умолчанию) — безопасный режим совместимости.
- `verboseLogging` (`false` по умолчанию) — подробное логирование.
- `enableRenderingModule`, `enableMemoryModule`, `enableChunksModule`, `enableEntitiesModule`, `enableThreadingModule` — независимые переключатели каждого модуля.
- `memory.maxPoolSize` (`16`–`4096`, по умолчанию `256`) — верхний предел ограниченного пула объектов.
- `chunks.maxDeferredChunkTasksPerTick` (`1`–`64`, по умолчанию `8`) — лимит отложенных задач чанков на тик.
- `entities.distantEntityCheckIntervalTicks` (`1`–`40`, по умолчанию `10`) — интервал проверок удалённых сущностей.
- `threading.maxBackgroundWorkers` — количество daemon-потоков для безопасных фоновых задач.
