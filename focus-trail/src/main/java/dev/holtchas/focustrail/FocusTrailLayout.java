package dev.holtchas.focustrail;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;

import java.util.Arrays;

/**
 * Drop-in TV focus container for View-based cards.
 *
 * View 体系的电视焦点容器。把卡片内容包进来后，组件会统一处理焦点、放大、静态边框和流光动画。
 */
public class FocusTrailLayout extends FrameLayout implements FocusTrailShapeProvider {
    /** Rounded-rectangle trail path. 圆角矩形流光路径。 */
    public static final int SHAPE_ROUND_RECT = 0;
    /** Circle trail path. 圆形流光路径。 */
    public static final int SHAPE_CIRCLE = 1;
    /** Built-in moving trail effect type. 内置流光效果类型。 */
    public static final int EFFECT_TRAIL = 0;

    private static final int DEFAULT_STATIC_COLOR = 0x78FFFFFF;
    private static final int DEFAULT_TRAIL_COLOR = Color.WHITE;
    private static final long DEFAULT_DURATION_MS = 10000L;
    private static final long DEFAULT_START_DELAY_MS = 0L;
    private static final float DEFAULT_LENGTH_RATIO = 0.18f;
    private static final float DEFAULT_SCALE = 1.06f;
    private static final int DEFAULT_BASE_ALPHA = 126;
    private static final int DEFAULT_GLOW_ALPHA = 50;
    private static final int DEFAULT_HIGHLIGHT_ALPHA = 255;

    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trailPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF pathRect = new RectF();
    private final Path borderPath = new Path();
    private final Path segmentPath = new Path();
    private final PathMeasure pathMeasure = new PathMeasure();
    private final float[] segmentStart = new float[2];
    private final float[] segmentEnd = new float[2];
    private final RectF cornerArcRect = new RectF();
    private final int[] gradientColors = new int[8];
    private final float[] gradientStops = new float[8];
    private static final float[] HIGHLIGHT_STOPS = new float[]{0f, 0.26f, 0.42f, 0.58f, 0.74f, 1f};
    private static final float[] HIGHLIGHT_ALPHA_FACTORS = new float[]{0f, 0.42f, 1f, 1f, 0.42f, 0f};

    private ValueAnimator animator;
    private int shape = SHAPE_ROUND_RECT;
    private int staticColor = DEFAULT_STATIC_COLOR;
    private int trailColor = DEFAULT_TRAIL_COLOR;
    private int segmentCount = 1;
    private long durationMs = DEFAULT_DURATION_MS;
    private long startDelayMs = DEFAULT_START_DELAY_MS;
    private float cornerRadius;
    private float trailPadding;
    private float borderWidth;
    private float staticBorderWidth;
    private float glowWidth;
    private float minTrailLength;
    private float trailLengthRatio = DEFAULT_LENGTH_RATIO;
    private float focusScale = DEFAULT_SCALE;
    private float progress;
    private int baseAlpha = DEFAULT_BASE_ALPHA;
    private int glowAlpha = DEFAULT_GLOW_ALPHA;
    private int highlightAlpha = DEFAULT_HIGHLIGHT_ALPHA;
    private boolean drawInnerTrail = true;
    private boolean drawOppositeTrail = true;
    private boolean autoStart;
    private boolean useOverlayEffect = true;
    private boolean autoRaiseZ = true;
    private boolean disableAncestorClipping = true;

    public FocusTrailLayout(Context context) {
        this(context, null);
    }

    public FocusTrailLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public FocusTrailLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        float density = getResources().getDisplayMetrics().density;
        cornerRadius = 20f * density;
        borderWidth = 2.2f * density;
        staticBorderWidth = borderWidth;
        trailPadding = 12f * density;
        glowWidth = 12f * density;
        minTrailLength = 42f * density;

