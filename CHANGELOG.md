# Changelog

All notable changes to this project are documented in this file.
The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.1.0] - 2026-12-01

### Added
- Authors section on the About screen.
- Link to the web version, https://medcalculatorapp.ru, on the About screen. The link is hidden in the web build.

### Fixed
- Empty or zero age and weight are reported as missing input instead of a minimum-limit violation.
- Zero months is accepted when a dosage regimen allows it.
- Calculation is disabled with a single error message when medication data fails to initialize.
- False validation errors no longer appear before dosage regimens are loaded.

### Changed
- Migrated to Clean Architecture with MVVM and a feature-first structure; behaviour and UI are unchanged.
- Medication models and shared medication UI moved to `core`.
- The data layer reads `medications.json` through the `MedicationJsonSource` seam.
- Koin modules are split by feature.

### Removed
- Unused platform API.
- Source maps and license files from the web deployment.

## [1.0.1] - 2026-11-25

### Fixed
- Fixed the bottom bar being clipped in the installed iOS web app (standalone PWA).

## [1.0.0] - 2026-11-24

### Added
- The web version (Kotlin/Wasm + Compose Multiplatform) as an installable offline PWA.
- MyTracker analytics on Android and Web; it replaces Yandex Metrica on the web.
- RuStore In-app updates on Android with a non-blocking banner and download progress.
- The deployment script for Yandex Cloud Object Storage.
