package dev.holtchas.focustrail;

import android.graphics.Color;

/**
 * Immutable configuration for the View-based focus trail.
 *
 * View 版焦点流光的不可变配置，适合在多个卡片或入口之间复用同一套视觉参数。
 */
public class FocusTrailConfig {
    /** Shape type. Use {@link FocusTrailLayout#SHAPE_ROUND_RECT} or {@link FocusTrailLayout#SHAPE_CIRCLE}. 形状类型。 */
    public final int shape;
    /** One full trail loop duration in milliseconds. 流光完整跑一圈的时长，单位毫秒。 */
    public final long durationMs;
    /** Delay before the trail animation starts after focus is gained. 获焦后流光启动前的延迟。 */
    public final long startDelayMs;
    /** Corner radius in pixels for rounded-rect shapes. 圆角矩形的圆角半径，单位 px。 */
    public final float cornerRadiusPx;
    /** Inset from the view bounds to the trail path. 流光路径相对 View 边界的内缩距离。 */
    public final float trailPaddingPx;
    /** Stroke width for the moving highlight. 运动高亮段的描边宽度。 */
    public final float borderWidthPx;
    /** Glow stroke width around the moving highlight. 流光外发光宽度。 */
    public final float glowWidthPx;
    /** Stroke width for the static base border. 静态底边框宽度。 */
    public final float staticBorderWidthPx;
    /** Color of the static base border. 静态底边框颜色。 */
    public final int staticColor;
    /** Color of the moving trail highlight. 运动流光颜色。 */
    public final int trailColor;
    /** Alpha for the static base border, clamped to 0..255. 静态底边框透明度。 */
    public final int baseAlpha;
    /** Alpha for the glow layer, clamped to 0..255. 发光层透明度。 */
    public final int glowAlpha;
    /** Alpha for the brightest part of the moving highlight. 流光高亮核心透明度。 */
    public final int highlightAlpha;
    /** Fraction of the path occupied by the moving highlight. 流光段占整条路径的比例。 */
    public final float trailLengthRatio;
    /** Minimum moving highlight length in pixels. 流光段的最小长度，单位 px。 */
    public final float minTrailLengthPx;
    /** Number of moving highlight segments. 流光段数量。 */
    public final int segmentCount;
    /** Scale applied while the view is focused. 获焦时 View 的放大比例。 */
    public final float focusScale;
    /** Whether the focused view should be raised above neighbors. 获焦时是否自动抬高 Z 轴。 */
    public final boolean autoRaiseZ;
    /** Whether parent clipping should be disabled so glow/scale can overflow. 是否关闭父容器裁剪，让发光和放大不被截断。 */
    public final boolean disableAncestorClipping;
    /** Whether to draw the inner trail. 是否绘制内侧流光。 */
    public final boolean drawInnerTrail;
    /** Whether to draw the mirrored/opposite trail segment. 是否绘制对向流光段。 */
    public final boolean drawOppositeTrail;

    protected FocusTrailConfig() {
        shape = FocusTrailLayout.SHAPE_ROUND_RECT;
        durationMs = 10000L;
        startDelayMs = 0L;
        cornerRadiusPx = 40f;
        trailPaddingPx = 24f;
        borderWidthPx = 5f;
        glowWidthPx = 24f;
        staticBorderWidthPx = 5f;
        staticColor = 0x78FFFFFF;
        trailColor = Color.WHITE;
        baseAlpha = 126;
        glowAlpha = 50;
        highlightAlpha = 255;
        trailLengthRatio = 0.18f;
        minTrailLengthPx = 42f;
        segmentCount = 1;
        focusScale = 1.06f;
        autoRaiseZ = true;
        disableAncestorClipping = true;
        drawInnerTrail = true;
        drawOppositeTrail = true;
    }

    private FocusTrailConfig(Builder builder) {
        shape = builder.shape;
        durationMs = Math.max(100L, builder.durationMs);
        startDelayMs = Math.max(0L, builder.startDelayMs);
        cornerRadiusPx = Math.max(0f, builder.cornerRadiusPx);
        trailPaddingPx = Math.max(0f, builder.trailPaddingPx);
        borderWidthPx = Math.max(1f, builder.borderWidthPx);
        glowWidthPx = Math.max(1f, builder.glowWidthPx);
        staticBorderWidthPx = Math.max(1f, builder.staticBorderWidthPx);
        staticColor = builder.staticColor;
        trailColor = builder.trailColor;
        baseAlpha = clampAlpha(builder.baseAlpha);
        glowAlpha = clampAlpha(builder.glowAlpha);
        highlightAlpha = clampAlpha(builder.highlightAlpha);
        trailLengthRatio = Math.max(0.02f, Math.min(builder.trailLengthRatio, 0.9f));
        minTrailLengthPx = Math.max(0f, builder.minTrailLengthPx);
        segmentCount = Math.max(1, builder.segmentCount);
        focusScale = Math.max(1f, builder.focusScale);
        autoRaiseZ = builder.autoRaiseZ;
        disableAncestorClipping = builder.disableAncestorClipping;
        drawInnerTrail = builder.drawInnerTrail;
        drawOppositeTrail = builder.drawOppositeTrail;
    }

