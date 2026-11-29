# Сейна — личный репетитор — Android

Offline-first Android study companion featuring Seina, a tsundere-style tutor.

## Current starter features
- Jetpack Compose interface with Home, Subjects, Practice, Progress and Chat sections.
- Algebra practice: fractions, simplification and step-by-step feedback.
- Geometry practice: visual angle/triangle diagrams drawn with Canvas.
- Local progress persistence with SharedPreferences.
- Offline scripted tutor responses (this is not yet a local language model).

## Build
Open this project in Android Studio (Giraffe or newer), install Android SDK 35, then run the app.
Or use the included GitHub Actions workflow to build a debug APK.

## Next milestones
1. Add exact textbook editions and chapter-indexed lesson content.
2. Integrate a compatible on-device language model after testing the exact OPPO model/RAM.
3. Replace placeholder character art with approved transparent sprite sheets based on the supplied character reference.
4. Add more subjects, lessons, accessibility and tests.

No network permission is requested in this initial offline prototype.


## Character
The in-app tutor is named Сейна. Her default personality is tsundere; the app includes selectable communication styles.


## Local AI direction (offline)

The Android app is being prepared for Google's **LiteRT-LM Kotlin API** (not the older MediaPipe LLM Inference API, which Google now marks maintenance-only).

- Runtime dependency: `com.google.ai.edge.litertlm:litertlm-android:0.18.0`.
- Initial model target: **Gemma 3 1B IT**, in Google's LiteRT-LM `.litertlm` format.
- The model is a separate on-device file (hundreds of MB to a few GB depending on packaging/quantization), not embedded in the APK. The app must offer an explicit local file import and keep all prompts and lesson data on-device.
- 8 GB RAM is a reasonable starting point for testing a 1B-class model, but speed and memory use depend on the exact OPPO chipset and available RAM. We must benchmark on the actual phone before promising performance.
- The current chat still uses built-in fallback replies. Adding the dependency alone does **not** mean model inference is already connected.

Google's current Kotlin guide: https://developers.google.com/edge/litert-lm/android
