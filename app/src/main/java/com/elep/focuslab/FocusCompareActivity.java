package com.elep.focuslab;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;
import android.graphics.Region;
import android.graphics.Shader;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

public class FocusCompareActivity extends Activity {
    private static final int PROJECT_FOCUS_LIGHT = 0xFFFFFFFF;
    private static final int XIAOXIANG_NEW_HOME_BACKGROUND = 0xFF24272C;

    private enum EffectMode {
        CURRENT_TRAIL,
        GLM_PULSE,
        KIMI_BREATH,
        GLM_SONAR
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(createContentView());
    }

    private View createContentView() {
        boolean isLandscape = getResources().getDisplayMetrics().widthPixels
                > getResources().getDisplayMetrics().heightPixels;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(XIAOXIANG_NEW_HOME_BACKGROUND);
        root.setClipChildren(false);
        root.setClipToPadding(false);
        root.setPadding(
                dp(isLandscape ? 18 : 24),
                dp(isLandscape ? 12 : 20),
                dp(isLandscape ? 18 : 24),
                dp(isLandscape ? 16 : 24));

        TextView title = new TextView(this);
        title.setText("Focus Compare Lab");
        title.setTextColor(Color.WHITE);
        title.setTextSize(isLandscape ? 18 : 22);
        title.setGravity(Gravity.CENTER);
        title.setIncludeFontPadding(false);
        root.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView hint = new TextView(this);
        hint.setText("Standalone app: Current only / XiaoXiang white sweep");
        hint.setTextColor(Color.argb(150, 255, 255, 255));
        hint.setTextSize(isLandscape ? 10 : 12);
        hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        hintParams.topMargin = dp(isLandscape ? 4 : 8);
        root.addView(hint, hintParams);

        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        grid.setClipChildren(false);
        grid.setClipToPadding(false);

        LinearLayout firstRow = createRow();

        addCard(firstRow, new LabCardView(this, "Current", "moving trail",
                XIAOXIANG_NEW_HOME_BACKGROUND, XIAOXIANG_NEW_HOME_BACKGROUND, EffectMode.CURRENT_TRAIL));

        LinearLayout.LayoutParams firstRowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f);
        firstRowParams.topMargin = dp(isLandscape ? 12 : 22);
        grid.addView(firstRow, firstRowParams);