        if (attrs != null) {
            TypedArray array = context.obtainStyledAttributes(attrs, R.styleable.FocusTrailLayout);
            boolean hasStaticColor = array.hasValue(R.styleable.FocusTrailLayout_focusTrailStaticColor);
            boolean hasBaseAlpha = array.hasValue(R.styleable.FocusTrailLayout_focusTrailBaseAlpha);
            shape = array.getInt(R.styleable.FocusTrailLayout_focusTrailShape, shape);
            durationMs = array.getInteger(R.styleable.FocusTrailLayout_focusTrailDuration, (int) durationMs);
            startDelayMs = array.getInteger(R.styleable.FocusTrailLayout_focusTrailStartDelay, (int) startDelayMs);
            cornerRadius = array.getDimension(R.styleable.FocusTrailLayout_focusTrailCornerRadius, cornerRadius);
            trailPadding = array.getDimension(R.styleable.FocusTrailLayout_focusTrailPadding, trailPadding);
            borderWidth = array.getDimension(R.styleable.FocusTrailLayout_focusTrailBorderWidth, borderWidth);
            staticBorderWidth = array.getDimension(R.styleable.FocusTrailLayout_focusTrailStaticBorderWidth, borderWidth);
            glowWidth = array.getDimension(R.styleable.FocusTrailLayout_focusTrailGlowWidth, glowWidth);
            staticColor = array.getColor(R.styleable.FocusTrailLayout_focusTrailStaticColor, staticColor);
            trailColor = array.getColor(R.styleable.FocusTrailLayout_focusTrailColor, trailColor);
            baseAlpha = array.getInteger(R.styleable.FocusTrailLayout_focusTrailBaseAlpha, baseAlpha);
            if (hasStaticColor && !hasBaseAlpha) {
                baseAlpha = Color.alpha(staticColor);
            }
            glowAlpha = array.getInteger(R.styleable.FocusTrailLayout_focusTrailGlowAlpha, glowAlpha);
            highlightAlpha = array.getInteger(R.styleable.FocusTrailLayout_focusTrailHighlightAlpha, highlightAlpha);
            trailLengthRatio = array.getFloat(R.styleable.FocusTrailLayout_focusTrailLengthRatio, trailLengthRatio);
            minTrailLength = array.getDimension(R.styleable.FocusTrailLayout_focusTrailMinLength, minTrailLength);
            segmentCount = array.getInteger(R.styleable.FocusTrailLayout_focusTrailSegmentCount, segmentCount);
            focusScale = array.getFloat(R.styleable.FocusTrailLayout_focusTrailScale, focusScale);
            autoStart = array.getBoolean(R.styleable.FocusTrailLayout_focusTrailAutoStart, autoStart);
            useOverlayEffect = array.getBoolean(R.styleable.FocusTrailLayout_focusTrailUseOverlayEffect, useOverlayEffect);
            autoRaiseZ = array.getBoolean(R.styleable.FocusTrailLayout_focusTrailAutoRaiseZ, autoRaiseZ);
            disableAncestorClipping = array.getBoolean(R.styleable.FocusTrailLayout_focusTrailDisableAncestorClipping, disableAncestorClipping);
            drawInnerTrail = array.getBoolean(R.styleable.FocusTrailLayout_focusTrailDrawInnerTrail, drawInnerTrail);
            drawOppositeTrail = array.getBoolean(R.styleable.FocusTrailLayout_focusTrailDrawOppositeTrail, drawOppositeTrail);
            array.recycle();
        }

