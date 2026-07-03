package dev.holtchas.focustrail;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Region;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;


/**
 * Overlay renderer for drawing focus trails around any target View.
 *
 * 基于 ViewOverlay 的焦点流光渲染器，可在不包裹布局的情况下给任意 View 添加边框和流光。
 */
public final class FocusTrailEffect {
    private static final long BASE_BORDER_FADE_DURATION_MS = 360L;
    private static final long TRAIL_FADE_DURATION_MS = 480L;

    private FocusTrailEffect() {
    }

    /**
     * Immutable overlay effect configuration. Size values are expressed in dp.
     *
     * overlay 流光效果的不可变配置。尺寸参数使用 dp，方便直接按视觉稿调参。
     */
    public static final class Config {
        /**
         * Shape mode used by the overlay path.
         *
         * overlay 路径形状模式。
         */
        public enum ShapeMode {
            /** Rounded rectangle path. 圆角矩形路径。 */
            ROUNDED,
            /** Pill path using half-height radius. 胶囊路径，圆角按高度一半计算。 */
            PILL
        }

        public final float cornerRadiusDp;
        public final float trailPaddingDp;
        public final float borderWidthDp;
        public final float staticBorderWidthDp;
        public final float glowWidthDp;
        public final int baseColor;
        public final int color;
        public final long trailDelayMs;
        public final long trailDurationMs;
        public final int baseAlpha;
        public final int glowAlpha;
        public final int highlightAlpha;
        public final float highlightLengthFraction;
        public final float minHighlightLengthDp;
        public final float headRadiusDp;
        public final float outerGapDp;
        public final boolean drawInnerTrail;
        public final boolean drawOppositeTrail;
        public final ShapeMode shapeMode;

        public Config(float cornerRadiusDp,
                      float trailPaddingDp,
                      float borderWidthDp,
                      float glowWidthDp,
                      int color,
                      long trailDelayMs,
                      long trailDurationMs,
                      int baseAlpha,
                      int glowAlpha,
                      int highlightAlpha,
                      float highlightLengthFraction,
                      float minHighlightLengthDp,
                      float headRadiusDp,
                      ShapeMode shapeMode) {
            this(cornerRadiusDp,
                    trailPaddingDp,
                    borderWidthDp,
                    borderWidthDp,
                    glowWidthDp,
                    color,
                    color,
                    trailDelayMs,
                    trailDurationMs,
                    baseAlpha,
                    glowAlpha,
                    highlightAlpha,
                    highlightLengthFraction,
                    minHighlightLengthDp,
                    headRadiusDp,
                    0f,
                    true,
                    true,
                    shapeMode);
        }

        public Config(float cornerRadiusDp,
                      float trailPaddingDp,
                      float borderWidthDp,
                      float glowWidthDp,
                      int color,
                      long trailDelayMs,
                      long trailDurationMs,
                      int baseAlpha,
                      int glowAlpha,
                      int highlightAlpha,
                      float highlightLengthFraction,
                      float minHighlightLengthDp,
                      float headRadiusDp,
                      float outerGapDp,
                      boolean drawInnerTrail,
                      ShapeMode shapeMode) {
            this(cornerRadiusDp,
                    trailPaddingDp,
                    borderWidthDp,
                    borderWidthDp,
                    glowWidthDp,
                    color,
                    color,
                    trailDelayMs,
                    trailDurationMs,
                    baseAlpha,
                    glowAlpha,
                    highlightAlpha,
                    highlightLengthFraction,
                    minHighlightLengthDp,
                    headRadiusDp,
                    outerGapDp,
                    drawInnerTrail,
                    true,
                    shapeMode);
        }

        public Config(float cornerRadiusDp,
                      float trailPaddingDp,
                      float borderWidthDp,
                      float glowWidthDp,
                      int color,
                      long trailDelayMs,
                      long trailDurationMs,
                      int baseAlpha,
                      int glowAlpha,
                      int highlightAlpha,
                      float highlightLengthFraction,
                      float minHighlightLengthDp,
                      float headRadiusDp,
                      float outerGapDp,
                      boolean drawInnerTrail,
                      boolean drawOppositeTrail,
                      ShapeMode shapeMode) {
            this(cornerRadiusDp,
                    trailPaddingDp,
                    borderWidthDp,
                    borderWidthDp,
                    glowWidthDp,
                    color,
                    color,
                    trailDelayMs,
                    trailDurationMs,
                    baseAlpha,
                    glowAlpha,
                    highlightAlpha,
                    highlightLengthFraction,
                    minHighlightLengthDp,
                    headRadiusDp,
                    outerGapDp,
                    drawInnerTrail,
                    drawOppositeTrail,
                    shapeMode);
        }

