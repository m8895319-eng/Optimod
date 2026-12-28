# Changelog

All notable changes to Optimod will be documented in this file.

## [0.1.0-alpha.1] - 2026-12-28
### Added
- Standalone Gradle + Fabric Loom project targeting Minecraft **26.3**, Java **25**, Fabric Loader **0.20.1**, and Fabric API **0.170.0+26.3**.
- Modular, fault-isolated architecture (`Core`, `Config`, `Compatibility`, `Diagnostics`, `Memory`, `Chunks`, `Entities`, `Rendering`, `Threading`).
- Automatic compatibility scanner that detects `Sodium`, `Lithium`, `FerriteCore`, `ImmediatelyFast`, `Krypton`, and `Iris` and disables overlapping modules when `autoMode` is enabled.
- Persistent JSON configuration (`config/optimod.json`) with validation and clamping.
- Bounded, lock-free object pool (`MemoryModule.BoundedObjectPool`) for reducing GC pressure.
- Safe bounded daemon worker pool (`ThreadingModule`) for non-game-state background work.
- JUnit 5 unit tests for configuration, compatibility detection, module fault isolation, and object pooling.
- GitHub Actions workflow (`.github/workflows/build.yml`) for JDK 25 build, test, artifact upload, and tag-based releases.
- Russian documentation in `README.md` and `docs/`.
