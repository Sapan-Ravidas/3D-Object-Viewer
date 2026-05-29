# Object3D: Performance-Optimized 3D Model Viewer

A multi-instance 3D model viewer for Android built with Jetpack Compose and Sceneview.

## 3D Library: Sceneview (Filament)
This project uses [Sceneview](https://github.com/SceneView/sceneview-android), a high-level wrapper around Google's **Filament** physically-based rendering (PBR) engine.

**Why Sceneview?**
- **Native Performance:** Filament is a world-class C++ engine providing console-quality rendering on mobile.
- **Compose-First:** Seamless lifecycle and Surface management within the Compose UI tree.
- **GLB Support:** Optimized for industry-standard GLB/glTF formats.

## Architecture: Clean Architecture & UDF
The project follows **Clean Architecture** principles combined with **Unidirectional Data Flow (UDF)** to ensure scalability and high performance.

### 1. Data Layer (Repository)
- **Responsibility:** Manages asset retrieval and local caching.
- **Key Decision:** Uses **Memory-Mapped `ByteBuffer`** loading. By mapping GLB files directly to native memory, we bypass the JVM heap, reducing RAM pressure and speeding up model initialization.

### 2. Domain Layer (ViewModel & UI State)
- **Responsibility:** Centralized business logic and state management.
- **Key Decision:** Implements a single source of truth using **`StateFlow`**. The `MainUiState` encapsulates all data, while `@Stable` class markers ensure the Compose compiler can optimize recompositions.
- **Memory Safety:** A dedicated `MemoryManager` observes system `onTrimMemory` signals to prevent new model loads during resource scarcity.

### 3. UI Layer (Stateless Composables)
- **Responsibility:** Pure visual representation.
- **Key Decision:** **Stateful/Stateless Pattern.** 
    - Stateful wrappers handle side-effects (loading, lifecycle).
    - Stateless components (in `ModelContainerComponents.kt`) handle layout and rendering. This enables **Compose Previews** and isolates gesture logic using `rememberUpdatedState` to prevent stale-data bugs during dragging.

## Performance Optimizations
- **Stateless UI Pattern:** Minimizes unnecessary re-draws and makes UI logic predictable.
- **Efficient Memory Tracking:** Custom `NativeMemoryProfiler` monitors native GLB allocations that aren't visible to standard JVM profilers.
- **Recomposition Monitoring:** Custom `TrackRecompositions` tool ensures that complex 3D containers only re-render when their specific state changes.
- **Low Memory Safeguards:** Proactively manages memory pressure via `MemoryManager`.

## Build Variants
- **Debug:** Optimized for development. Includes the `PerformanceOverlay`, real-time recomposition tracking, and verbose logging.
- **Release (Signed):** Optimized for production.
    - **R8 Minification:** Code and resource shrinking for a smaller APK.
    - **Proguard Rules:** Custom rules protect native JNI interfaces required by Filament/Sceneview.
    - **AOT Compilation:** Ensures smooth 60fps performance by pre-compiling bytecode to native machine code.

## Trade-offs & Decisions
- **Manual Transform Logic:** Custom pan/zoom/resize logic for the *containers* enables a "Windowed" experience where users move models like UI elements.
- **Simplified Interaction Mode:** Toggling between "Interaction Mode" and "Transform Mode" prevents gesture conflicts between UI scrolling and 3D camera rotation.

## Future Improvements
- **Automatic LOD (Level of Detail):** Dynamic fidelity switching based on container size.
- **Texture Compression:** KTX2 support to reduce GPU memory footprint.
- **Shared Vertex Buffers:** Further optimization for multiple instances of identical models.

## Known Limitations & Bugs
- **Z-Ordering:** Isolated `SceneView` containers result in UI-order-based layering rather than true 3D intersection.
- **Initial Load Stutter:** Large GLBs (>20MB) may cause minor frame drops during native material compilation on low-end hardware.

---

## Performance Audit Report (Sample - Release Variant)
```text
====================================================
OBJECT3D PERFORMANCE AUDIT REPORT
====================================================

1. NATIVE GLB MEMORY
----------------------------------------------------
Active Models     : 5
Instance Details  : ID:2 (ASSETS), ID:3 (ASSETS), ID:4 (ASSETS), ID:5 (ASSETS), ID:6 (ASSETS)
Total Native Mem  : 61.14 MB

2. UI STABILITY (RECOMPOSITIONS)
----------------------------------------------------
MainScreen           : 1 times
free_1975_porsche_911_930_turbo.glb [ID:2] : 1 times
harley-davidson_police.glb [ID:3] : 1 times
shiba.glb [ID:4]     : 1 times
st_happens.glb [ID:5] : 1 times
toy_boat.glb [ID:6]  : 1 times
====================================================
```