        private Config(float cornerRadiusDp,
                       float trailPaddingDp,
                       float borderWidthDp,
                       float staticBorderWidthDp,
                       float glowWidthDp,
                       int baseColor,
                       int color,
                       long trailDelayMs,
                       long trailDurationMs,
                       int baseAlpha,
                       int glowAlpha,
                       int highlightAlpha,
                       float highlightLengthFraction,
                       float minHighlightLengthDp,
                       float headRadiusDp,
                       float outerGapDp,
                       boolean drawInnerTrail,
                       boolean drawOppositeTrail,
                       ShapeMode shapeMode) {
            this.cornerRadiusDp = cornerRadiusDp;
            this.trailPaddingDp = trailPaddingDp;
            this.borderWidthDp = borderWidthDp;
            this.staticBorderWidthDp = staticBorderWidthDp;
            this.glowWidthDp = glowWidthDp;
            this.baseColor = baseColor;
            this.color = color;
            this.trailDelayMs = trailDelayMs;
            this.trailDurationMs = trailDurationMs;
            this.baseAlpha = clampAlpha(baseAlpha);
            this.glowAlpha = clampAlpha(glowAlpha);
            this.highlightAlpha = clampAlpha(highlightAlpha);
            this.highlightLengthFraction = clampFraction(highlightLengthFraction);
            this.minHighlightLengthDp = Math.max(0f, minHighlightLengthDp);
            this.headRadiusDp = Math.max(0f, headRadiusDp);
            this.outerGapDp = Math.max(0f, outerGapDp);
            this.drawInnerTrail = drawInnerTrail;
            this.drawOppositeTrail = drawOppositeTrail;
            this.shapeMode = shapeMode;
        }

        /**
         * Creates a builder with TV-friendly defaults.
         *
         * 创建带电视焦点默认参数的 Builder。
         */
        public static Builder builder() {
            return new Builder();
        }

