# Архитектура Optimod

Optimod построен по модульному принципу без агрессивных перезаписей ванильных методов (в `optimod.mixins.json` нет опасных overwrite/redirect).

## Поток запуска

1. `Optimod.onInitialize()` загружает `config/optimod.json` через `ConfigManager` и валидирует значения.
2. `CompatibilityManager.scan()` опрашивает `FabricLoader` на наличие известных оптимизационных модов.
3. `ModuleManager` регистрирует независимые модули (`memory`, `chunks`, `entities`, `threading`).
4. Для каждого модуля проверяются:
   - флаг включения в конфиге;
   - конфликт/перекрытие с обнаруженными модами (если `autoMode = true`).
5. Исключение при инициализации любого модуля перехватывается, модуль получает статус `FAILED`, остальные модули продолжают работу.
6. На клиенте `OptimodClient.onInitializeClient()` аналогично инициализирует модуль `rendering`.
7. `DiagnosticsManager` выводит сводку состояний модулей и потребления heap-памяти JVM.
