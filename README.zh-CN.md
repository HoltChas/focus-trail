# Focus Trail

[English](README.md) | [简体中文](README.zh-CN.md)

一个轻量级 Android TV 焦点动效库，支持 View 和 Jetpack Compose。通过可直接套用的 View 容器或纯 Compose 包装组件，为电视卡片添加延迟边框、流动高光、外发光和获焦放大效果。

![Focus Trail demo](docs/focus-trail-demo.gif)

## 模块

- `focus-trail`：View 体系可复用 Android Library。
- `focus-trail-compose`：纯 Compose Canvas 实现。
- `app`：示例应用，包含 Native View 和 Compose 两个 demo 入口。

## 安装

推送 GitHub release tag 后，可以通过 JitPack 接入：

```gradle
repositories {
    maven { url = uri("https://jitpack.io") }
}

dependencies {
    implementation "com.github.holtchas.focus-trail:focus-trail:0.2.0"

    // 可选：Compose 版本。
    implementation "com.github.holtchas.focus-trail:focus-trail-compose:0.2.0"
}
```

后续如果发布到 Maven Central，也可以改用正式坐标：

```gradle
dependencies {
    implementation "dev.holtchas:focus-trail:0.2.0"
    implementation "dev.holtchas:focus-trail-compose:0.2.0"
}
```

本地开发可以先发布到 Maven Local：

```bash
./gradlew :focus-trail:publishToMavenLocal :focus-trail-compose:publishToMavenLocal
```

View 项目接入：

```gradle
repositories {
    mavenLocal()
}

dependencies {
    implementation "dev.holtchas:focus-trail:0.2.0"
}
```

Compose 项目接入：

```gradle
repositories {
    mavenLocal()
}

dependencies {
    implementation "dev.holtchas:focus-trail-compose:0.2.0"
}
```

## View 用法

如果可以包一层布局，直接使用 `FocusTrailLayout`：

```xml
<dev.holtchas.focustrail.FocusTrailLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="240dp"
    android:layout_height="160dp"
    android:focusable="true"
    android:padding="16dp"
    app:focusTrailStartDelay="1000"
    app:focusTrailCornerRadius="20dp"
    app:focusTrailPadding="12dp"
    app:focusTrailBorderWidth="2.8dp"
    app:focusTrailStaticBorderWidth="2.8dp"
    app:focusTrailGlowWidth="12dp"
    app:focusTrailStaticColor="#7EFFFFFF"
    app:focusTrailColor="#FFFFFFFF"
    app:focusTrailLengthRatio="0.16"
    app:focusTrailMinLength="42dp"
    app:focusTrailScale="1.08">

    <!-- 你的海报、卡片或按钮内容 -->

</dev.holtchas.focustrail.FocusTrailLayout>
```

如果已有生产页面，不方便改布局结构，可以直接绑定现有 View：

```java
FocusTrailHelper.bindTrailScaleFocus(
        focusedView -> updatePreview(focusedView),
        FocusTrailHelper.DEFAULT_FOCUSED_SCALE,
        posterCard,
        secondPosterCard,
        thirdPosterCard);
```

需要精细调参时：

```java
FocusTrailEffect.Config config = FocusTrailEffect.Config.builder()
        .trailPaddingDp(12f)
        .borderWidthDp(2.8f)
        .staticBorderWidthDp(2.8f)
        .glowWidthDp(12f)
        .baseColor(Color.WHITE)
        .color(Color.WHITE)
        .baseAlpha(126)
        .glowAlpha(50)
        .highlightAlpha(255)
        .highlightLengthFraction(0.16f)
        .minHighlightLengthDp(42f)
        .drawOppositeTrail(true)
        .build();

FocusTrailHelper.applyTrailScale(cardView, hasFocus, 1.08f, config);
```

## Compose 用法

Compose 版入口是 `FocusTrailBox`。业务侧自己持有焦点状态，然后传入 `active`：

```kotlin
val style = FocusTrailDefaults.tvCardStyle(
    cornerRadius = 20.dp,
    borderWidth = 2.8.dp,
    trailPadding = 12.dp,
    glowWidth = 12.dp,
    trailLengthRatio = 0.16f,
    minTrailLength = 42.dp,
    focusScale = 1.08f
)

FocusTrailBox(
    modifier = Modifier.size(width = 240.dp, height = 160.dp),
    active = isFocused,
    style = style
) {
    // 你的 Compose 卡片内容
}
```

## 常用配置

- `focusTrailStartDelay`：焦点获得后多久开始出现边框。
- `focusTrailStaticColor`：静态底边框颜色。
- `focusTrailStaticBorderWidth`：静态底边框宽度。
- `focusTrailColor`：移动高光和外发光颜色。
- `focusTrailBorderWidth`：移动高光宽度。
- `focusTrailGlowWidth`：外发光宽度。
- `focusTrailLengthRatio`：移动高光占整条路径的比例。
- `focusTrailScale`：获得焦点后的放大比例。
- `focusTrailAutoRaiseZ`：获得焦点时是否自动抬高 Z 轴。
- `focusTrailDisableAncestorClipping`：是否关闭父布局裁剪，让外发光能画出卡片外。

## 构建与运行 demo

```bash
./gradlew :focus-trail:assembleRelease :focus-trail-compose:assembleRelease :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n dev.holtchas.focuslab/com.elep.focuslab.FocusCompareActivity
```

## 宣传视频

`promo-video` 使用 Remotion 包装真实 Android demo 录屏。录屏素材放在：

```text
promo-video/public/recordings/focus-trail-demo-clean.mp4
```

重新渲染：

```bash
cd promo-video
npx remotion render FocusTrailPromo out/focus-trail-github-promo.mp4
```

## License

MIT