        setWillNotDraw(false);
        setFocusable(true);
        setFocusableInTouchMode(true);
        setClipChildren(false);
        setClipToPadding(false);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            setDefaultFocusHighlightEnabled(false);
        }

        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeCap(Paint.Cap.ROUND);
        borderPaint.setStrokeJoin(Paint.Join.ROUND);

        trailPaint.setStyle(Paint.Style.STROKE);
        trailPaint.setStrokeCap(Paint.Cap.BUTT);
        trailPaint.setStrokeJoin(Paint.Join.ROUND);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (disableAncestorClipping) {
            disableAncestorClipping();
        }
        if (useOverlayEffect) {
            return;
        }
        if (autoStart || isFocused()) {
            startTrail();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        stopTrail();
        FocusTrailEffect.apply(this, false, null);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onFocusChanged(boolean gainFocus, int direction, android.graphics.Rect previouslyFocusedRect) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect);
        if (useOverlayEffect) {
            animate().scaleX(gainFocus ? focusScale : 1f)
                    .scaleY(gainFocus ? focusScale : 1f)
                    .setDuration(120L)
                    .start();
            if (autoRaiseZ) {
                setZ(gainFocus ? 1f : 0f);
            }
            FocusTrailEffect.apply(this, gainFocus, gainFocus ? buildOverlayConfig() : null);
            return;
        }
        if (autoRaiseZ) {
            setZ(gainFocus ? 1f : 0f);
        }
        animate().scaleX(gainFocus ? focusScale : 1f)
                .scaleY(gainFocus ? focusScale : 1f)
                .setDuration(120L)
                .start();
        if (gainFocus || autoStart) {
            startTrail();
        } else {
            stopTrail();
        }
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (useOverlayEffect) {
            return;
        }
        if (!isFocused() && !autoStart) {
            return;
        }
        drawFocusTrail(canvas);
    }

    /**
     * Starts the inline trail animator when overlay mode is disabled.
     *
     * 在关闭 overlay 模式时启动组件内部绘制的流光动画。
     */
    public void startTrail() {
        if (animator != null) {
            return;
        }
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(Math.max(100L, durationMs));
        animator.setStartDelay(Math.max(0L, startDelayMs));
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(animation -> {
            progress = (float) animation.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    /**
     * Stops the inline trail animator and resets progress.
     *
     * 停止组件内部绘制的流光动画，并重置进度。
     */
    public void stopTrail() {
        if (animator == null) {
            return;
        }
        animator.cancel();
        animator = null;
        progress = 0f;
        invalidate();
    }

    public void setShape(int shape) {
        this.shape = shape;
        updateOverlayIfFocused();
        invalidate();
    }

    public void setDurationMs(long durationMs) {
        this.durationMs = durationMs;
        updateOverlayIfFocused();
        restartIfRunning();
    }

    public void setStartDelayMs(long startDelayMs) {
        this.startDelayMs = startDelayMs;
        updateOverlayIfFocused();
        restartIfRunning();
    }

    public void setCornerRadius(float cornerRadius) {
        this.cornerRadius = cornerRadius;
        updateOverlayIfFocused();
        invalidate();
    }

    public void setTrailPadding(float trailPadding) {
        this.trailPadding = Math.max(0f, trailPadding);
        updateOverlayIfFocused();
        invalidate();
    }

    public void setBorderWidth(float borderWidth) {
        this.borderWidth = borderWidth;
        this.staticBorderWidth = Math.max(1f, borderWidth);
        updateOverlayIfFocused();
        invalidate();
    }

    public void setStaticBorderWidth(float staticBorderWidth) {
        this.staticBorderWidth = Math.max(1f, staticBorderWidth);
        updateOverlayIfFocused();
        invalidate();
    }

    public void setGlowWidth(float glowWidth) {
        this.glowWidth = Math.max(1f, glowWidth);
        updateOverlayIfFocused();
        invalidate();
    }

    public void setStaticColor(int staticColor) {
        this.staticColor = staticColor;
        updateOverlayIfFocused();
        invalidate();
    }

    public void setTrailColor(int trailColor) {
        this.trailColor = trailColor;
        updateOverlayIfFocused();
        invalidate();
    }

    public void setBaseAlpha(int baseAlpha) {
        this.baseAlpha = clampAlpha(baseAlpha);
        updateOverlayIfFocused();
        invalidate();
    }

    public void setGlowAlpha(int glowAlpha) {
        this.glowAlpha = clampAlpha(glowAlpha);
        updateOverlayIfFocused();
        invalidate();
    }

    public void setHighlightAlpha(int highlightAlpha) {
        this.highlightAlpha = clampAlpha(highlightAlpha);
        updateOverlayIfFocused();
        invalidate();
    }

    public void setTrailLengthRatio(float trailLengthRatio) {
        this.trailLengthRatio = trailLengthRatio;
        updateOverlayIfFocused();
        invalidate();
    }

    public void setMinTrailLength(float minTrailLength) {
        this.minTrailLength = Math.max(0f, minTrailLength);
        updateOverlayIfFocused();
        invalidate();
    }

    public void setSegmentCount(int segmentCount) {
        this.segmentCount = Math.max(1, segmentCount);
        invalidate();
    }

    /**
     * Sets the scale used while this layout is focused.
     *
     * 设置获焦时的放大比例。
     */
    public void setFocusScale(float focusScale) {
        this.focusScale = focusScale;
    }

    /**
     * Controls whether the focused card is raised above siblings.
     *
     * 控制获焦卡片是否自动抬高到同级 View 之上。
     */
    public void setAutoRaiseZ(boolean autoRaiseZ) {
        this.autoRaiseZ = autoRaiseZ;
        if (!autoRaiseZ) {
            setZ(0f);
        } else if (isFocused()) {
            setZ(1f);
        }
    }

    /**
     * Disables parent clipping so glow and scale can extend outside the original bounds.
     *
     * 关闭父容器裁剪，让发光和放大效果可以超出原始边界。
     */
    public void setDisableAncestorClipping(boolean disableAncestorClipping) {
        this.disableAncestorClipping = disableAncestorClipping;
        if (disableAncestorClipping && isAttachedToWindow()) {
            disableAncestorClipping();
        }
    }

    public void setDrawInnerTrail(boolean drawInnerTrail) {
        this.drawInnerTrail = drawInnerTrail;
        updateOverlayIfFocused();
        invalidate();
    }

    public void setDrawOppositeTrail(boolean drawOppositeTrail) {
        this.drawOppositeTrail = drawOppositeTrail;
        updateOverlayIfFocused();
        invalidate();
    }

    public void setAutoStart(boolean autoStart) {
        this.autoStart = autoStart;
        if (useOverlayEffect) {
            return;
        }
        if (autoStart) {
            startTrail();
        } else if (!isFocused()) {
            stopTrail();
        }
    }

    /**
     * Applies a reusable focus trail configuration.
     *
     * 应用一套可复用的焦点流光配置。
     */
    public void setConfig(FocusTrailConfig config) {
        if (config == null) {
            return;
        }
        setShape(config.shape);
        setDurationMs(config.durationMs);
        setStartDelayMs(config.startDelayMs);
        setCornerRadius(config.cornerRadiusPx);
        setTrailPadding(config.trailPaddingPx);
        setBorderWidth(config.borderWidthPx);
        setStaticBorderWidth(config.staticBorderWidthPx);
        setGlowWidth(config.glowWidthPx);
        setStaticColor(config.staticColor);
        setTrailColor(config.trailColor);
        setBaseAlpha(config.baseAlpha);
        setGlowAlpha(config.glowAlpha);
        setHighlightAlpha(config.highlightAlpha);
        setTrailLengthRatio(config.trailLengthRatio);
        setMinTrailLength(config.minTrailLengthPx);
        setSegmentCount(config.segmentCount);
        setFocusScale(config.focusScale);
        setAutoRaiseZ(config.autoRaiseZ);
        setDisableAncestorClipping(config.disableAncestorClipping);
        setDrawInnerTrail(config.drawInnerTrail);
        setDrawOppositeTrail(config.drawOppositeTrail);
    }

    /**
     * Switches between overlay drawing and inline drawing.
     *
     * 切换 overlay 绘制和组件内部绘制。默认使用 overlay，方便流光超出卡片边界。
     */
    public void setUseOverlayEffect(boolean useOverlayEffect) {
        if (this.useOverlayEffect == useOverlayEffect) {
            return;
        }
        this.useOverlayEffect = useOverlayEffect;
        stopTrail();
        FocusTrailEffect.apply(this, false, null);
        if (useOverlayEffect) {
            updateOverlayIfFocused();
            return;
        }
        if (autoStart || isFocused()) {
            startTrail();
        }
        invalidate();
    }

    @Override
    public float getFocusTrailCornerRadiusPx() {
        return cornerRadius;
    }

    private void restartIfRunning() {
        if (animator == null) {
            return;
        }
        stopTrail();
        startTrail();
    }

    private void updateOverlayIfFocused() {
        if (useOverlayEffect && isFocused()) {
            if (autoRaiseZ) {
                setZ(1f);
            }
            FocusTrailEffect.apply(this, true, buildOverlayConfig());
        }
    }

    private FocusTrailEffect.Config buildOverlayConfig() {
        float density = getResources().getDisplayMetrics().density;
        float safeDensity = density == 0f ? 1f : density;
        return FocusTrailEffect.Config.builder()
                .cornerRadiusDp(cornerRadius / safeDensity)
                .trailPaddingDp(trailPadding / safeDensity)
                .borderWidthDp(borderWidth / safeDensity)
                .staticBorderWidthDp(staticBorderWidth / safeDensity)
                .glowWidthDp(glowWidth / safeDensity)
                .baseColor(withFullAlpha(staticColor))
                .color(withFullAlpha(trailColor))
                .trailDelayMs(startDelayMs)
                .trailDurationMs(durationMs)
                .baseAlpha(baseAlpha)
                .glowAlpha(glowAlpha)
                .highlightAlpha(highlightAlpha)
                .highlightLengthFraction(trailLengthRatio)
                .minHighlightLengthDp(minTrailLength / safeDensity)
                .headRadiusDp(4.8f)
                .drawInnerTrail(drawInnerTrail)
                .drawOppositeTrail(drawOppositeTrail)
                .shapeMode(shape == SHAPE_CIRCLE
                        ? FocusTrailEffect.Config.ShapeMode.PILL
                        : FocusTrailEffect.Config.ShapeMode.ROUNDED)
                .build();
    }

    private int clampAlpha(int value) {
        return Math.max(0, Math.min(value, 255));
    }

    private int withFullAlpha(int color) {
        return (color & 0x00FFFFFF) | 0xFF000000;
    }

    private void drawFocusTrail(Canvas canvas) {
        float halfStroke = Math.max(borderWidth, staticBorderWidth) / 2f;
        pathRect.set(
                getPaddingLeft() + halfStroke,
                getPaddingTop() + halfStroke,
                getWidth() - getPaddingRight() - halfStroke,
                getHeight() - getPaddingBottom() - halfStroke);
        if (pathRect.width() <= 0f || pathRect.height() <= 0f) {
            return;
        }

        borderPath.reset();
        if (shape == SHAPE_CIRCLE) {
            float size = Math.min(pathRect.width(), pathRect.height());
            float left = pathRect.centerX() - size / 2f;
            float top = pathRect.centerY() - size / 2f;
            pathRect.set(left, top, left + size, top + size);
            borderPath.addOval(pathRect, Path.Direction.CW);
        } else {
            addStableRoundRect(borderPath, pathRect, cornerRadius);
        }

        borderPaint.setStrokeWidth(staticBorderWidth);
        borderPaint.setColor(staticColor);
        canvas.drawPath(borderPath, borderPaint);

        pathMeasure.setPath(borderPath, true);
        float pathLength = pathMeasure.getLength();
        if (pathLength <= 0f) {
            return;
        }

        trailPaint.setStrokeWidth(borderWidth);
        int safeSegmentCount = Math.max(1, segmentCount);
        float segmentLength = Math.max(pathLength * clamp(trailLengthRatio, 0.02f, 0.9f), borderWidth * 12f);
        for (int i = 0; i < safeSegmentCount; i++) {
            float center = normalize(progress * pathLength + pathLength * i / safeSegmentCount, pathLength);
            drawSegment(canvas, pathLength, center, segmentLength);
        }
    }

    private void drawSegment(Canvas canvas, float pathLength, float center, float segmentLength) {
        float half = Math.min(segmentLength, pathLength - 1f) / 2f;
        float start = center - half;
        float end = center + half;
        if (start < 0f) {
            float split = -start / (half * 2f);
            drawRange(canvas, pathLength + start, pathLength, 0f, split);
            drawRange(canvas, 0f, end, split, 1f);
        } else if (end > pathLength) {
            float split = (pathLength - start) / (half * 2f);
            drawRange(canvas, start, pathLength, 0f, split);
            drawRange(canvas, 0f, end - pathLength, split, 1f);
        } else {
            drawRange(canvas, start, end, 0f, 1f);
        }
    }

    private void drawRange(Canvas canvas, float start, float end, float startFraction, float endFraction) {
        if (end - start <= 0.5f) {
            return;
        }
        float distance = end - start;
        int slices = Math.max(1, Math.min(24, (int) Math.ceil(distance / Math.max(1f, borderWidth * 1.5f))));
        for (int i = 0; i < slices; i++) {
            float from = i / (float) slices;
            float to = (i + 1) / (float) slices;
            drawRangeSlice(
                    canvas,
                    start + distance * from,
                    start + distance * to,
                    lerp(startFraction, endFraction, from),
                    lerp(startFraction, endFraction, to));
        }
    }

    private void drawRangeSlice(Canvas canvas, float start, float end, float startFraction, float endFraction) {
        if (end - start <= 0.5f) {
            return;
        }
        segmentPath.reset();
        pathMeasure.getSegment(start, end, segmentPath, true);
        if (segmentPath.isEmpty()) {
            return;
        }
        float safeEnd = Math.min(end, pathMeasure.getLength() - 0.5f);
        pathMeasure.getPosTan(start, segmentStart, null);
        pathMeasure.getPosTan(safeEnd, segmentEnd, null);
        int stopCount = fillRangeGradient(startFraction, endFraction);
        trailPaint.setShader(new LinearGradient(
                segmentStart[0],
                segmentStart[1],
                segmentEnd[0],
                segmentEnd[1],
                Arrays.copyOf(gradientColors, stopCount),
                Arrays.copyOf(gradientStops, stopCount),
                Shader.TileMode.CLAMP));
        canvas.drawPath(segmentPath, trailPaint);
        trailPaint.setShader(null);
    }

    private int fillRangeGradient(float startFraction, float endFraction) {
        float start = clamp(startFraction, 0f, 1f);
        float end = clamp(endFraction, 0f, 1f);
        float span = Math.max(0.001f, end - start);
        int index = 0;
        gradientColors[index] = colorAtHighlightFraction(start);
        gradientStops[index] = 0f;
        index++;
        for (float stop : HIGHLIGHT_STOPS) {
            if (stop > start && stop < end && index < gradientColors.length - 1) {
                gradientColors[index] = colorAtHighlightFraction(stop);
                gradientStops[index] = (stop - start) / span;
                index++;
            }
        }
        gradientColors[index] = colorAtHighlightFraction(end);
        gradientStops[index] = 1f;
        index++;
        for (int i = index; i < gradientColors.length; i++) {
            gradientColors[i] = gradientColors[index - 1];
            gradientStops[i] = 1f;
        }
        return index;
    }

    private int colorAtHighlightFraction(float fraction) {
        float clampedFraction = clamp(fraction, 0f, 1f);
        float factor = HIGHLIGHT_ALPHA_FACTORS[HIGHLIGHT_ALPHA_FACTORS.length - 1];
        for (int i = 1; i < HIGHLIGHT_STOPS.length; i++) {
            float previousStop = HIGHLIGHT_STOPS[i - 1];
            float nextStop = HIGHLIGHT_STOPS[i];
            if (clampedFraction <= nextStop) {
                float localFraction = nextStop == previousStop
                        ? 0f
                        : (clampedFraction - previousStop) / (nextStop - previousStop);
                factor = lerp(HIGHLIGHT_ALPHA_FACTORS[i - 1], HIGHLIGHT_ALPHA_FACTORS[i], localFraction);
                break;
            }
        }
        int alpha = Math.round(Color.alpha(trailColor) * clamp(factor, 0f, 1f));
        return (trailColor & 0x00FFFFFF) | (alpha << 24);
    }

    private void addStableRoundRect(Path path, RectF rect, float radius) {
        float safeRadius = Math.max(0f, Math.min(radius, Math.min(rect.width(), rect.height()) / 2f));
        if (safeRadius <= 0f) {
            path.addRect(rect, Path.Direction.CW);
            return;
        }

        path.moveTo(rect.left + safeRadius, rect.top);
        path.lineTo(rect.right - safeRadius, rect.top);
        cornerArcRect.set(rect.right - safeRadius * 2f, rect.top, rect.right, rect.top + safeRadius * 2f);
        path.arcTo(cornerArcRect, -90f, 90f);
        path.lineTo(rect.right, rect.bottom - safeRadius);
        cornerArcRect.set(rect.right - safeRadius * 2f, rect.bottom - safeRadius * 2f, rect.right, rect.bottom);
        path.arcTo(cornerArcRect, 0f, 90f);
        path.lineTo(rect.left + safeRadius, rect.bottom);
        cornerArcRect.set(rect.left, rect.bottom - safeRadius * 2f, rect.left + safeRadius * 2f, rect.bottom);
        path.arcTo(cornerArcRect, 90f, 90f);
        path.lineTo(rect.left, rect.top + safeRadius);
        cornerArcRect.set(rect.left, rect.top, rect.left + safeRadius * 2f, rect.top + safeRadius * 2f);
        path.arcTo(cornerArcRect, 180f, 90f);
        path.close();
    }

    private void disableAncestorClipping() {
        ViewParent parent = getParent();
        while (parent instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) parent;
            group.setClipChildren(false);
            group.setClipToPadding(false);
            parent = group.getParent();
        }
    }

    private float normalize(float value, float max) {
        float result = value % max;
        return result < 0f ? result + max : result;
    }

    private float lerp(float start, float end, float fraction) {
        return start + (end - start) * fraction;
    }

    private float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
