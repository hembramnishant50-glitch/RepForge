# Contributing to RepForge

**RepForge is 100% free and open source under the [MIT License](LICENSE).**  
Anyone is welcome to fork it, edit it, learn from it, customize it for personal use, redistribute it, or send pull requests.

## Quick Start
1. Fork and clone the repository:
   ```bash
   git clone https://github.com/hembramnishant50-glitch/RepForge.git
   cd RepForge
   ```
2. Open in **Android Studio** (JDK 17/21, Android SDK 36, Min SDK 26) or build via CLI:
   ```bash
   ./gradlew testDebugUnitTest   # Run unit tests (30/30)
   ./gradlew assembleDebug       # Build debug APK
   ./gradlew assembleRelease     # Build R8-minified release APK (~1.8 MB)
   ```

## Core Project Principles (for PRs to `main`)
If you are submitting changes back to this repo, please preserve:
1. **100% Offline:** No `INTERNET` or `ACCESS_NETWORK_STATE` permission, ads, trackers, or accounts.
2. **Push-Ups Only:** Keep the app focused strictly on bodyweight push-ups.
3. **Pure Black & White UI:** `#FFFFFF` background, `#000000` ink & borders, `0.dp` sharp corners inside the app, and borderless circular/capsule widgets (no inner squares).
4. **Real Data Only:** Every stat, chart, heatmap cell, and insight comes from Room/DataStore.
5. **Exact Rep Counting:** `1 tap = +1 rep` via `RepCounter.tap()`.

*(Of course, in your own fork you are free to change anything you like!)*

## Helpful Handover Docs
- [`AGENTS.md`](AGENTS.md) — quick guide for AI coding assistants & contributors
- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — package layout & edit recipes
- [`docs/PLANNING.md`](docs/PLANNING.md) — product spec & decisions
- [`docs/MINDMAPS.md`](docs/MINDMAPS.md) — architecture & state-machine diagrams

## Bug Reports & Ideas
Open an issue at [github.com/hembramnishant50-glitch/RepForge/issues](https://github.com/hembramnishant50-glitch/RepForge/issues).
