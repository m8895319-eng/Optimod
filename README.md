# Optimod

Модульный мод-оптимизатор для **Minecraft Java Edition 26.3 ("Wilderness Bound")** на базе **Fabric**, разработанный с приоритетом на максимальную совместимость с другими модами и стабильность работы.

## Проверенные версии (декабрь 2026)

| Компонент | Версия |
| --- | --- |
| Minecraft | `26.3` ("Wilderness Bound", релиз 15 сентября 2026) |
| Java | `25` (требуется для Minecraft 26.1–26.3) |
| Fabric Loader | `0.20.1` (стабильный релиз) |
| Fabric API | `0.170.0+26.3` |

## Архитектура

Каждый модуль работает независимо через `ModuleManager` — ошибка в одном модуле изолируется и не мешает запуску остальных:

- **Core** (`com.optimod.core`) — жизненный цикл и изоляция ошибок модулей.
- **Config** (`com.optimod.config`) — постоянная JSON-конфигурация (`config/optimod.json`) с валидацией.
- **Compatibility** (`com.optimod.compat`) — определение установленных модов (`Sodium`, `Lithium`, `FerriteCore`, `ImmediatelyFast`, `Krypton`, `Iris`) и автоматическое отключение дублирующих функций.
- **Diagnostics** (`com.optimod.diagnostics`) — сводка при запуске и снимки памяти JVM.
- **Memory** (`com.optimod.memory`) — ограниченный потокобезопасный пул объектов для снижения нагрузки на GC.
- **Chunks** (`com.optimod.chunks`) — политики безопасного троттлинга фоновых задач чанков.
- **Entities** (`com.optimod.entities`) — политики проверки видимости удалённых сущностей без изменения ИИ и физики.
- **Rendering** (`com.optimod.rendering`) — клиентский модуль (автоматически отключается при наличии Sodium / ImmediatelyFast / Iris).
- **Threading** (`com.optimod.threading`) — ограниченный пул daemon-потоков для безопасных фоновых задач вне игрового состояния.

## Документация

- [Архитектура](docs/ARCHITECTURE.md)
- [Совместимость](docs/COMPATIBILITY.md)
- [Установка](docs/INSTALLATION.md)
- [Настройка](docs/CONFIGURATION.md)
- [Тестирование](docs/TESTING.md)

## Сборка

Проект настроен на сборку через GitHub Actions (JDK 25 + Gradle 8.12):

```bash
gradle check build --no-daemon
```

> **Примечание о текущей среде разработки:** в изолированной среде сборки отсутствуют JDK 25 и Gradle, поэтому компиляция JAR-файла и прогон JUnit-тестов не выполнялись локально и должны быть подтверждены в GitHub Actions.
