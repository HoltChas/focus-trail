# Focus Trail Lab

An Android TV focus-effect playground for experimenting with a rounded rectangle border, a moving white highlight, and a subtle outer glow.

This project is intentionally small:

- Plain Android View drawing.
- No Compose dependency.
- No AppCompat or Material dependency.
- Landscape-first layout for TV / set-top-box demos.

## What It Shows

The sample draws a focus card that combines:

- a fixed rounded border,
- a moving highlight along the border,
- a soft outside trail,
- long-duration animation suitable for TV remote focus states.

## Build

```bash
./gradlew :app:assembleDebug
```

## Install To A Device

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n dev.haocong.focuslab/com.elep.focuslab.FocusCompareActivity
```

## Notes

The demo is extracted from a production TV focus experiment and simplified into a standalone open-source playground. The effect code is meant to be easy to read and tweak before being copied into a real Android TV project.

## License

MIT
