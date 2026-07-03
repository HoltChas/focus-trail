package dev.holtchas.focustrail;

import android.graphics.Color;
import android.os.Build;
import android.view.View;

/**
 * Convenience API for applying focus trail presets to existing Views.
 *
 * 给已有 View 快速接入焦点流光的便捷入口。适合不想改布局层级、只想绑定焦点效果的场景。
 */
public final class FocusTrailHelper {
    /** Default card focus scale. 默认卡片获焦放大比例。 */
    public static final float DEFAULT_FOCUSED_SCALE = 1.08f;
    /** Banner/card-row focus scale. 横幅卡片获焦放大比例。 */
    public static final float BANNER_FOCUSED_SCALE = 1.03f;
    /** Small action button focus scale. 操作按钮获焦放大比例。 */
    public static final float ACTION_BUTTON_FOCUSED_SCALE = 1.12f;
    /** Wide button focus scale. 宽按钮获焦放大比例。 */
    public static final float WIDE_BUTTON_FOCUSED_SCALE = 1.06f;

    private static final long DEFAULT_ANIMATION_DURATION = 120L;
    private static final int REMOTE_TRAIL_GLOW_ALPHA = 50;

    private static final FocusTrailEffect.Config ENTRY_REMOTE_TRAIL =
            new FocusTrailEffect.Config(
                    8f,
                    12f,
                    2.8f,
                    12f,
                    Color.WHITE,
                    1000L,
                    10000L,
                    126,
                    REMOTE_TRAIL_GLOW_ALPHA,
                    255,
                    0.16f,
                    42f,
                    4.8f,
                    FocusTrailEffect.Config.ShapeMode.ROUNDED);

    private static final FocusTrailEffect.Config BANNER_REMOTE_TRAIL =
            new FocusTrailEffect.Config(
                    10f,
                    13f,
                    3.2f,
                    15f,
                    Color.WHITE,
                    1000L,
                    10000L,
                    168,
                    72,
                    255,
                    0.18f,
                    56f,
                    5.2f,
                    FocusTrailEffect.Config.ShapeMode.ROUNDED);

    private static final FocusTrailEffect.Config ACTION_REMOTE_TRAIL =
            new FocusTrailEffect.Config(
                    0f,
                    12f,
                    2.8f,
                    10f,
                    Color.WHITE,
                    1000L,
                    10000L,
                    126,
                    REMOTE_TRAIL_GLOW_ALPHA,
                    255,
                    0.18f,
                    28f,
                    4.2f,
                    FocusTrailEffect.Config.ShapeMode.PILL);

    private static final FocusTrailEffect.Config STATUS_PILL_REMOTE_TRAIL =
            new FocusTrailEffect.Config(
                    0f,
                    12f,
                    1.8f,
                    8f,
                    Color.WHITE,
                    1000L,
                    10000L,
                    96,
                    50,
                    230,
                    0.34f,
                    72f,
                    4.4f,
                    5f,
                    false,
                    FocusTrailEffect.Config.ShapeMode.PILL);

    private FocusTrailHelper() {
    }

    /**
     * Callback invoked when a bound view gains focus.
     *
     * 绑定的 View 获焦时回调，通常用于同步标题、描述或滚动位置。
     */
    public interface OnFocusedListener {
        void onFocused(View view);
    }

    /**
     * Binds scale and focus trail behavior using a preset inferred from the scale value.
     *
     * 使用与放大比例匹配的默认预设，批量绑定放大和焦点流光效果。
     */
    public static void bindTrailScaleFocus(OnFocusedListener listener,
                                           float focusedScale,
                                           View... views) {
        bindTrailScaleFocus(listener, focusedScale, resolveTrailConfig(focusedScale), views);
    }