    /**
     * Creates a builder with TV-friendly defaults.
     *
     * 创建带电视卡片默认参数的 Builder。
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Returns a builder initialized with this config.
     *
     * 基于当前配置继续修改。
     */
    public Builder toBuilder() {
        return new Builder(this);
    }

    /**
     * Builder for {@link FocusTrailConfig}. All size values use pixels.
     *
     * {@link FocusTrailConfig} 的构建器。所有尺寸参数都使用 px，便于和 View/XML 尺寸保持一致。
     */
    public static final class Builder {
        private int shape = FocusTrailLayout.SHAPE_ROUND_RECT;
        private long durationMs = 10000L;
        private long startDelayMs = 0L;
        private float cornerRadiusPx = 40f;
        private float trailPaddingPx = 24f;
        private float borderWidthPx = 5f;
        private float glowWidthPx = 24f;
        private float staticBorderWidthPx = 5f;
        private int staticColor = 0x78FFFFFF;
        private int trailColor = Color.WHITE;
        private int baseAlpha = 126;
        private int glowAlpha = 50;
        private int highlightAlpha = 255;
        private float trailLengthRatio = 0.18f;
        private float minTrailLengthPx = 42f;
        private int segmentCount = 1;
        private float focusScale = 1.06f;
        private boolean autoRaiseZ = true;
        private boolean disableAncestorClipping = true;
        private boolean drawInnerTrail = true;
        private boolean drawOppositeTrail = true;

        private Builder() {
        }

        private Builder(FocusTrailConfig config) {
            shape = config.shape;
            durationMs = config.durationMs;
            startDelayMs = config.startDelayMs;
            cornerRadiusPx = config.cornerRadiusPx;
            trailPaddingPx = config.trailPaddingPx;
            borderWidthPx = config.borderWidthPx;
            glowWidthPx = config.glowWidthPx;
            staticBorderWidthPx = config.staticBorderWidthPx;
            staticColor = config.staticColor;
            trailColor = config.trailColor;
            baseAlpha = config.baseAlpha;
            glowAlpha = config.glowAlpha;
            highlightAlpha = config.highlightAlpha;
            trailLengthRatio = config.trailLengthRatio;
            minTrailLengthPx = config.minTrailLengthPx;
            segmentCount = config.segmentCount;
            focusScale = config.focusScale;
            autoRaiseZ = config.autoRaiseZ;
            disableAncestorClipping = config.disableAncestorClipping;
            drawInnerTrail = config.drawInnerTrail;
            drawOppositeTrail = config.drawOppositeTrail;
        }

        public Builder shape(int value) {
            shape = value;
            return this;
        }

        public Builder durationMs(long value) {
            durationMs = value;
            return this;
        }

        public Builder startDelayMs(long value) {
            startDelayMs = value;
            return this;
        }

        public Builder cornerRadiusPx(float value) {
            cornerRadiusPx = value;
            return this;
        }

        public Builder trailPaddingPx(float value) {
            trailPaddingPx = value;
            return this;
        }

        public Builder borderWidthPx(float value) {
            borderWidthPx = value;
            return this;
        }

        public Builder glowWidthPx(float value) {
            glowWidthPx = value;
            return this;
        }

        public Builder staticBorderWidthPx(float value) {
            staticBorderWidthPx = value;
            return this;
        }

        public Builder staticColor(int value) {
            staticColor = value;
            return this;
        }

        public Builder trailColor(int value) {
            trailColor = value;
            return this;
        }

        public Builder baseAlpha(int value) {
            baseAlpha = value;
            return this;
        }

        public Builder glowAlpha(int value) {
            glowAlpha = value;
            return this;
        }

        public Builder highlightAlpha(int value) {
            highlightAlpha = value;
            return this;
        }

        public Builder trailLengthRatio(float value) {
            trailLengthRatio = value;
            return this;
        }

        public Builder minTrailLengthPx(float value) {
            minTrailLengthPx = value;
            return this;
        }

        public Builder segmentCount(int value) {
            segmentCount = value;
            return this;
        }

        public Builder focusScale(float value) {
            focusScale = value;
            return this;
        }

        public Builder autoRaiseZ(boolean value) {
            autoRaiseZ = value;
            return this;
        }

        public Builder disableAncestorClipping(boolean value) {
            disableAncestorClipping = value;
            return this;
        }

        public Builder drawInnerTrail(boolean value) {
            drawInnerTrail = value;
            return this;
        }

        public Builder drawOppositeTrail(boolean value) {
            drawOppositeTrail = value;
            return this;
        }

        public FocusTrailConfig build() {
            return new FocusTrailConfig(this);
        }
    }

    private static int clampAlpha(int value) {
        return Math.max(0, Math.min(value, 255));
    }
}