        /**
         * Creates a builder initialized from an existing config.
         *
         * 基于已有配置创建 Builder，适合只覆盖少量参数。
         */
        public static Builder builder(Config config) {
            return new Builder(config);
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
         * Builder for {@link Config}. All size values use dp.
         *
         * {@link Config} 的构建器。所有尺寸参数都使用 dp。
         */
        public static final class Builder {
            private float cornerRadiusDp = 8f;
            private float trailPaddingDp = 12f;
            private float borderWidthDp = 2.8f;
            private float staticBorderWidthDp = 2.8f;
            private float glowWidthDp = 12f;
            private int baseColor = Color.WHITE;
            private int color = Color.WHITE;
            private long trailDelayMs = 1000L;
            private long trailDurationMs = 10000L;
            private int baseAlpha = 126;
            private int glowAlpha = 50;
            private int highlightAlpha = 255;
            private float highlightLengthFraction = 0.16f;
            private float minHighlightLengthDp = 42f;
            private float headRadiusDp = 4.8f;
            private float outerGapDp = 0f;
            private boolean drawInnerTrail = true;
            private boolean drawOppositeTrail = true;
            private ShapeMode shapeMode = ShapeMode.ROUNDED;

            private Builder() {
            }

            private Builder(Config config) {
                cornerRadiusDp = config.cornerRadiusDp;
                trailPaddingDp = config.trailPaddingDp;
                borderWidthDp = config.borderWidthDp;
                staticBorderWidthDp = config.staticBorderWidthDp;
                glowWidthDp = config.glowWidthDp;
                baseColor = config.baseColor;
                color = config.color;
                trailDelayMs = config.trailDelayMs;
                trailDurationMs = config.trailDurationMs;
                baseAlpha = config.baseAlpha;
                glowAlpha = config.glowAlpha;
                highlightAlpha = config.highlightAlpha;
                highlightLengthFraction = config.highlightLengthFraction;
                minHighlightLengthDp = config.minHighlightLengthDp;
                headRadiusDp = config.headRadiusDp;
                outerGapDp = config.outerGapDp;
                drawInnerTrail = config.drawInnerTrail;
                drawOppositeTrail = config.drawOppositeTrail;
                shapeMode = config.shapeMode;
            }

            public Builder cornerRadiusDp(float value) {
                cornerRadiusDp = value;
                return this;
            }

            public Builder trailPaddingDp(float value) {
                trailPaddingDp = value;
                return this;
            }

            /**
             * Sets both moving and static border width.
             *
             * 同时设置运动流光和静态底边框宽度。
             */
            public Builder borderWidthDp(float value) {
                borderWidthDp = value;
                staticBorderWidthDp = value;
                return this;
            }

            /**
             * Sets only the static base border width.
             *
             * 只设置静态底边框宽度，不影响运动流光宽度。
             */
            public Builder staticBorderWidthDp(float value) {
                staticBorderWidthDp = value;
                return this;
            }

            public Builder glowWidthDp(float value) {
                glowWidthDp = value;
                return this;
            }

            public Builder color(int value) {
                color = value;
                return this;
            }

            public Builder baseColor(int value) {
                baseColor = value;
                return this;
            }

            public Builder trailDelayMs(long value) {
                trailDelayMs = value;
                return this;
            }

            public Builder trailDurationMs(long value) {
                trailDurationMs = value;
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

            public Builder highlightLengthFraction(float value) {
                highlightLengthFraction = value;
                return this;
            }

            public Builder minHighlightLengthDp(float value) {
                minHighlightLengthDp = value;
                return this;
            }

            public Builder headRadiusDp(float value) {
                headRadiusDp = value;
                return this;
            }

            public Builder outerGapDp(float value) {
                outerGapDp = value;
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

            public Builder shapeMode(ShapeMode value) {
                shapeMode = value;
                return this;
            }

            /**
             * Builds an immutable config with validated ranges.
             *
             * 构建不可变配置，并对透明度、时长和尺寸做安全约束。
             */
            public Config build() {
                return new Config(this);
            }
        }

        private Config(Builder builder) {
            cornerRadiusDp = Math.max(0f, builder.cornerRadiusDp);
            trailPaddingDp = Math.max(0f, builder.trailPaddingDp);
            borderWidthDp = Math.max(1f, builder.borderWidthDp);
            staticBorderWidthDp = Math.max(1f, builder.staticBorderWidthDp);
            glowWidthDp = Math.max(1f, builder.glowWidthDp);
            baseColor = builder.baseColor;
            color = builder.color;
            trailDelayMs = Math.max(0L, builder.trailDelayMs);
            trailDurationMs = Math.max(100L, builder.trailDurationMs);
            baseAlpha = clampAlpha(builder.baseAlpha);
            glowAlpha = clampAlpha(builder.glowAlpha);
            highlightAlpha = clampAlpha(builder.highlightAlpha);
            highlightLengthFraction = clampFraction(builder.highlightLengthFraction);
            minHighlightLengthDp = Math.max(0f, builder.minHighlightLengthDp);
            headRadiusDp = Math.max(0f, builder.headRadiusDp);
            outerGapDp = Math.max(0f, builder.outerGapDp);
            drawInnerTrail = builder.drawInnerTrail;
            drawOppositeTrail = builder.drawOppositeTrail;
            shapeMode = builder.shapeMode == null ? ShapeMode.ROUNDED : builder.shapeMode;
        }
    }

    /**
     * Applies the overlay trail when focused, or removes it when focus is lost.
     *
     * 获焦时应用 overlay 流光，失焦时移除。传入 null 配置也会清除效果。
     */
    public static void apply(View target, boolean hasFocus, Config config) {
        if (target == null) {
            return;
        }
        Controller controller = getController(target);
        if (!hasFocus || config == null) {
            controller.hide();
            return;
        }
        controller.show(config);
    }

    private static Controller getController(View target) {
        Object tag = target.getTag(R.id.focus_trail_controller);
        if (tag instanceof Controller) {
            return (Controller) tag;
        }
        Controller controller = new Controller(target);
        target.setTag(R.id.focus_trail_controller, controller);
        return controller;
    }

    private static final class Controller implements View.OnLayoutChangeListener, View.OnAttachStateChangeListener {
        private final View target;
        private final TrailDrawable drawable = new TrailDrawable();
                private ValueAnimator baseAnimator;
                private ValueAnimator trailFadeAnimator;
                private ValueAnimator trailAnimator;
                private ViewGroup overlayHost;
        private boolean addedToOverlay;

        private Controller(View target) {
            this.target = target;
        }

        private void show(Config config) {
            drawable.updateConfig(target, config);
            ensureAdded();
            updateBounds();
            startEffects(config);
        }

        private void hide() {
            cancelEffects();
            drawable.reset();
            if (!addedToOverlay) {
                return;
            }
            removeFromOverlay();
            target.removeOnLayoutChangeListener(this);
            target.removeOnAttachStateChangeListener(this);
            addedToOverlay = false;
            overlayHost = null;
        }

        private void ensureAdded() {
            ViewGroup currentHost = getOverlayHost();
            if (addedToOverlay && overlayHost == currentHost) {
                return;
            }
            if (addedToOverlay) {
                removeFromOverlay();
            }
            overlayHost = currentHost;
            if (overlayHost != null) {
                overlayHost.getOverlay().add(drawable);
            } else {
                target.getOverlay().add(drawable);
            }
            if (!addedToOverlay) {
                target.addOnLayoutChangeListener(this);
                target.addOnAttachStateChangeListener(this);
            }
            addedToOverlay = true;
        }

                private ViewGroup getOverlayHost() {
            return target.getParent() instanceof ViewGroup ? (ViewGroup) target.getParent() : null;
        }

        private void removeFromOverlay() {
            if (overlayHost != null) {
                overlayHost.getOverlay().remove(drawable);
            } else {
                target.getOverlay().remove(drawable);
            }
        }

        private void startEffects(Config config) {
            cancelEffects();
            drawable.reset();

            baseAnimator = ValueAnimator.ofFloat(0f, 1f);
            baseAnimator.setInterpolator(new DecelerateInterpolator());
            baseAnimator.setDuration(BASE_BORDER_FADE_DURATION_MS);
            baseAnimator.setStartDelay(config.trailDelayMs);
            baseAnimator.addUpdateListener(animation -> {
                updateBounds();
                drawable.setBaseProgress((float) animation.getAnimatedValue());
            });
            baseAnimator.start();

            trailFadeAnimator = ValueAnimator.ofFloat(0f, 1f);
            trailFadeAnimator.setInterpolator(new DecelerateInterpolator());
            trailFadeAnimator.setDuration(TRAIL_FADE_DURATION_MS);
            trailFadeAnimator.setStartDelay(config.trailDelayMs + BASE_BORDER_FADE_DURATION_MS);
            trailFadeAnimator.addUpdateListener(animation ->
                    drawable.setTrailFadeProgress((float) animation.getAnimatedValue()));
            trailFadeAnimator.start();

            trailAnimator = ValueAnimator.ofFloat(0f, 1f);
            trailAnimator.setInterpolator(new LinearInterpolator());
            trailAnimator.setDuration(config.trailDurationMs);
            trailAnimator.setStartDelay(config.trailDelayMs + BASE_BORDER_FADE_DURATION_MS);
            trailAnimator.setRepeatCount(ValueAnimator.INFINITE);
            trailAnimator.addUpdateListener(animation ->
                    drawable.setProgress((float) animation.getAnimatedValue()));
            trailAnimator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationStart(Animator animation) {
                    updateBounds();
                    drawable.setTrailVisible(true);
                }

                @Override
                public void onAnimationCancel(Animator animation) {
                    drawable.setTrailVisible(false);
                    drawable.setProgress(0f);
                }

                @Override
                public void onAnimationEnd(Animator animation) {
                    drawable.setTrailVisible(false);
                }
            });
            trailAnimator.start();
        }

        private void cancelEffects() {
            if (baseAnimator != null) {
                baseAnimator.cancel();
                baseAnimator = null;
            }
            if (trailFadeAnimator != null) {
                trailFadeAnimator.cancel();
                trailFadeAnimator = null;
            }
            if (trailAnimator != null) {
                trailAnimator.cancel();
                trailAnimator = null;
            }
        }

        private void updateBounds() {
            int trailPaddingPx = drawable.getTrailPaddingPx();
            if (overlayHost != null) {
                float scaleX = target.getScaleX();
                float scaleY = target.getScaleY();
                float left = target.getX() + target.getPivotX() * (1f - scaleX) - trailPaddingPx;
                float top = target.getY() + target.getPivotY() * (1f - scaleY) - trailPaddingPx;
                float right = left + target.getWidth() * scaleX + trailPaddingPx * 2f;
                float bottom = top + target.getHeight() * scaleY + trailPaddingPx * 2f;
                drawable.setBounds(Math.round(left),
                        Math.round(top),
                        Math.round(right),
                        Math.round(bottom));
                return;
            }
            drawable.setBounds(-trailPaddingPx,
                    -trailPaddingPx,
                    target.getWidth() + trailPaddingPx,
                    target.getHeight() + trailPaddingPx);
        }

        @Override
        public void onLayoutChange(View v,
                                   int left,
                                   int top,
                                   int right,
                                   int bottom,
                                   int oldLeft,
                                   int oldTop,
                                   int oldRight,
                                   int oldBottom) {
            updateBounds();
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            updateBounds();
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            hide();
        }
    }