    /**
     * Binds scale and focus trail behavior with a custom trail config.
     *
     * 使用自定义流光配置，批量绑定放大和焦点流光效果。
     */
    public static void bindTrailScaleFocus(OnFocusedListener listener,
                                           float focusedScale,
                                           FocusTrailEffect.Config trailConfig,
                                           View... views) {
        for (View view : views) {
            if (view == null) {
                continue;
            }
            view.setFocusable(true);
            view.setFocusableInTouchMode(true);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                view.setDefaultFocusHighlightEnabled(false);
            }
            view.setOnFocusChangeListener((target, hasFocus) -> {
                applyTrailScale(target, hasFocus, focusedScale, trailConfig);
                if (hasFocus && listener != null) {
                    listener.onFocused(target);
                }
            });
        }
    }

    /**
     * Applies or clears the default focus trail immediately.
     *
     * 立即应用或清除默认焦点流光，适合自己管理 OnFocusChangeListener 的场景。
     */
    public static void applyTrailScale(View target, boolean hasFocus, float focusedScale) {
        applyTrailScale(target, hasFocus, focusedScale, resolveTrailConfig(focusedScale));
    }

    /**
     * Applies or clears a custom focus trail immediately.
     *
     * 立即应用或清除自定义焦点流光，适合外部自行控制焦点状态。
     */
    public static void applyTrailScale(View target,
                                       boolean hasFocus,
                                       float focusedScale,
                                       FocusTrailEffect.Config trailConfig) {
        applyTrailFocusEffect(target, hasFocus, focusedScale, target, trailConfig);
    }

    /**
     * Applies the pill-shaped preset for status chips or compact buttons.
     *
     * 应用胶囊形预设，适合状态标签或紧凑按钮。
     */
    public static void applyStatusPillTrail(View target, boolean hasFocus, float focusedScale) {
        applyTrailFocusEffect(target, hasFocus, focusedScale, target, STATUS_PILL_REMOTE_TRAIL);
    }

    public static void applyStatusPillTrail(View target,
                                            boolean hasFocus,
                                            float focusedScale,
                                            FocusTrailEffect.Config trailConfig) {
        applyTrailFocusEffect(target, hasFocus, focusedScale, target, trailConfig);
    }

    /**
     * Applies the banner preset to a card or hero item.
     *
     * 应用横幅卡片预设，适合大卡片或主视觉入口。
     */
    public static void applyBannerTrailFocus(View target, boolean hasFocus) {
        applyBannerTrailFocus(target, target, hasFocus, BANNER_REMOTE_TRAIL);
    }

    public static void applyBannerTrailFocus(View target,
                                             boolean hasFocus,
                                             FocusTrailEffect.Config trailConfig) {
        applyBannerTrailFocus(target, target, hasFocus, trailConfig);
    }

    public static void applyBannerTrailFocus(View contentTarget,
                                             View frameTarget,
                                             boolean hasFocus,
                                             FocusTrailEffect.Config trailConfig) {
        View actualTarget = frameTarget == null ? contentTarget : frameTarget;
        if (actualTarget == null) {
            return;
        }
        View scaleTarget = frameTarget == null ? contentTarget : frameTarget;
        if (contentTarget != null && contentTarget != scaleTarget) {
            contentTarget.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(DEFAULT_ANIMATION_DURATION)
                    .start();
            contentTarget.setZ(0f);
        }
        if (scaleTarget != null) {
            scaleTarget.animate()
                    .scaleX(hasFocus ? BANNER_FOCUSED_SCALE : 1f)
                    .scaleY(hasFocus ? BANNER_FOCUSED_SCALE : 1f)
                    .setDuration(DEFAULT_ANIMATION_DURATION)
                    .start();
        }
        actualTarget.setZ(hasFocus ? 1f : 0f);
        FocusTrailEffect.apply(actualTarget, hasFocus, trailConfig);
    }

    /**
     * Creates a mutable builder from the scale-matched default preset.
     *
     * 从与放大比例匹配的默认预设创建 Builder，便于只改少量参数。
     */
    public static FocusTrailEffect.Config.Builder newTrailConfigBuilder(float focusedScale) {
        return resolveTrailConfig(focusedScale).toBuilder();
    }

    /**
     * Creates a builder for the banner preset.
     *
     * 创建横幅卡片预设的 Builder。
     */
    public static FocusTrailEffect.Config.Builder newBannerTrailConfigBuilder() {
        return BANNER_REMOTE_TRAIL.toBuilder();
    }

    /**
     * Creates a builder for the pill/status preset.
     *
     * 创建胶囊状态预设的 Builder。
     */
    public static FocusTrailEffect.Config.Builder newStatusPillTrailConfigBuilder() {
        return STATUS_PILL_REMOTE_TRAIL.toBuilder();
    }

    private static void applyTrailFocusEffect(View scaleTarget,
                                              boolean hasFocus,
                                              float focusedScale,
                                              View trailTarget,
                                              FocusTrailEffect.Config trailConfig) {
        View actualTrailTarget = trailTarget == null ? scaleTarget : trailTarget;
        if (scaleTarget == null && actualTrailTarget == null) {
            return;
        }
        if (scaleTarget != null) {
            float scale = hasFocus ? focusedScale : 1f;
            scaleTarget.animate()
                    .scaleX(scale)
                    .scaleY(scale)
                    .setDuration(DEFAULT_ANIMATION_DURATION)
                    .start();
            scaleTarget.setZ(hasFocus ? 1f : 0f);
        }
        if (actualTrailTarget != null && actualTrailTarget != scaleTarget) {
            actualTrailTarget.setZ(hasFocus ? 1f : 0f);
        }
        FocusTrailEffect.apply(actualTrailTarget, hasFocus, trailConfig);
    }

    private static FocusTrailEffect.Config resolveTrailConfig(float focusedScale) {
        if (approximately(focusedScale, ACTION_BUTTON_FOCUSED_SCALE)
                || approximately(focusedScale, WIDE_BUTTON_FOCUSED_SCALE)) {
            return ACTION_REMOTE_TRAIL;
        }
        return ENTRY_REMOTE_TRAIL;
    }

    private static boolean approximately(float value, float expected) {
        return Math.abs(value - expected) < 0.001f;
    }
}
