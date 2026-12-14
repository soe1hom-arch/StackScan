## Changelog

### Fixed
- **Sky Background Subtraction (`ImageStacker.kt`)**: Fixed `subtractSkyBackgroundPerChannel` so the modeled background gradient is properly subtracted from sky pixels rather than inadvertently added back, preventing washed-out or discolored sky backgrounds.
- **Star Alignment on Shaky/Trailed Frames (`ImageStacker.kt`)**: Prevented `starWarp` from falling back to elongated/trailed star blobs when round stars (`elongation <= 2.0`) fall below `MIN_STARS_COUNT`. Previously, smeared centroids biased affine/translation estimation and caused misaligned or shifted star stacks; shaky frames now cleanly fall back to ECC or get rejected instead of corrupting the stack.
- **Kappa-Sigma Consistency (`ImageStacker.kt`)**: Aligned the minimum sigma floor (`2.0`) and iteration behavior between the batch (`kappaSigmaMean`) and streaming (`accumulateClip`) stacking pipelines so multi-pass sigma clipping behaves consistently across memory modes.
- **Post-Processing Order (`ImageStacker.kt`)**: Applied `autoBrightness` (percentile stretch) after sky background neutralization and gradient removal so background offsets do not skew black/white point estimation.
- **Star Moment Axis Naming (`ImageStacker.kt`)**: Corrected vertical offset variable naming (`dy`) in `findStarBlobs` second-order central moment calculation for clarity and maintainability.
- **Custom Preset HDR Persistence (`StackViewModel.kt`)**: Added missing `hdr` field to `CustomPreset`, JSON serialization/deserialization, `applyTo`, and `saveCurrentAsPreset` so HDR state is preserved when saving and loading custom presets.

### Changed
- **Preset Architecture Deduplication (`ImageStacker.kt`, `StackViewModel.kt`)**: Removed the duplicate `StackPreset` definition from `com.stackscan.processing` so `com.stackscan.ui.StackPreset` remains the single source of truth across UI and ViewModel layers.
- **Astro & Sequator Preset Tuning (`StackViewModel.kt`)**:
  - Updated `ASTRO` and `DEEP_SKY` presets (`kappa` tuned to `2.2` and `2.6`, `kappaPasses` set to `3`) for cleaner outlier rejection without clipping faint stars.
  - Enabled `exposureNormalize` and `removeHotPixels` in the `SEQUATOR` preset to prevent sensor hot pixels and frame-to-frame brightness flicker from polluting `Lighten` stacks.