    private static final class TrailDrawable extends Drawable {
        private final Paint baseBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint highlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rectF = new RectF();
        private final RectF outerRectF = new RectF();
        private final RectF cornerArcRect = new RectF();
        private final Path borderPath = new Path();
        private final Path outerTrailPath = new Path();
        private final Path targetClipPath = new Path();
        private final Path segmentPath = new Path();
        private final Path tempPath = new Path();
        private final PathMeasure pathMeasure = new PathMeasure();
        private final PathMeasure outerPathMeasure = new PathMeasure();
        private final float[] segmentStart = new float[2];
        private final float[] segmentEnd = new float[2];
        private float density = 1f;
        private float cornerRadiusPx;
        private float drawRadiusPx;
        private float outerRadiusPx;
        private float borderWidthPx;
        private float staticBorderWidthPx;
        private float highlightWidthPx;
        private float glowWidthPx;
        private float outerGapPx;
        private float highlightLengthFraction = 0.12f;
        private float minHighlightLengthPx;
        private float totalLength;
        private float outerTotalLength;
        private float highlightLengthPx;
        private float outerHighlightLengthPx;
        private float progress;
        private float baseProgress;
        private float trailFadeProgress;
        private int trailPaddingPx;
        private int baseColor = Color.WHITE;
        private int color = Color.WHITE;
        private int baseAlpha = 126;
        private int glowAlpha = 172;
        private int highlightAlpha = 255;
        private int segmentSlices = 6;
        private boolean drawInnerTrail = true;
        private boolean drawOppositeTrail = true;
        private boolean trailVisible;
        private Config.ShapeMode shapeMode = Config.ShapeMode.ROUNDED;
        private static final float[] HIGHLIGHT_STOPS =
                new float[]{0f, 0.26f, 0.42f, 0.58f, 0.74f, 1f};
        private static final float[] HIGHLIGHT_ALPHA_FACTORS =
                new float[]{0f, 0.42f, 1f, 1f, 0.42f, 0f};
        private static final int MAX_RANGE_STOP_COUNT = HIGHLIGHT_STOPS.length + 2;
        private final int[][] rangeColorsByCount = new int[MAX_RANGE_STOP_COUNT + 1][];
        private final float[][] rangeStopsByCount = new float[MAX_RANGE_STOP_COUNT + 1][];

