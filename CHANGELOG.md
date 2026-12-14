## Changelog

### Update (16/12/2026) 

### `StackWorker.kt`
* **Progress Notification Cleanup:** Added a `finally` block calling `cancelProgressNotification()` so ongoing progress notifications (`NOTIFICATION_PROGRESS_ID`) are always dismissed when a job completes, fails, or is cancelled, and reset `foregroundActive = false`.
* **Coroutine Progress Updates:** Replaced `setProgressAsync(data)` with `setProgress(data)` launched in the worker's coroutine scope to align progress reporting with coroutine cancellation.
* **Cancellation Guard (`isStopped`):** Checked `!isStopped` before dispatching progress updates and refreshing the ongoing progress notification so work stops updating immediately after cancellation.

## UI & State Architecture Refinement` 
`Theme.kt`, `MainActivity.kt`, `StackScreen.kt`, `SettingsScreen.kt`, and `StackViewModel.kt`

### Summary
Refined the Jetpack Compose UI layer, dark-theme color balance, touch ergonomics, visual hierarchy, and ViewModel state persistence/deduplication across the main stacking screen, settings screen, activity entry point, and theme configuration.

---

### 1. `Theme.kt`
* **Surface vs. Background Separation:** Updated `surface` in `StackScanDarkColors` from `#0F1115` to `#141820` while keeping `background` at `#0F1115` so top app bars and elevated surfaces have subtle visual separation against the main canvas.
* **Import Cleanup:** Organized `androidx.compose.material3` imports cleanly.

---

### 2. `MainActivity.kt`
* **Edge-to-Edge Display:** Enabled `enableEdgeToEdge()` in `onCreate` before `setContent` so system bars align cleanly with the dark theme.
* **Shared Calibration Frame Limits:** Replaced hardcoded `12` picker limits in `pickDarkFrames` and `pickFlatFrames` with `StackViewModel.MAX_DARK_FRAMES` and `StackViewModel.MAX_FLAT_FRAMES`.
* **OpenCV Load Error Feedback:** Added `viewModel.reportFatalError("Mesin pemrosesan gambar (OpenCV) gagal dimuat.")` when `OpenCVLoader.initLocal()` returns `false` instead of logging only to logcat.
* **SDK Version Constants:** Used `Build.VERSION_CODES.Q` and `Build.VERSION_CODES.TIRAMISU` instead of raw integer SDK levels (`29` and `33`).

---

### 3. `StackScreen.kt`
* **Top App Bar & Layout Polish:**
  * Updated `TopAppBar` colors (`containerColor` and `scrolledContainerColor` set to `MaterialTheme.colorScheme.surface`) and added subtle vertical spacing and `onSurfaceVariant` styling to the subtitle.
  * Standardized outer `Column` horizontal/vertical padding (`horizontal = 16.dp, vertical = 14.dp`) and added bottom spacer padding.
* **Primary Actions & Progress Card:**
  * Styled `PickSection` (`OutlinedButton`) and the primary `Stack & Simpan` `Button` with `RoundedCornerShape(14.dp)`, bolder typography, and `54.dp` height for the main CTA.
  * Wrapped the active processing state (`LinearProgressIndicator`, progress label, cancel button, and background execution note) inside a structured `Card` with a rounded progress indicator.
* **Calibration Frames & Photo List:**
  * Consolidated `DarkFramesCard` and `FlatFramesCard` into a reusable `CalibrationFrameCard` composable with clearer spacing and compact action buttons.
  * Updated `PhotoSection` and `ThumbnailItem` (`76.dp` thumbnails, bordered container, clearer badge/action spacing) and moved thumbnail decoding in `ThumbnailItem`, `ResultCard`, `HistoryRow`, and `AboutDialog` license loading to `Dispatchers.IO`.
* **Warnings, Results, and Settings Summary:**
  * Added an `onDismiss` action (`viewModel::dismissWarning`) to `WarningCard`.
  * Updated `ResultCard` metadata container styling, button shapes, secondary styling for TIFF sharing, and `FlowRow` wrapping so action buttons wrap cleanly on narrow screens.
  * Added a mode/preset badge in `SettingsSummaryCard` (`Manual`, active custom preset name, or preset label) and rounded `20.dp` shapes on `AboutDialog`, `GuideDialog`, and `HistoryDialog`.

---

### 4. `SettingsScreen.kt`
* **Navigation & Tabbed Manual Mode:**
  * Enhanced `TopAppBar` title/subtitle spacing and `scrolledContainerColor`.
  * Styled `TabRow` inside a `Surface` with a custom `SecondaryIndicator` and bold styling for the selected tab, paired with a header row containing a section label and `Reset tab ini` action.
* **Preset Selection & Custom Presets:**
  * Increased spacing (`10.dp`) between preset cards and used full `MaterialTheme.colorScheme.primaryContainer` with `1.5.dp` `primary` border on selected `PresetOption` and `CustomPresetRow` cards for stronger contrast.
  * Made `OutlinedTextField` in the custom preset save dialog `fillMaxWidth()` and trimmed whitespace when saving.
  * Replaced the single `buildString` summary block in `PresetSummaryCard` with structured `SummaryItemRow` rows.
* **Controls, Hierarchy & Touch Targets:**
  * Updated `SettingToggle` to support tapping the full row via `Modifier.toggleable(role = Role.Switch, ...)`, wrapped the title and `InfoButton` in `Modifier.weight(1f)` to prevent long labels from squeezing the `Switch`, and increased `InfoButton` touch area to `36.dp` with an `18.dp` icon.
  * Styled `SettingSlider` value readouts in a pill `Surface` and customized slider track/thumb colors.
  * Added `SubControlIndent` with `AnimatedVisibility` and a left accent bar to visually group dependent sliders (*Kekuatan warna*, *Posisi horizon*, *Kekuatan reduksi*, *Kekuatan vignette*) under their parent toggles.
  * Replaced horizontal-only chip scrolling in `SettingChips` with `FlowRow` and explicit active/inactive `FilterChip` colors and borders.

---

### 5. `StackViewModel.kt`
* **Initialization & Persistence Safety:**
  * Initialized `_ui.value` directly from the computed startup state instead of mutating inside `_ui.update`.
  * Extracted `snapshot` in `updateState` so `persist(next)` runs outside the `_ui.update` lambda.
* **History Deduplication & Warning Dismissal:**
  * Deduplicated `StackHistoryEntry` items by `uri` in `applyWorkInfo` on `WorkInfo.State.SUCCEEDED` so repeated work emissions do not duplicate entries.
  * Added `dismissWarning()` and `reportFatalError(message: String)`.
  * Updated `cancelStacking(context)` to clear `isProcessing` and surface `"Proses stacking dibatalkan."` via `warning`.
* **MIME Type Check & Constants:**
  * Wrapped `context.contentResolver.getType(uri)` in `isSupportedMime` with `try/catch` for `SecurityException`.
  * Exposed `MAX_DARK_FRAMES` and `MAX_FLAT_FRAMES` as `const val` in `companion object`.





### Fixed (15/12/2026)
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
