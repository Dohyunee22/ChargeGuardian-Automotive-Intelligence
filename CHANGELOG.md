# Changelog

## 2026-11-15 - Technical Design Milestone

- Defined the automotive charging support concept.
- Designed the fallback-aware recommendation model.
- Prepared system architecture.
- Defined data integration requirements.
- Prepared AI model development strategy.
- Designed automotive interface concepts.
- Documented twelve validation scenarios.

## 2026-12-02 - Portfolio Documentation

- Organized public-facing technical summaries.
- Separated proposed features from verified results.
- Documented implementation boundaries.
- Excluded private and confidential source documents.

## 2026-12-09 - Engineering r4 (offline research)

- Added stress-aware fallback policy, failure-wait energy and cumulative ETA evaluation.
- Added revision-bound local preview/acknowledgement and runtime Kotlin SIL.
- Added reproducible host/HTTP checks, source hashes, ADR, traceability and CI configuration.
- Preserved previous Android, Pleos and browser-demo sources; platform and browser acceptance remain unverified.

## 2026-12-09 - Engineering r5 (Android source integration + SIL)

- Directly compile shared r4 Kotlin sources into the native mobile core; use the same bounded input adapter in Android and CLI.
- Add stress controls, local preview/ACK, expiry, and input invalidation to the existing Compose simulation tab.
- Redesign runtime SIL, fix overly restrictive navigation policy, bound HTTP/JVM work, and add full vehicle inputs and simulation trace export.
- Preserve online directory, baseline engine, previous releases, and contribution records.
- Add host integration and HTTP navigation tests; Android build/device and browser status are tracked separately.