        private TrailDrawable() {
            baseBorderPaint.setStyle(Paint.Style.STROKE);
            highlightPaint.setStyle(Paint.Style.STROKE);
            baseBorderPaint.setStrokeCap(Paint.Cap.ROUND);
            highlightPaint.setStrokeCap(Paint.Cap.ROUND);
            baseBorderPaint.setStrokeJoin(Paint.Join.ROUND);
            highlightPaint.setStrokeJoin(Paint.Join.ROUND);
            for (int stopCount = 2; stopCount < rangeColorsByCount.length; stopCount++) {
                rangeColorsByCount[stopCount] = new int[stopCount];
                rangeStopsByCount[stopCount] = new float[stopCount];
            }
        }

        private void updateConfig(View target, Config config) {
            density = target.getResources().getDisplayMetrics().density;
            baseColor = config.baseColor;
            color = config.color;
            baseAlpha = config.baseAlpha;
            glowAlpha = config.glowAlpha;
            highlightAlpha = config.highlightAlpha;
            cornerRadiusPx = target instanceof FocusTrailShapeProvider
                    ? Math.max(0f, ((FocusTrailShapeProvider) target).getFocusTrailCornerRadiusPx())
                    : config.cornerRadiusDp * density;
            borderWidthPx = Math.max(1f, config.borderWidthDp * density);
            staticBorderWidthPx = Math.max(1f, config.staticBorderWidthDp * density);
            highlightWidthPx = borderWidthPx;
            glowWidthPx = Math.max(borderWidthPx, config.glowWidthDp * density);
            outerGapPx = config.outerGapDp * density;
            highlightLengthFraction = config.highlightLengthFraction;
            minHighlightLengthPx = config.minHighlightLengthDp * density;
            trailPaddingPx = Math.max((int) Math.ceil(config.trailPaddingDp * density),
                    (int) Math.ceil(glowWidthPx));
            drawInnerTrail = config.drawInnerTrail;
            drawOppositeTrail = config.drawOppositeTrail;
            shapeMode = config.shapeMode;
            segmentSlices = shapeMode == Config.ShapeMode.PILL ? 28 : 24;
            baseBorderPaint.setStrokeWidth(staticBorderWidthPx);
            highlightPaint.setStrokeWidth(highlightWidthPx);
            rebuildGeometry(getBounds());
            invalidateSelf();
        }

        private int getTrailPaddingPx() {
            return trailPaddingPx;
        }

        private void setProgress(float progress) {
            float clamped = Math.max(0f, Math.min(progress, 1f));
            if (Math.abs(this.progress - clamped) < 0.0001f) {
                return;
            }
            this.progress = clamped;
            invalidateSelf();
        }

        private void setBaseProgress(float progress) {
            float clamped = Math.max(0f, Math.min(progress, 1f));
            if (Math.abs(baseProgress - clamped) < 0.0001f) {
                return;
            }
            baseProgress = clamped;
            invalidateSelf();
        }

        private void setTrailVisible(boolean visible) {
            if (trailVisible == visible) {
                return;
            }
            trailVisible = visible;
            invalidateSelf();
        }

        private void setTrailFadeProgress(float progress) {
            float clamped = Math.max(0f, Math.min(progress, 1f));
            if (Math.abs(trailFadeProgress - clamped) < 0.0001f) {
                return;
            }
            trailFadeProgress = clamped;
            invalidateSelf();
        }

        private void reset() {
            progress = 0f;
            baseProgress = 0f;
            trailFadeProgress = 0f;
            trailVisible = false;
            invalidateSelf();
        }

