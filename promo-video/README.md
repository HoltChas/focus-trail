# Focus Trail Promo Video

This Remotion project wraps a real Android demo recording. It should not recreate the Focus Trail UI in React, because the focus timing, scale, border delay, and moving highlight need to come from the actual Android app.

## Recording Asset

The current source clip is:

```text
public/recordings/focus-trail-demo-clean.mp4
```

It was captured from the sample app through `adb shell screenrecord`, then normalized to 1920x1080 at 30fps with FFmpeg.

## Re-record

From the repository root:

```bash
./gradlew :app:installDebug
adb shell am force-stop dev.holtchas.focuslab
adb shell am start -n dev.holtchas.focuslab/com.elep.focuslab.FocusCompareActivity --ez demoAutoAdvance true
adb shell screenrecord --size 1280x720 --bit-rate 8000000 --time-limit 16 /sdcard/focus-trail-demo.mp4
adb pull /sdcard/focus-trail-demo.mp4 promo-video/public/recordings/focus-trail-demo.mp4
ffmpeg -y -i promo-video/public/recordings/focus-trail-demo.mp4 \
  -vf "fps=30,scale=1920:1080:flags=lanczos" \
  -an -map 0:v:0 \
  promo-video/public/recordings/focus-trail-demo-clean.mp4
```

## Preview And Render

```bash
npm run lint
npx remotion still FocusTrailPromo --frame=120 --scale=0.25 out/real-frame-120.png
npx remotion render FocusTrailPromo out/focus-trail-github-promo.mp4 --overwrite
```

The rendered GitHub promo video is:

```text
out/focus-trail-github-promo.mp4
```