        LinearLayout.LayoutParams gridParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f);
        root.addView(grid, gridParams);

        return root;
    }

    private LinearLayout createRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        row.setClipChildren(false);
        row.setClipToPadding(false);
        return row;
    }

    private void addCard(LinearLayout row, LabCardView card) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.MATCH_PARENT,
                1f);
        params.leftMargin = dp(10);
        params.rightMargin = dp(10);
        row.addView(card, params);
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static class LabCardView extends View {
        private static final float TWO_PI = (float) (Math.PI * 2d);
        private static final long TRAIL_DURATION_MS = 10000L;
        private static final long GLM_PULSE_DURATION_MS = 2500L;
        private static final long KIMI_BREATH_DURATION_MS = 2200L;
        private static final long GLM_SONAR_DURATION_MS = 2000L;
        private static final float TRAIL_LENGTH_RATIO = 0.28f;
        private static final int LIGHT_RED = 0xB8;
        private static final int LIGHT_GREEN = 0xE8;
        private static final int LIGHT_BLUE = 0xFF;
        private static final int RIPPLE_COUNT = 3;

        private final String title;
        private final String subtitle;
        private final int startColor;
        private final int endColor;
        private final EffectMode effectMode;
        private final float density;
        private final RectF cardRect = new RectF();
        private final RectF glowRect = new RectF();
        private final RectF innerTrailCutRect = new RectF();
        private final RectF trailRect = new RectF();
        private final Path borderPath = new Path();
        private final Path innerTrailCutPath = new Path();
        private final Path outerTrailPath = new Path();
        private final Path segmentPath = new Path();
        private final Path trailPath = new Path();
        private final PathMeasure borderPathMeasure = new PathMeasure();
        private final PathMeasure pathMeasure = new PathMeasure();
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float[] segmentEnd = new float[2];
        private final float[] segmentStart = new float[2];
        private final float[] trailPosition = new float[2];
        private final float[] trailTangent = new float[2];

        private ValueAnimator effectAnimator;
        private float effectProgress;
        private int lastWidth;
        private int lastHeight;
        private Shader fillShader;

        LabCardView(Context context,
                    String title,
                    String subtitle,
                    int startColor,
                    int endColor,
                    EffectMode effectMode) {
            super(context);
            this.title = title;
            this.subtitle = subtitle;
            this.startColor = startColor;
            this.endColor = endColor;
            this.effectMode = effectMode;
            density = getResources().getDisplayMetrics().density;

            setLayerType(View.LAYER_TYPE_SOFTWARE, null);

            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeCap(Paint.Cap.ROUND);
            borderPaint.setStrokeJoin(Paint.Join.ROUND);
            borderPaint.setDither(true);

            glowPaint.setStyle(Paint.Style.STROKE);
            glowPaint.setStrokeCap(Paint.Cap.ROUND);
            glowPaint.setStrokeJoin(Paint.Join.ROUND);
            glowPaint.setDither(true);

            fillPaint.setDither(true);

            textPaint.setTextAlign(Paint.Align.CENTER);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            startEffect();
        }

        @Override
        protected void onDetachedFromWindow() {
            stopEffect();
            super.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            ensureGeometry();

            fillPaint.setShader(fillShader);
            fillPaint.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(cardRect, dp(18), dp(18), fillPaint);

            if (effectMode == EffectMode.CURRENT_TRAIL) {
                drawCurrentPathShadow(canvas);
            }

            drawFocusedHalo(canvas);
            drawBaseBorder(canvas);
            drawFocusedBorder(canvas);
            drawTexts(canvas);
        }

        private void startEffect() {
            stopEffect();
            effectAnimator = ValueAnimator.ofFloat(0f, 1f);
            effectAnimator.setDuration(effectDuration());
            effectAnimator.setRepeatCount(ValueAnimator.INFINITE);
            effectAnimator.setInterpolator(new LinearInterpolator());
            effectAnimator.addUpdateListener(animation -> {
                effectProgress = (float) animation.getAnimatedValue();
                postInvalidateOnAnimation();
            });
            effectAnimator.start();
        }

        private void stopEffect() {
            if (effectAnimator != null) {
                effectAnimator.cancel();
                effectAnimator = null;
            }
            effectProgress = 0f;
            invalidate();
        }

        private long effectDuration() {
            if (effectMode == EffectMode.GLM_PULSE) {
                return GLM_PULSE_DURATION_MS;
            }
            if (effectMode == EffectMode.KIMI_BREATH) {
                return KIMI_BREATH_DURATION_MS;
            }
            if (effectMode == EffectMode.GLM_SONAR) {
                return GLM_SONAR_DURATION_MS;
            }
            return TRAIL_DURATION_MS;
        }

        private void ensureGeometry() {
            int width = getWidth();
            int height = getHeight();
            if (width == lastWidth && height == lastHeight && fillShader != null) {
                return;
            }

            lastWidth = width;
            lastHeight = height;

            float inset = contentInset();
            cardRect.set(inset, inset, width - inset, height - inset);

            borderPath.reset();
            borderPath.addRoundRect(cardRect, dp(18), dp(18), Path.Direction.CW);
            borderPathMeasure.setPath(borderPath, true);

            if (effectMode == EffectMode.CURRENT_TRAIL) {
                float trailOffset = currentTrailOffset();
                float trailRadius = dp(18) + trailOffset;
                trailRect.set(
                        cardRect.left - trailOffset,
                        cardRect.top - trailOffset,
                        cardRect.right + trailOffset,
                        cardRect.bottom + trailOffset);
                trailPath.reset();
                trailPath.addRoundRect(trailRect, trailRadius, trailRadius, Path.Direction.CW);
                outerTrailPath.reset();
                outerTrailPath.addRoundRect(trailRect, trailRadius, trailRadius, Path.Direction.CW);
                float cutInset = Math.max(px(3.5f), borderWidth() * 1.45f);
                float innerRadius = Math.max(0f, dp(18) - cutInset);
                innerTrailCutRect.set(
                        cardRect.left + cutInset,
                        cardRect.top + cutInset,
                        cardRect.right - cutInset,
                        cardRect.bottom - cutInset);
                innerTrailCutPath.reset();
                innerTrailCutPath.addRoundRect(
                        innerTrailCutRect,
                        innerRadius,
                        innerRadius,
                        Path.Direction.CW);
                pathMeasure.setPath(trailPath, true);
            } else {
                pathMeasure.setPath(borderPath, true);
            }

            fillShader = new LinearGradient(
                    cardRect.left,
                    cardRect.top,
                    cardRect.right,
                    cardRect.bottom,
                    startColor,
                    endColor,
                    Shader.TileMode.CLAMP);
        }

        private float contentInset() {
            float borderWidth = borderWidth();
            if (effectMode == EffectMode.GLM_PULSE) {
                return borderWidth * 3.5f + px(23f);
            }
            if (effectMode == EffectMode.KIMI_BREATH) {
                return borderWidth * 3.6f + px(17f);
            }
            if (effectMode == EffectMode.GLM_SONAR) {
                return borderWidth * 3.8f + px(30f);
            }
            if (effectMode == EffectMode.CURRENT_TRAIL) {
                return borderWidth * 4.6f + px(38f);
            }
            return borderWidth * 3.8f + px(12f);
        }

        private void drawBaseBorder(Canvas canvas) {
            borderPaint.setMaskFilter(null);
            if (effectMode == EffectMode.CURRENT_TRAIL) {
                borderPaint.setColor(Color.argb(72, 255, 255, 255));
                borderPaint.setStrokeWidth(currentFocusBorderWidth());
            } else {
                borderPaint.setColor(Color.argb(142, 205, 238, 255));
                borderPaint.setStrokeWidth(borderWidth());
            }
            canvas.drawRoundRect(cardRect, dp(18), dp(18), borderPaint);
        }

        private void drawFocusedHalo(Canvas canvas) {
            if (effectMode == EffectMode.GLM_PULSE) {
                drawGlmPulseHalo(canvas);
                return;
            }
            if (effectMode == EffectMode.KIMI_BREATH) {
                drawKimiBreathingHalo(canvas);
                return;
            }
            if (effectMode == EffectMode.GLM_SONAR) {
                drawGlmSonarHalo(canvas);
                return;
            }
        }

        private void drawFocusedBorder(Canvas canvas) {
            if (effectMode == EffectMode.GLM_PULSE) {
                drawGlmPulseBorder(canvas);
                return;
            }
            if (effectMode == EffectMode.KIMI_BREATH) {
                drawKimiBreathingBorder(canvas);
                return;
            }
            if (effectMode == EffectMode.GLM_SONAR) {
                drawGlmSonarBorder(canvas);
                return;
            }
            drawCurrentPathHighlight(canvas);
        }

        private void drawTrailHalo(Canvas canvas) {
            float breath = 0.90f + 0.10f * pulseWave(effectProgress);
            drawCssStyleRotatingBorderLight(canvas, breath);
        }

        private void drawCurrentPathShadow(Canvas canvas) {
            float totalLength = borderPathMeasure.getLength();
            if (totalLength <= 0f) {
                return;
            }

            float center = effectProgress * totalLength;
            float length = currentMovingLightLength(totalLength);

            int saveCount = canvas.save();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                canvas.clipOutPath(borderPath);
            } else {
                canvas.clipPath(borderPath, Region.Op.DIFFERENCE);
            }
            drawSymmetricOuterTrailSegments(
                    canvas,
                    center,
                    length * 1.12f,
                    currentFocusBorderWidth() * 5.2f,
                    Color.argb(20, 255, 255, 255),
                    0f);
            canvas.restoreToCount(saveCount);
        }

        private void drawCurrentPathHighlight(Canvas canvas) {
            float totalLength = borderPathMeasure.getLength();
            if (totalLength <= 0f) {
                return;
            }

            float center = effectProgress * totalLength;
            float length = currentMovingLightLength(totalLength);
            drawSymmetricBorderSegments(
                    canvas,
                    center,
                    length,
                    currentFocusBorderWidth(),
                    Color.argb(238, 255, 255, 255),
                    0f);
        }

        private void drawSymmetricBorderSegments(
                Canvas canvas,
                float center,
                float length,
                float strokeWidth,
                int centerColor,
                float blurRadius) {
            float totalLength = borderPathMeasure.getLength();
            drawMovingBorderWhiteLine(canvas, center, length, strokeWidth, centerColor, blurRadius);
            drawMovingBorderWhiteLine(
                    canvas,
                    wrapDistance(center + totalLength / 2f, totalLength),
                    length,
                    strokeWidth,
                    centerColor,
                    blurRadius);
        }

        private void drawSymmetricOuterTrailSegments(
                Canvas canvas,
                float center,
                float length,
                float strokeWidth,
                int centerColor,
                float blurRadius) {
            float totalLength = pathMeasure.getLength();
            drawOuterPathBrush(canvas, center, length, strokeWidth, centerColor, blurRadius);
            drawOuterPathBrush(
                    canvas,
                    wrapDistance(center + totalLength / 2f, totalLength),
                    length,
                    strokeWidth,
                    centerColor,
                    blurRadius);
        }

        private void drawCurrentBorderColor(Canvas canvas) {
            float breath = 0.92f + 0.08f * pulseWave(effectProgress);
            float centerX = cardRect.centerX();
            float centerY = cardRect.centerY();
            float halfSize = Math.max(cardRect.width(), cardRect.height()) * 1.35f;
            float angle = effectProgress * TWO_PI;
            float dx = (float) Math.cos(angle) * halfSize;
            float dy = (float) Math.sin(angle) * halfSize;
            int alpha = Math.round(255 * breath);

            glowPaint.setStyle(Paint.Style.STROKE);
            glowPaint.setStrokeCap(Paint.Cap.ROUND);
            glowPaint.setStrokeJoin(Paint.Join.ROUND);
            glowPaint.setStrokeWidth(borderWidth() * 1.85f);
            glowPaint.setMaskFilter(null);
            glowPaint.setShader(new LinearGradient(
                    centerX - dx,
                    centerY - dy,
                    centerX + dx,
                    centerY + dy,
                    new int[]{
                            withAlpha(PROJECT_FOCUS_LIGHT, alpha),
                            withAlpha(PROJECT_FOCUS_LIGHT, Math.round(alpha * 0.84f)),
                            Color.TRANSPARENT,
                            Color.TRANSPARENT,
                            Color.TRANSPARENT,
                            withAlpha(PROJECT_FOCUS_LIGHT, Math.round(alpha * 0.84f)),
                            withAlpha(PROJECT_FOCUS_LIGHT, alpha)
                    },
                    new float[]{0f, 0.20f, 0.36f, 0.50f, 0.64f, 0.80f, 1f},
                    Shader.TileMode.CLAMP));
            canvas.drawRoundRect(cardRect, dp(18), dp(18), glowPaint);
            glowPaint.setShader(null);
        }

        private void drawGlmPulseHalo(Canvas canvas) {
            float borderWidth = borderWidth();
            float baseWave = 0.72f + 0.28f * pulseWave(effectProgress);

            for (int i = 0; i < 3; i++) {
                float local = wrap(effectProgress + i / 3f);
                float spread = px(4f) + px(22f) * local;
                float alpha = 1f - local;
                if (alpha <= 0.02f) {
                    continue;
                }

                glowRect.set(
                        cardRect.left - spread,
                        cardRect.top - spread,
                        cardRect.right + spread,
                        cardRect.bottom + spread);
                glowPaint.setMaskFilter(new BlurMaskFilter(dp(9), BlurMaskFilter.Blur.NORMAL));
                glowPaint.setColor(Color.argb(
                        Math.round(44f * alpha * baseWave),
                        LIGHT_RED,
                        LIGHT_GREEN,
                        LIGHT_BLUE));
                glowPaint.setStrokeWidth(borderWidth * (5.1f - 1.7f * local));
                canvas.drawRoundRect(glowRect, dp(18) + spread * 0.30f, dp(18) + spread * 0.30f, glowPaint);
            }

            glowPaint.setMaskFilter(new BlurMaskFilter(dp(6), BlurMaskFilter.Blur.NORMAL));
            glowPaint.setColor(Color.argb(24, LIGHT_RED, LIGHT_GREEN, LIGHT_BLUE));
            glowPaint.setStrokeWidth(borderWidth * 4.6f);
            canvas.drawRoundRect(cardRect, dp(18), dp(18), glowPaint);
        }

        private void drawGlmPulseBorder(Canvas canvas) {
            float borderWidth = borderWidth();
            float breath = 0.78f + 0.22f * pulseWave(effectProgress);

            glowPaint.setMaskFilter(null);
            glowPaint.setColor(Color.argb(Math.round(160 * breath), LIGHT_RED, LIGHT_GREEN, LIGHT_BLUE));
            glowPaint.setStrokeWidth(borderWidth * 1.18f);
            canvas.drawRoundRect(cardRect, dp(18), dp(18), glowPaint);

            glowPaint.setColor(Color.argb(Math.round(192 * breath), 255, 255, 255));
            glowPaint.setStrokeWidth(Math.max(1f, borderWidth * 0.58f));
            canvas.drawRoundRect(cardRect, dp(18), dp(18), glowPaint);
        }

        private void drawKimiBreathingHalo(Canvas canvas) {
            float borderWidth = borderWidth();
            float breath = pulseWave(effectProgress);

            glowPaint.setMaskFilter(new BlurMaskFilter(dp(12), BlurMaskFilter.Blur.NORMAL));
            glowPaint.setColor(Color.argb(
                    Math.round(24 + 30 * breath),
                    LIGHT_RED,
                    LIGHT_GREEN,
                    LIGHT_BLUE));
            glowPaint.setStrokeWidth(borderWidth * (6.1f + 1.4f * breath));
            canvas.drawRoundRect(cardRect, dp(18), dp(18), glowPaint);

            glowPaint.setMaskFilter(new BlurMaskFilter(dp(7), BlurMaskFilter.Blur.NORMAL));
            glowPaint.setColor(Color.argb(
                    Math.round(44 + 40 * breath),
                    LIGHT_RED,
                    LIGHT_GREEN,
                    LIGHT_BLUE));
            glowPaint.setStrokeWidth(borderWidth * (3.8f + 0.9f * breath));
            canvas.drawRoundRect(cardRect, dp(18), dp(18), glowPaint);
        }

        private void drawKimiBreathingBorder(Canvas canvas) {
            float borderWidth = borderWidth();
            float breath = pulseWave(effectProgress);

            glowPaint.setMaskFilter(null);
            glowPaint.setColor(Color.argb(
                    Math.round(174 + 32 * breath),
                    LIGHT_RED,
                    LIGHT_GREEN,
                    LIGHT_BLUE));
            glowPaint.setStrokeWidth(borderWidth * (1.04f + 0.18f * breath));
            canvas.drawRoundRect(cardRect, dp(18), dp(18), glowPaint);

            glowPaint.setColor(Color.argb(Math.round(200 + 40 * breath), 255, 255, 255));
            glowPaint.setStrokeWidth(Math.max(1f, borderWidth * (0.44f + 0.08f * breath)));
            canvas.drawRoundRect(cardRect, dp(18), dp(18), glowPaint);
        }

        private void drawGlmSonarHalo(Canvas canvas) {
            float centerX = cardRect.centerX();
            float centerY = cardRect.centerY();
            float halfWidth = cardRect.width() / 2f;
            float halfHeight = cardRect.height() / 2f;
            float baseRadius = dp(18);
            float borderWidth = borderWidth();

            for (int i = 0; i < RIPPLE_COUNT; i++) {
                float phase = wrap(effectProgress + i / (float) RIPPLE_COUNT);
                float eased = 1f - (1f - phase) * (1f - phase);
                float scale = 1f + 0.52f * phase;
                float alpha = 1f - eased;
                if (alpha <= 0.015f) {
                    continue;
                }

                glowRect.set(
                        centerX - halfWidth * scale,
                        centerY - halfHeight * scale,
                        centerX + halfWidth * scale,
                        centerY + halfHeight * scale);

                float radius = baseRadius * scale;

                glowPaint.setMaskFilter(new BlurMaskFilter(dp(6), BlurMaskFilter.Blur.NORMAL));
                glowPaint.setColor(Color.argb(
                        Math.round(46f * alpha),
                        LIGHT_RED,
                        LIGHT_GREEN,
                        LIGHT_BLUE));
                glowPaint.setStrokeWidth(borderWidth * 1.5f);
                canvas.drawRoundRect(glowRect, radius, radius, glowPaint);

                glowPaint.setMaskFilter(null);
                glowPaint.setColor(Color.argb(
                        Math.round(150f * alpha),
                        228,
                        241,
                        255));
                glowPaint.setStrokeWidth(Math.max(1f, borderWidth * 0.78f));
                canvas.drawRoundRect(glowRect, radius, radius, glowPaint);
            }
        }

        private void drawGlmSonarBorder(Canvas canvas) {
            float borderWidth = borderWidth();

            glowPaint.setMaskFilter(new BlurMaskFilter(dp(3), BlurMaskFilter.Blur.NORMAL));
            glowPaint.setColor(Color.argb(72, LIGHT_RED, LIGHT_GREEN, LIGHT_BLUE));
            glowPaint.setStrokeWidth(borderWidth * 2.1f);
            canvas.drawRoundRect(cardRect, dp(18), dp(18), glowPaint);

            glowPaint.setMaskFilter(null);
            glowPaint.setColor(Color.argb(206, 247, 251, 255));
            glowPaint.setStrokeWidth(Math.max(1f, borderWidth * 0.60f));
            canvas.drawRoundRect(cardRect, dp(18), dp(18), glowPaint);
        }

        private void drawTrailSpotSeries(
                Canvas canvas,
                float center,
                float trailLength,
                float radius,
                int color,
                float blurRadius,
                float radiusScale) {
            drawTrailSpotSeries(
                    canvas,
                    center,
                    trailLength,
                    radius,
                    color,
                    blurRadius,
                    radiusScale,
                    0f);
        }

        private void drawTrailSpotSeries(
                Canvas canvas,
                float center,
                float trailLength,
                float radius,
                int color,
                float blurRadius,
                float radiusScale,
                float inwardOffset) {
            float totalLength = pathMeasure.getLength();
            if (totalLength <= 0f) {
                return;
            }

            float safeTrailLength = Math.max(px(6f), trailLength);
            float clampedRadius = Math.max(px(1.2f), radius);
            float sampleSpacing = Math.max(
                    px(1.6f),
                    Math.min(px(3.0f), clampedRadius * 0.18f));
            int samples = Math.max(41, Math.round(safeTrailLength / sampleSpacing));
            if ((samples & 1) == 0) {
                samples += 1;
            }

            glowPaint.setStyle(Paint.Style.FILL);
            glowPaint.setShader(null);
            if (blurRadius > 0f) {
                glowPaint.setMaskFilter(new BlurMaskFilter(blurRadius, BlurMaskFilter.Blur.NORMAL));
            } else {
                glowPaint.setMaskFilter(null);
            }

            int baseAlpha = Color.alpha(color);
            int red = Color.red(color);
            int green = Color.green(color);
            int blue = Color.blue(color);

            for (int i = 0; i < samples; i++) {
                float t = samples == 1 ? 0.5f : i / (float) (samples - 1);
                float local = (t - 0.5f) * safeTrailLength;
                float edge = Math.abs(t - 0.5f) * 2f;
                float envelope = 1f - smoothStep(edge);
                float sampleDistance = wrapDistance(center + local, totalLength);
                pathMeasure.getPosTan(sampleDistance, trailPosition, trailTangent);
                float inwardNormalX = -trailTangent[1];
                float inwardNormalY = trailTangent[0];
                float drawX = trailPosition[0] + inwardNormalX * inwardOffset;
                float drawY = trailPosition[1] + inwardNormalY * inwardOffset;

                glowPaint.setColor(Color.argb(
                        Math.max(0, Math.min(255, Math.round(baseAlpha * envelope))),
                        red,
                        green,
                        blue));
                canvas.drawCircle(
                        drawX,
                        drawY,
                        clampedRadius * (radiusScale * (0.80f + 0.20f * envelope)),
                        glowPaint);
            }

            glowPaint.setMaskFilter(null);
            glowPaint.setStyle(Paint.Style.STROKE);
        }

        private float smoothStep(float value) {
            float clamped = Math.max(0f, Math.min(1f, value));
            return clamped * clamped * (3f - 2f * clamped);
        }

        private void drawCssStyleRotatingBorderLight(Canvas canvas, float breath) {
            float centerX = trailRect.centerX();
            float centerY = trailRect.centerY();
            float halfSize = (float) Math.hypot(trailRect.width(), trailRect.height()) * 0.5f;
            float angle = effectProgress * TWO_PI;
            float dx = (float) Math.cos(angle) * halfSize;
            float dy = (float) Math.sin(angle) * halfSize;
            Shader shadowShader = new LinearGradient(
                    centerX - dx,
                    centerY - dy,
                    centerX + dx,
                    centerY + dy,
                    new int[]{
                            withAlpha(PROJECT_FOCUS_LIGHT, Math.round(86 * breath)),
                            withAlpha(PROJECT_FOCUS_LIGHT, Math.round(62 * breath)),
                            Color.TRANSPARENT,
                            Color.TRANSPARENT,
                            Color.TRANSPARENT,
                            withAlpha(PROJECT_FOCUS_LIGHT, Math.round(62 * breath)),
                            withAlpha(PROJECT_FOCUS_LIGHT, Math.round(86 * breath))
                    },
                    new float[]{0f, 0.04f, 0.10f, 0.50f, 0.90f, 0.96f, 1f},
                    Shader.TileMode.CLAMP);
            glowPaint.setStyle(Paint.Style.FILL);
            glowPaint.setShader(shadowShader);
            glowPaint.setMaskFilter(new BlurMaskFilter(dp(8), BlurMaskFilter.Blur.NORMAL));
            float shadowSpread = px(5f);
            glowRect.set(trailRect);
            glowRect.inset(-shadowSpread, -shadowSpread);
            float shadowRadius = dp(18) + currentTrailOffset() + shadowSpread;
            canvas.drawRoundRect(glowRect, shadowRadius, shadowRadius, glowPaint);

            int alpha = Math.round(235 * breath);
            Shader sharpShader = new LinearGradient(
                    centerX - dx,
                    centerY - dy,
                    centerX + dx,
                    centerY + dy,
                    new int[]{
                            withAlpha(PROJECT_FOCUS_LIGHT, alpha),
                            withAlpha(PROJECT_FOCUS_LIGHT, Math.round(alpha * 0.82f)),
                            Color.TRANSPARENT,
                            Color.TRANSPARENT,
                            Color.TRANSPARENT,
                            withAlpha(PROJECT_FOCUS_LIGHT, Math.round(alpha * 0.82f)),
                            withAlpha(PROJECT_FOCUS_LIGHT, alpha)
                    },
                    new float[]{0f, 0.04f, 0.10f, 0.50f, 0.90f, 0.96f, 1f},
                    Shader.TileMode.CLAMP);

            glowPaint.setShader(sharpShader);
            glowPaint.setMaskFilter(null);
            float radius = dp(18) + currentTrailOffset();
            canvas.drawRoundRect(trailRect, radius, radius, glowPaint);
            glowPaint.setShader(null);
            glowPaint.setStyle(Paint.Style.STROKE);
        }

        private void drawMovingBorderWhiteLine(
                Canvas canvas,
                float center,
                float lineLength,
                float strokeWidth,
                int centerColor,
                float blurRadius) {
            float totalLength = borderPathMeasure.getLength();
            if (totalLength <= 0f) {
                return;
            }

            float halfLength = Math.min(lineLength, totalLength - px(2f)) / 2f;
            float start = wrapDistance(center - halfLength, totalLength);
            float end = wrapDistance(center + halfLength, totalLength);

            glowPaint.setStyle(Paint.Style.STROKE);
            glowPaint.setStrokeCap(Paint.Cap.ROUND);
            glowPaint.setStrokeJoin(Paint.Join.ROUND);
            glowPaint.setStrokeWidth(strokeWidth);
            glowPaint.setMaskFilter(blurRadius > 0f
                    ? new BlurMaskFilter(blurRadius, BlurMaskFilter.Blur.OUTER)
                    : null);

            if (start <= end) {
                drawMovingBorderWhiteLineRange(canvas, start, end, centerColor);
            } else {
                drawMovingBorderWhiteLineRange(canvas, start, totalLength, centerColor);
                drawMovingBorderWhiteLineRange(canvas, 0f, end, centerColor);
            }

            glowPaint.setShader(null);
            glowPaint.setMaskFilter(null);
            glowPaint.setStrokeCap(Paint.Cap.ROUND);
        }

        private void drawMovingBorderWhiteLineRange(Canvas canvas, float start, float end, int centerColor) {
            if (end - start <= px(0.5f)) {
                return;
            }

            segmentPath.reset();
            borderPathMeasure.getSegment(start, end, segmentPath, true);
            borderPathMeasure.getPosTan(start, segmentStart, null);
            borderPathMeasure.getPosTan(end, segmentEnd, null);

            int alpha = Color.alpha(centerColor);
            glowPaint.setShader(new LinearGradient(
                    segmentStart[0],
                    segmentStart[1],
                    segmentEnd[0],
                    segmentEnd[1],
                    new int[]{
                            Color.TRANSPARENT,
                            Color.argb(Math.round(alpha * 0.42f), 255, 255, 255),
                            centerColor,
                            centerColor,
                            Color.argb(Math.round(alpha * 0.42f), 255, 255, 255),
                            Color.TRANSPARENT
                    },
                    new float[]{0f, 0.26f, 0.42f, 0.58f, 0.74f, 1f},
                    Shader.TileMode.CLAMP));
            canvas.drawPath(segmentPath, glowPaint);
        }

        private void drawOuterPathBrush(
                Canvas canvas,
                float center,
                float brushLength,
                float strokeWidth,
                int centerColor,
                float blurRadius) {
            float totalLength = pathMeasure.getLength();
            if (totalLength <= 0f) {
                return;
            }

            float halfLength = Math.min(brushLength, totalLength - px(2f)) / 2f;
            float start = wrapDistance(center - halfLength, totalLength);
            float end = wrapDistance(center + halfLength, totalLength);

            glowPaint.setStyle(Paint.Style.STROKE);
            glowPaint.setStrokeCap(Paint.Cap.ROUND);
            glowPaint.setStrokeJoin(Paint.Join.ROUND);
            glowPaint.setStrokeWidth(strokeWidth);
            glowPaint.setMaskFilter(blurRadius > 0f
                    ? new BlurMaskFilter(blurRadius, BlurMaskFilter.Blur.NORMAL)
                    : null);

            if (start <= end) {
                drawOuterPathBrushRange(canvas, start, end, centerColor);
            } else {
                drawOuterPathBrushRange(canvas, start, totalLength, centerColor);
                drawOuterPathBrushRange(canvas, 0f, end, centerColor);
            }

            glowPaint.setShader(null);
            glowPaint.setMaskFilter(null);
            glowPaint.setStrokeCap(Paint.Cap.ROUND);
        }

        private void drawOuterPathBrushRange(Canvas canvas, float start, float end, int centerColor) {
            if (end - start <= px(0.5f)) {
                return;
            }

            segmentPath.reset();
            pathMeasure.getSegment(start, end, segmentPath, true);
            pathMeasure.getPosTan(start, segmentStart, null);
            pathMeasure.getPosTan(end, segmentEnd, null);

            int alpha = Color.alpha(centerColor);
            int red = Color.red(centerColor);
            int green = Color.green(centerColor);
            int blue = Color.blue(centerColor);
            glowPaint.setShader(new LinearGradient(
                    segmentStart[0],
                    segmentStart[1],
                    segmentEnd[0],
                    segmentEnd[1],
                    new int[]{
                            Color.argb(0, red, green, blue),
                            Color.argb(Math.round(alpha * 0.45f), red, green, blue),
                            centerColor,
                            Color.argb(Math.round(alpha * 0.45f), red, green, blue),
                            Color.argb(0, red, green, blue)
                    },
                    new float[]{0f, 0.32f, 0.50f, 0.68f, 1f},
                    Shader.TileMode.CLAMP));
            canvas.drawPath(segmentPath, glowPaint);
        }

        private void drawOuterMovingBrush(
                Canvas canvas,
                float distance,
                float brushWidth,
                float brushHeight,
                int centerColor,
                float blurRadius,
                float outwardOffset) {
            float totalLength = pathMeasure.getLength();
            if (totalLength <= 0f) {
                return;
            }

            pathMeasure.getPosTan(wrapDistance(distance, totalLength), trailPosition, trailTangent);
            float tangentLength = (float) Math.hypot(trailTangent[0], trailTangent[1]);
            if (tangentLength <= 0f) {
                return;
            }

            float tangentX = trailTangent[0] / tangentLength;
            float tangentY = trailTangent[1] / tangentLength;
            float outwardX = tangentY;
            float outwardY = -tangentX;
            float centerX = trailPosition[0] + outwardX * outwardOffset;
            float centerY = trailPosition[1] + outwardY * outwardOffset;
            float angle = (float) Math.toDegrees(Math.atan2(tangentY, tangentX));

            int alpha = Color.alpha(centerColor);
            int red = Color.red(centerColor);
            int green = Color.green(centerColor);
            int blue = Color.blue(centerColor);
            Shader shader = new LinearGradient(
                    -brushWidth / 2f,
                    0f,
                    brushWidth / 2f,
                    0f,
                    new int[]{
                            Color.argb(0, red, green, blue),
                            Color.argb(Math.round(alpha * 0.38f), red, green, blue),
                            centerColor,
                            Color.argb(Math.round(alpha * 0.38f), red, green, blue),
                            Color.argb(0, red, green, blue)
                    },
                    new float[]{0f, 0.34f, 0.50f, 0.66f, 1f},
                    Shader.TileMode.CLAMP);

            int saveCount = canvas.save();
            canvas.translate(centerX, centerY);
            canvas.rotate(angle);
            glowRect.set(-brushWidth / 2f, -brushHeight / 2f, brushWidth / 2f, brushHeight / 2f);
            glowPaint.setStyle(Paint.Style.FILL);
            glowPaint.setShader(shader);
            glowPaint.setMaskFilter(blurRadius > 0f
                    ? new BlurMaskFilter(blurRadius, BlurMaskFilter.Blur.NORMAL)
                    : null);
            canvas.drawRoundRect(glowRect, px(2f), px(2f), glowPaint);
            canvas.restoreToCount(saveCount);

            glowPaint.setShader(null);
            glowPaint.setMaskFilter(null);
            glowPaint.setStyle(Paint.Style.STROKE);
        }

        private int clipCurrentTrailBand(Canvas canvas) {
            int saveCount = canvas.save();
            canvas.clipPath(outerTrailPath);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                canvas.clipOutPath(innerTrailCutPath);
            } else {
                canvas.clipPath(innerTrailCutPath, Region.Op.DIFFERENCE);
            }
            return saveCount;
        }

        private void drawTexts(Canvas canvas) {
            float centerX = cardRect.centerX();
            float centerY = cardRect.centerY();

            textPaint.setShader(null);
            textPaint.setColor(Color.argb(245, 255, 255, 255));
            textPaint.setFakeBoldText(true);
            textPaint.setTextSize(dp(18));
            canvas.drawText(title, centerX, centerY - dp(3), textPaint);

            textPaint.setFakeBoldText(false);
            textPaint.setColor(Color.argb(170, 255, 255, 255));
            textPaint.setTextSize(dp(11));
            canvas.drawText(subtitle, centerX, centerY + dp(20), textPaint);
        }

        private float pulseWave(float progress) {
            return 0.5f - 0.5f * (float) Math.cos(progress * TWO_PI);
        }

        private float wrap(float value) {
            float result = value % 1f;
            if (result < 0f) {
                result += 1f;
            }
            return result;
        }

        private float wrapDistance(float value, float totalLength) {
            float result = value % totalLength;
            if (result < 0f) {
                result += totalLength;
            }
            return result;
        }

        private float borderWidth() {
            if (effectMode == EffectMode.CURRENT_TRAIL) {
                return currentFocusBorderWidth();
            }
            return Math.max(1.5f, px(2f));
        }

        private float currentFocusBorderWidth() {
            return Math.max(1.5f, px(2f));
        }

        private float currentMovingLightLength(float totalLength) {
            return Math.max(px(260f), totalLength * 0.10f);
        }

        private int withAlpha(int color, int alpha) {
            int clampedAlpha = Math.max(0, Math.min(255, alpha));
            return (color & 0x00FFFFFF) | (clampedAlpha << 24);
        }

        private float currentTrailOffset() {
            return currentFocusBorderWidth();
        }

        private float px(float value) {
            return value * density;
        }

        private int dp(float value) {
            return Math.round(value * density);
        }
    }
}