        @Override
        protected void onBoundsChange(Rect bounds) {
            super.onBoundsChange(bounds);
            rebuildGeometry(bounds);
        }

        private void rebuildGeometry(Rect bounds) {
            rectF.set(bounds.left + trailPaddingPx + borderWidthPx / 2f,
                    bounds.top + trailPaddingPx + borderWidthPx / 2f,
                    bounds.right - trailPaddingPx - borderWidthPx / 2f,
                    bounds.bottom - trailPaddingPx - borderWidthPx / 2f);
            drawRadiusPx = shapeMode == Config.ShapeMode.PILL
                    ? Math.min(rectF.width(), rectF.height()) / 2f
                    : cornerRadiusPx;
            float outerOffset = Math.max(borderWidthPx, staticBorderWidthPx) + outerGapPx;
            outerRectF.set(rectF.left - outerOffset,
                    rectF.top - outerOffset,
                    rectF.right + outerOffset,
                    rectF.bottom + outerOffset);
            outerRadiusPx = shapeMode == Config.ShapeMode.PILL
                    ? Math.min(outerRectF.width(), outerRectF.height()) / 2f
                    : cornerRadiusPx + outerOffset;
            borderPath.reset();
            outerTrailPath.reset();
            targetClipPath.reset();
            if (rectF.width() <= 0 || rectF.height() <= 0) {
                totalLength = 0f;
                outerTotalLength = 0f;
                highlightLengthPx = 0f;
                outerHighlightLengthPx = 0f;
                return;
            }
            addStableRoundRect(borderPath, rectF, drawRadiusPx);
            addStableRoundRect(outerTrailPath, outerRectF, outerRadiusPx);
            targetClipPath.addRoundRect(rectF, drawRadiusPx, drawRadiusPx, Path.Direction.CW);
            pathMeasure.setPath(borderPath, true);
            outerPathMeasure.setPath(outerTrailPath, true);
            totalLength = pathMeasure.getLength();
            outerTotalLength = outerPathMeasure.getLength();
            highlightLengthPx = Math.max(totalLength * highlightLengthFraction, minHighlightLengthPx);
            highlightLengthPx = Math.min(highlightLengthPx, totalLength * 0.34f);
            outerHighlightLengthPx = Math.max(outerTotalLength * highlightLengthFraction, minHighlightLengthPx);
            outerHighlightLengthPx = Math.min(outerHighlightLengthPx, outerTotalLength * 0.34f);
        }

        @Override
        public void draw(Canvas canvas) {
            if (rectF.width() <= 0 || rectF.height() <= 0 || totalLength <= 0f) {
                return;
            }
            drawOuterTrail(canvas);
            drawBaseBorder(canvas);
            drawBorderHighlight(canvas);
        }

        private void drawOuterTrail(Canvas canvas) {
            if (!trailVisible || trailFadeProgress <= 0f || outerHighlightLengthPx <= 0f || outerTotalLength <= 0f) {
                return;
            }
            int saveCount = canvas.save();
            canvas.clipPath(drawInnerTrail ? targetClipPath : outerTrailPath, Region.Op.DIFFERENCE);
            drawMovingTrail(canvas,
                    outerPathMeasure,
                    outerTotalLength,
                    outerHighlightLengthPx,
                    glowWidthPx,
                    Math.round(glowAlpha * trailFadeProgress));
            canvas.restoreToCount(saveCount);
        }

        private void drawBaseBorder(Canvas canvas) {
            if (baseProgress <= 0f) {
                return;
            }
            baseBorderPaint.setStrokeWidth(staticBorderWidthPx);
            baseBorderPaint.setColor(withAlpha(baseColor, Math.round(baseAlpha * baseProgress)));
            if (drawInnerTrail) {
                canvas.drawRoundRect(rectF, drawRadiusPx, drawRadiusPx, baseBorderPaint);
            } else {
                canvas.drawRoundRect(outerRectF, outerRadiusPx, outerRadiusPx, baseBorderPaint);
            }
        }

        private void drawBorderHighlight(Canvas canvas) {
            if (!drawInnerTrail || !trailVisible || trailFadeProgress <= 0f || highlightLengthPx <= 0f) {
                return;
            }
            drawMovingTrail(canvas,
                    pathMeasure,
                    totalLength,
                    highlightLengthPx,
                    highlightWidthPx,
                    Math.round(highlightAlpha * trailFadeProgress));
        }

        private void drawMovingTrail(Canvas canvas,
                                     PathMeasure measure,
                                     float pathLength,
                                     float segmentLength,
                                     float strokeWidth,
                                     int alpha) {
            float center = progress * pathLength;
            drawTrailSegment(canvas, measure, pathLength, center, segmentLength, strokeWidth, alpha);
            if (drawOppositeTrail) {
                drawTrailSegment(canvas,
                        measure,
                        pathLength,
                        normalizeDistance(center + pathLength / 2f, pathLength),
                        segmentLength,
                        strokeWidth,
                        alpha);
            }
        }

