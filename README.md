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
