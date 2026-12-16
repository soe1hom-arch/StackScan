# StackScan

**Multi-frame photo stacking for Android** — aligns and stacks multiple exposures into a single clean, sharp, detailed image. 100% offline, no data leaves your device.

## Highlights

- **Sequator-quality pipeline** — per-frame polynomial background extraction, percentile histogram stretch, post-stack gradient removal, and background neutralization.
- **5 stacking algorithms** — Real (kappa-sigma), Lighten, Median, Trails, and Align only.
- **Rotation-tolerant star alignment** — round-star anchor filtering (`elongation <= 2.0`), Lowe's ratio matching, and RANSAC affine with ECC fallback and frame quality/shake safeguards.
- **Pro streaming mode** — handles larger frame counts with controlled memory usage and RAW/DNG support.
- **Dark & flat frame calibration** — applied before alignment across processing paths.
- **16-bit RAW/DNG** — native 16-bit decode via LibRaw JNI.
- **Auto sky detection** — per-pixel sky mask, ground freeze, vignette correction, light pollution reduction, hot pixel removal, and star color enhancement.
- **Professional output** — JPG + 16-bit TIFF with ICC profiles (sRGB / Adobe RGB / Display P3), 300 DPI, HDR compositing, and white balance adjustment (2700–10000 K).
- **Presets** — General, Astro, Deep-sky, Sequator, Manual, and custom presets with full parameter and HDR persistence.
- **Background processing** — WorkManager with progress notifications and history tracking.

## Quick Start

1. Pick **2+ photos** of the same scene from your gallery.
2. Choose a preset or tune parameters in **Settings** (or leave defaults).
3. Tap **Stack & Save** → result is saved to `Pictures/StackScan`.

## Build

```bash
# Prerequisites: JDK 17, Android SDK, NDK
./gradlew :app:assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```


## Architecture

```text
app/src/main/
├── assets/licenses/          # Third-party license texts
├── java/com/stackscan/
│   ├── MainActivity.kt       # Entry point, photo picker, OpenCV init
│   ├── ui/                   # StackScreen, SettingsScreen, StackViewModel
│   ├── processing/
│   │   ├── ImageStacker.kt   # Core pipeline: align → stack → post-process → output
│   │   ├── BitmapLoader.kt   # Decode, downscale, EXIF orientation
│   │   ├── ImageSaver.kt     # Gallery save (JPG + TIFF)
│   │   ├── RawDecoder.kt     # 16-bit RAW via LibRaw JNI
│   │   └── TiffEncoder.kt    # 16-bit TIFF encoder (multi-strip + ICC)
│   └── work/StackWorker.kt   # Background stacking (WorkManager)
├── cpp/
│   ├── rawdecoder.cpp        # JNI bridge
│   └── libraw/               # LibRaw vendor (unmodified)
scripts/
├── build-raw-libs.sh         # Build librawdecoder.so
└── gen_icc.py                # ICC profile generator
```

## Tech Stack

| Component | Technology | License |
|---|---|---|
| UI | Kotlin + Jetpack Compose (Material 3) | Apache 2.0 |
| Image Processing | OpenCV 4.13 | Apache 2.0 |
| RAW Decode | LibRaw 0.21.3 (NDK/JNI) | LGPL 2.1 / CDDL 1.0 |
| Background Tasks | WorkManager | Apache 2.0 |
| Language | Kotlin 2.0 | Apache 2.0 |

## Changelog

Full release history and detailed changes are available in [CHANGELOG.md](https://github.com/soe1hom-arch/StackScan/blob/main/CHANGELOG.md).

## Limitations

- Needs 2+ photos of the same scene — stacking cannot invent missing detail or recover severe motion blur inside a single shaky frame.
- Built-in camera night mode often stacks internally before saving (shifted/ghosted stars). Use RAW or disable night mode for best results.
- High-resolution RAW files (48MP+) are slower to process — prefer Fast or HD quality on mobile devices.
- Full/Original quality adapts to available device memory (auto-downscale on lower-RAM devices).
- Up to 16 frames in batch mode; larger sets use streaming mode.

## Contributing
[Bug reports](https://github.com/soe1hom-arch/StackScan/issues?q=is%3Aissue+%28category%3Aplanned+OR+category%3Astarted%29+label%3Abug), suggestions, and code contributions are welcome. Please open an [issue](https://github.com/soe1hom-arch/StackScan/issues) to discuss substantial changes before submitting a [pull request](https://github.com/soe1hom-arch/StackScan/pulls).

## Licensing and acknowledgements

StackScan is licensed under [Apache 2.0](https://github.com/soe1hom-arch/StackScan/blob/main/LICENSE). Third-party licenses are listed in [THIRD_PARTY_LICENSES.md](https://github.com/soe1hom-arch/StackScan/blob/main/THIRD_PARTY_LICENSES.md) and bundled in the APK.

## Privacy

100% offline. No internet permission, no data collection, no telemetry, and no ads. Full details are available in [PRIVACY.md](https://github.com/soe1hom-arch/StackScan/blob/main/PRIVACY.md).