        private void addStableRoundRect(Path path, RectF rect, float radius) {
            float clampedRadius = Math.max(0f,
                    Math.min(radius, Math.min(rect.width(), rect.height()) / 2f));
            if (clampedRadius <= 0f) {
                path.addRect(rect, Path.Direction.CW);
                return;
            }

            path.moveTo(rect.left + clampedRadius, rect.top);
            path.lineTo(rect.right - clampedRadius, rect.top);
            cornerArcRect.set(rect.right - clampedRadius * 2f,
                    rect.top,
                    rect.right,
                    rect.top + clampedRadius * 2f);
            path.arcTo(cornerArcRect, -90f, 90f);

            path.lineTo(rect.right, rect.bottom - clampedRadius);
            cornerArcRect.set(rect.right - clampedRadius * 2f,
                    rect.bottom - clampedRadius * 2f,
                    rect.right,
                    rect.bottom);
            path.arcTo(cornerArcRect, 0f, 90f);

            path.lineTo(rect.left + clampedRadius, rect.bottom);
            cornerArcRect.set(rect.left,
                    rect.bottom - clampedRadius * 2f,
                    rect.left + clampedRadius * 2f,
                    rect.bottom);
            path.arcTo(cornerArcRect, 90f, 90f);

            path.lineTo(rect.left, rect.top + clampedRadius);
            cornerArcRect.set(rect.left,
                    rect.top,
                    rect.left + clampedRadius * 2f,
                    rect.top + clampedRadius * 2f);
            path.arcTo(cornerArcRect, 180f, 90f);
            path.close();
        }

        private void drawTrailSegment(Canvas canvas,
                                      PathMeasure measure,
                                      float pathLength,
                                      float center,
                                      float segmentLength,
                                      float strokeWidth,
                                      int alpha) {
            float halfLength = Math.min(segmentLength, pathLength - 1f) / 2f;
            float rawStart = center - halfLength;
            float rawEnd = center + halfLength;
            float segmentPathLength = halfLength * 2f;

            highlightPaint.setStyle(Paint.Style.STROKE);
            // The segment can wrap across the PathMeasure origin; round caps there stack into a bright dot.
            highlightPaint.setStrokeCap(Paint.Cap.BUTT);
            highlightPaint.setStrokeJoin(Paint.Join.ROUND);
            highlightPaint.setStrokeWidth(strokeWidth);

            if (rawStart < 0f) {
                float splitFraction = clampFractionValue(-rawStart / segmentPathLength);
                drawTrailRange(canvas,
                        measure,
                        pathLength,
                        pathLength + rawStart,
                        pathLength,
                        0f,
                        splitFraction,
                        alpha);
                drawTrailRange(canvas,
                        measure,
                        pathLength,
                        0f,
                        rawEnd,
                        splitFraction,
                        1f,
                        alpha);
            } else if (rawEnd > pathLength) {
                float splitFraction = clampFractionValue((pathLength - rawStart) / segmentPathLength);
                drawTrailRange(canvas,
                        measure,
                        pathLength,
                        rawStart,
                        pathLength,
                        0f,
                        splitFraction,
                        alpha);
                drawTrailRange(canvas,
                        measure,
                        pathLength,
                        0f,
                        rawEnd - pathLength,
                        splitFraction,
                        1f,
                        alpha);
            } else {
                drawTrailRange(canvas,
                        measure,
                        pathLength,
                        rawStart,
                        rawEnd,
                        0f,
                        1f,
                        alpha);
            }

            highlightPaint.setShader(null);
        }

        private void drawTrailRange(Canvas canvas,
                                    PathMeasure measure,
                                    float pathLength,
                                    float start,
                                    float end,
                                    float startFraction,
                                    float endFraction,
                                    int alpha) {
            if (end - start <= 0.5f) {
                return;
            }

            float distance = end - start;
            int slices = Math.max(1,
                    Math.min(segmentSlices,
                            (int) Math.ceil(distance / Math.max(1f, highlightPaint.getStrokeWidth() * 1.5f))));
            for (int i = 0; i < slices; i++) {
                float from = i / (float) slices;
                float to = (i + 1) / (float) slices;
                drawTrailSlice(canvas,
                        measure,
                        pathLength,
                        start + distance * from,
                        start + distance * to,
                        lerp(startFraction, endFraction, from),
                        lerp(startFraction, endFraction, to),
                        alpha);
            }
        }

        private void drawTrailSlice(Canvas canvas,
                                    PathMeasure measure,
                                    float pathLength,
                                    float start,
                                    float end,
                                    float startFraction,
                                    float endFraction,
                                    int alpha) {
            if (end - start <= 0.5f) {
                return;
            }

            segmentPath.reset();
            measure.getSegment(start, end, segmentPath, true);
            if (segmentPath.isEmpty()) {
                return;
            }

            measure.getPosTan(clampDistance(start, pathLength), segmentStart, null);
            measure.getPosTan(clampDistance(end, pathLength), segmentEnd, null);
            int stopCount = fillRangeGradient(startFraction, endFraction, alpha);
            highlightPaint.setShader(new LinearGradient(
                    segmentStart[0],
                    segmentStart[1],
                    segmentEnd[0],
                    segmentEnd[1],
                    rangeColorsByCount[stopCount],
                    rangeStopsByCount[stopCount],
                    Shader.TileMode.CLAMP));
            canvas.drawPath(segmentPath, highlightPaint);
        }

        private int fillRangeGradient(float startFraction, float endFraction, int alpha) {
            float start = clampFractionValue(startFraction);
            float end = clampFractionValue(endFraction);
            int stopCount = getRangeStopCount(start, end);
            int[] colors = rangeColorsByCount[stopCount];
            float[] stops = rangeStopsByCount[stopCount];
            float span = Math.max(0.001f, end - start);
            int index = 0;
            colors[index] = colorAtHighlightFraction(start, alpha);
            stops[index] = 0f;
            index++;
            for (float stop : HIGHLIGHT_STOPS) {
                if (stop > start && stop < end) {
                    colors[index] = colorAtHighlightFraction(stop, alpha);
                    stops[index] = (stop - start) / span;
                    index++;
                }
            }
            colors[index] = colorAtHighlightFraction(end, alpha);
            stops[index] = 1f;
            return stopCount;
        }

        private int getRangeStopCount(float start, float end) {
            int stopCount = 2;
            for (float stop : HIGHLIGHT_STOPS) {
                if (stop > start && stop < end) {
                    stopCount++;
                }
            }
            return stopCount;
        }

        private int colorAtHighlightFraction(float fraction, int alpha) {
            float clampedFraction = clampFractionValue(fraction);
            float factor = HIGHLIGHT_ALPHA_FACTORS[HIGHLIGHT_ALPHA_FACTORS.length - 1];
            for (int i = 1; i < HIGHLIGHT_STOPS.length; i++) {
                float previousStop = HIGHLIGHT_STOPS[i - 1];
                float nextStop = HIGHLIGHT_STOPS[i];
                if (clampedFraction <= nextStop) {
                    float localFraction = nextStop == previousStop
                            ? 0f
                            : (clampedFraction - previousStop) / (nextStop - previousStop);
                    factor = lerp(HIGHLIGHT_ALPHA_FACTORS[i - 1],
                            HIGHLIGHT_ALPHA_FACTORS[i],
                            localFraction);
                    break;
                }
            }
            return withAlpha(color, Math.round(alpha * factor));
        }

        private float clampFractionValue(float value) {
            return Math.max(0f, Math.min(value, 1f));
        }

        private float clampDistance(float distance, float pathLength) {
            return Math.max(0f, Math.min(distance, Math.max(0f, pathLength - 0.5f)));
        }

        private void appendSegment(Path outPath,
                                   PathMeasure measure,
                                   float pathLength,
                                   float start,
                                   float end) {
            if (pathLength <= 0f) {
                return;
            }
            float normalizedStart = normalizeDistance(start, pathLength);
            float normalizedEnd = end - (float) Math.floor(end / pathLength) * pathLength;
            if (normalizedEnd < 0f) {
                normalizedEnd += pathLength;
            }
            if (start >= 0f && end <= pathLength) {
                measure.getSegment(normalizedStart, end, outPath, true);
                return;
            }
            if (normalizedStart < normalizedEnd) {
                measure.getSegment(normalizedStart, normalizedEnd, outPath, true);
                return;
            }
            measure.getSegment(normalizedStart, pathLength, outPath, true);
            tempPath.reset();
            measure.getSegment(0f, normalizedEnd, tempPath, true);
            outPath.addPath(tempPath);
        }

        private float normalizeDistance(float distance, float pathLength) {
            float normalized = distance % pathLength;
            if (normalized < 0f) {
                normalized += pathLength;
            }
            return normalized;
        }

        @Override
        public void setAlpha(int alpha) {
            baseAlpha = clampAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            baseBorderPaint.setColorFilter(colorFilter);
            highlightPaint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (clampAlpha(alpha) << 24);
    }

    private static int clampAlpha(int alpha) {
        return Math.max(0, Math.min(alpha, 255));
    }

    private static float clampFraction(float value) {
        return Math.max(0.02f, Math.min(value, 0.95f));
    }

    private static float lerp(float start, float end, float fraction) {
        return start + (end - start) * fraction;
    }
}
