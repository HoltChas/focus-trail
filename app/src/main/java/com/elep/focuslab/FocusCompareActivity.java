package com.elep.focuslab;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;

import java.util.Locale;

/**
 * A small Android TV immersive-list playground.
 *
 * The screen is intentionally implemented as one custom View so the focus trail, card scale,
 * background preview, and content block are easy to read and copy into another project.
 */
public class FocusCompareActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(new ImmersiveListView(this));
    }

    private static final class ImmersiveListView extends View {
        private static final int WHITE = Color.WHITE;
        private static final int BACKDROP_SCRIM = 0xB0000000;
        private static final int PANEL_SCRIM = 0x58000000;
        private static final int CARD_SCRIM = 0x33000000;
        private static final float CARD_FOCUSED_SCALE = 1.10f;
        private static final long TRAIL_DURATION_MS = 10000L;
        private static final long PREVIEW_FADE_MS = 360L;

        private final DemoItem[] items = new DemoItem[]{
                new DemoItem(
                        "The Northern Signal",
                        "Drama series",
                        "A quiet radio engineer follows a strange signal across frozen towns.",
                        "97% match  |  New episode",
                        0xFF122C44,
                        0xFF57C7FF,
                        0xFF1C7EA8),
                new DemoItem(
                        "Glass Garden",
                        "Nature documentary",
                        "A cinematic look at hidden ecosystems inside futuristic greenhouses.",
                        "4K HDR  |  Editor's pick",
                        0xFF123A2C,
                        0xFF74F0B2,
                        0xFF1E9B70),
                new DemoItem(
                        "Orbit Kitchen",
                        "Family adventure",
                        "A young chef opens the first noodle shop on a space station.",
                        "Trending  |  Family",
                        0xFF3D214E,
                        0xFFFFC069,
                        0xFF9B5CFF),
                new DemoItem(
                        "City After Rain",
                        "Slow cinema",
                        "Neon streets, jazz clubs, and one taxi ride that changes everything.",
                        "Award winner  |  2h 08m",
                        0xFF2F3146,
                        0xFFFF8E83,
                        0xFF5B8CFF),
                new DemoItem(
                        "Blue Hour Arcade",
                        "Retro sci-fi",
                        "Friends discover an arcade machine that stores forgotten memories.",
                        "Top 10  |  Sci-fi",
                        0xFF12344A,
                        0xFF7CF7FF,
                        0xFFFF72D2)
        };

        private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint trailPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF heroRect = new RectF();
        private final RectF contentRect = new RectF();
        private final RectF rowRect = new RectF();
        private final RectF cardRect = new RectF();
        private final RectF scaledCardRect = new RectF();
        private final RectF posterRect = new RectF();
        private final Path cardPath = new Path();
        private final Path segmentPath = new Path();
        private final PathMeasure pathMeasure = new PathMeasure();
        private final float[] segmentStart = new float[2];
        private final float[] segmentEnd = new float[2];
        private final int[] gradientColors = new int[6];
        private final float[] gradientStops = new float[]{0f, 0.22f, 0.42f, 0.58f, 0.78f, 1f};

        private ValueAnimator trailAnimator;
        private ValueAnimator previewAnimator;
        private int selectedIndex;
        private int previousIndex;
        private float trailProgress;
        private float previewProgress = 1f;

        ImmersiveListView(Context context) {
            super(context);
            density = getResources().getDisplayMetrics().density;
            setFocusable(true);
            setFocusableInTouchMode(true);
            setBackgroundColor(Color.BLACK);

            textPaint.setColor(WHITE);
            textPaint.setSubpixelText(true);
            textPaint.setLinearText(true);

            trailPaint.setStyle(Paint.Style.STROKE);
            trailPaint.setStrokeCap(Paint.Cap.BUTT);
            trailPaint.setStrokeJoin(Paint.Join.ROUND);

            gradientColors[0] = withAlpha(WHITE, 0);
            gradientColors[1] = withAlpha(WHITE, 72);
            gradientColors[2] = withAlpha(WHITE, 255);
            gradientColors[3] = withAlpha(WHITE, 255);
            gradientColors[4] = withAlpha(WHITE, 72);
            gradientColors[5] = withAlpha(WHITE, 0);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            startTrail();
            requestFocus();
        }

        @Override
        protected void onDetachedFromWindow() {
            stopTrail();
            if (previewAnimator != null) {
                previewAnimator.cancel();
                previewAnimator = null;
            }
            super.onDetachedFromWindow();
        }

        @Override
        public boolean onKeyDown(int keyCode, KeyEvent event) {
            if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
                moveSelection(1);
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                moveSelection(-1);
                return true;
            }
            return super.onKeyDown(keyCode, event);
        }

        private void moveSelection(int delta) {
            int next = Math.max(0, Math.min(items.length - 1, selectedIndex + delta));
            if (next == selectedIndex) {
                return;
            }
            previousIndex = selectedIndex;
            selectedIndex = next;
            previewProgress = 0f;
            if (previewAnimator != null) {
                previewAnimator.cancel();
            }
            previewAnimator = ValueAnimator.ofFloat(0f, 1f);
            previewAnimator.setDuration(PREVIEW_FADE_MS);
            previewAnimator.setInterpolator(new DecelerateInterpolator());
            previewAnimator.addUpdateListener(animation -> {
                previewProgress = (float) animation.getAnimatedValue();
                invalidate();
            });
            previewAnimator.start();
            invalidate();
        }

        private void startTrail() {
            stopTrail();
            trailAnimator = ValueAnimator.ofFloat(0f, 1f);
            trailAnimator.setDuration(TRAIL_DURATION_MS);
            trailAnimator.setRepeatCount(ValueAnimator.INFINITE);
            trailAnimator.setInterpolator(new LinearInterpolator());
            trailAnimator.addUpdateListener(animation -> {
                trailProgress = (float) animation.getAnimatedValue();
                invalidate();
            });
            trailAnimator.start();
        }

        private void stopTrail() {
            if (trailAnimator != null) {
                trailAnimator.cancel();
                trailAnimator = null;
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int width = getWidth();
            int height = getHeight();
            if (width <= 0 || height <= 0) {
                return;
            }

            layout(width, height);
            drawBackdrop(canvas, width, height);
            drawContentBlock(canvas);
            drawCardRow(canvas);
            drawFooterHint(canvas, width, height);
        }

        private void layout(int width, int height) {
            float safeX = dp(72);
            float safeTop = dp(48);
            float safeBottom = dp(44);
            float rowHeight = Math.min(dp(218), height * 0.31f);
            rowRect.set(safeX, height - safeBottom - rowHeight, width - safeX, height - safeBottom);
            contentRect.set(safeX, safeTop + dp(34), width * 0.50f, rowRect.top - dp(28));
            heroRect.set(0f, 0f, width, rowRect.top + dp(80));
        }

        private void drawBackdrop(Canvas canvas, int width, int height) {
            DemoItem previous = items[previousIndex];
            DemoItem current = items[selectedIndex];
            drawOneBackdrop(canvas, previous, 1f);
            if (previewProgress < 1f) {
                drawOneBackdrop(canvas, current, previewProgress);
            } else {
                drawOneBackdrop(canvas, current, 1f);
            }

            paint.setShader(new LinearGradient(
                    0f,
                    0f,
                    width,
                    height,
                    new int[]{0xD9000000, 0x55000000, 0xEE000000},
                    new float[]{0f, 0.48f, 1f},
                    Shader.TileMode.CLAMP));
            canvas.drawRect(0f, 0f, width, height, paint);
            paint.setShader(null);

            paint.setColor(BACKDROP_SCRIM);
            canvas.drawRect(0f, rowRect.top - dp(48), width, height, paint);
        }

        private void drawOneBackdrop(Canvas canvas, DemoItem item, float alphaFraction) {
            int alpha = Math.round(255f * Math.max(0f, Math.min(1f, alphaFraction)));
            paint.setAlpha(alpha);
            paint.setShader(new LinearGradient(
                    heroRect.left,
                    heroRect.top,
                    heroRect.right,
                    heroRect.bottom,
                    new int[]{item.deepColor, item.accentColor, item.surfaceColor},
                    new float[]{0f, 0.56f, 1f},
                    Shader.TileMode.CLAMP));
            canvas.drawRect(heroRect, paint);
            paint.setShader(null);

            paint.setColor(withAlpha(WHITE, Math.round(18 * alphaFraction)));
            float cx = heroRect.right - dp(260);
            float cy = heroRect.top + dp(145);
            canvas.drawCircle(cx, cy, dp(186), paint);
            paint.setColor(withAlpha(item.accentColor, Math.round(80 * alphaFraction)));
            canvas.drawCircle(cx + dp(110), cy + dp(74), dp(138), paint);
            paint.setAlpha(255);
        }

        private void drawContentBlock(Canvas canvas) {
            DemoItem item = items[selectedIndex];
            paint.setColor(PANEL_SCRIM);
            canvas.drawRoundRect(contentRect, dp(24), dp(24), paint);

            float x = contentRect.left + dp(32);
            float y = contentRect.top + dp(42);
            drawText(canvas, "IMMERSIVE LIST SAMPLE", x, y, dp(13), withAlpha(WHITE, 150), true);
            y += dp(58);
            drawText(canvas, item.title, x, y, dp(42), WHITE, true);
            y += dp(42);
            drawText(canvas, item.category, x, y, dp(18), withAlpha(WHITE, 188), false);
            y += dp(48);
            drawMultiline(canvas, item.description, x, y, contentRect.width() - dp(64), dp(21), withAlpha(WHITE, 218));

            float chipTop = contentRect.bottom - dp(70);
            paint.setColor(withAlpha(item.accentColor, 80));
            RectF chip = new RectF(x, chipTop, x + dp(246), chipTop + dp(42));
            canvas.drawRoundRect(chip, dp(21), dp(21), paint);
            drawText(canvas, item.meta, chip.left + dp(18), chip.top + dp(28), dp(15), WHITE, true);
        }

        private void drawCardRow(Canvas canvas) {
            float gap = dp(22);
            float cardWidth = (rowRect.width() - gap * (items.length - 1)) / items.length;
            for (int i = 0; i < items.length; i++) {
                float left = rowRect.left + i * (cardWidth + gap);
                cardRect.set(left, rowRect.top, left + cardWidth, rowRect.bottom);
                boolean focused = i == selectedIndex;
                if (focused) {
                    float dx = cardRect.width() * (CARD_FOCUSED_SCALE - 1f) / 2f;
                    float dy = cardRect.height() * (CARD_FOCUSED_SCALE - 1f) / 2f;
                    scaledCardRect.set(cardRect.left - dx, cardRect.top - dy, cardRect.right + dx, cardRect.bottom + dy);
                    drawCard(canvas, items[i], scaledCardRect, true, i);
                    drawFocusTrail(canvas, scaledCardRect);
                } else {
                    drawCard(canvas, items[i], cardRect, false, i);
                }
            }
        }

        private void drawCard(Canvas canvas, DemoItem item, RectF rect, boolean focused, int index) {
            float radius = dp(20);
            paint.setShader(new LinearGradient(
                    rect.left,
                    rect.top,
                    rect.right,
                    rect.bottom,
                    item.accentColor,
                    item.deepColor,
                    Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, radius, radius, paint);
            paint.setShader(null);

            paint.setColor(focused ? withAlpha(WHITE, 28) : CARD_SCRIM);
            canvas.drawRoundRect(rect, radius, radius, paint);

            posterRect.set(rect.left + dp(16), rect.top + dp(16), rect.right - dp(16), rect.bottom - dp(58));
            drawPosterShapes(canvas, item, posterRect, index);

            drawText(canvas, item.title, rect.left + dp(18), rect.bottom - dp(28), dp(focused ? 15 : 14), WHITE, true);
        }

        private void drawPosterShapes(Canvas canvas, DemoItem item, RectF rect, int index) {
            float radius = dp(16);
            paint.setColor(withAlpha(Color.BLACK, 50));
            canvas.drawRoundRect(rect, radius, radius, paint);
            paint.setShader(new LinearGradient(
                    rect.left,
                    rect.top,
                    rect.right,
                    rect.bottom,
                    withAlpha(item.surfaceColor, 235),
                    withAlpha(item.accentColor, 235),
                    Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, radius, radius, paint);
            paint.setShader(null);

            paint.setColor(withAlpha(WHITE, 66));
            canvas.drawCircle(rect.centerX() + dp((index % 2 == 0) ? 24 : -22), rect.centerY() - dp(18), dp(38), paint);
            paint.setColor(withAlpha(item.deepColor, 160));
            canvas.drawRoundRect(rect.left + dp(26), rect.bottom - dp(54), rect.right - dp(26), rect.bottom - dp(28), dp(13), dp(13), paint);
        }

        private void drawFocusTrail(Canvas canvas, RectF rect) {
            float radius = dp(22);
            float padding = dp(8);
            RectF trailRect = new RectF(rect.left - padding, rect.top - padding, rect.right + padding, rect.bottom + padding);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2.2f));
            paint.setColor(withAlpha(WHITE, 132));
            canvas.drawRoundRect(trailRect, radius, radius, paint);
            paint.setStyle(Paint.Style.FILL);

            cardPath.reset();
            cardPath.addRoundRect(trailRect, radius, radius, Path.Direction.CW);
            pathMeasure.setPath(cardPath, true);
            float length = pathMeasure.getLength();
            if (length <= 0f) {
                return;
            }
            float segmentLength = Math.max(length * 0.18f, dp(72));
            drawTrailSegment(canvas, length, trailProgress * length, segmentLength, dp(3f), 255);
            drawTrailSegment(canvas, length, normalize(trailProgress * length + length / 2f, length), segmentLength, dp(3f), 255);
        }

        private void drawTrailSegment(Canvas canvas, float pathLength, float center, float segmentLength, float strokeWidth, int alpha) {
            float half = Math.min(segmentLength, pathLength - 1f) / 2f;
            float start = center - half;
            float end = center + half;
            if (start < 0f) {
                drawTrailRange(canvas, pathLength + start, pathLength, 0f, -start / (half * 2f), strokeWidth, alpha);
                drawTrailRange(canvas, 0f, end, -start / (half * 2f), 1f, strokeWidth, alpha);
            } else if (end > pathLength) {
                float split = (pathLength - start) / (half * 2f);
                drawTrailRange(canvas, start, pathLength, 0f, split, strokeWidth, alpha);
                drawTrailRange(canvas, 0f, end - pathLength, split, 1f, strokeWidth, alpha);
            } else {
                drawTrailRange(canvas, start, end, 0f, 1f, strokeWidth, alpha);
            }
        }

        private void drawTrailRange(Canvas canvas, float start, float end, float startFraction, float endFraction, float strokeWidth, int alpha) {
            if (end - start <= 0.5f) {
                return;
            }
            segmentPath.reset();
            pathMeasure.getSegment(start, end, segmentPath, true);
            if (segmentPath.isEmpty()) {
                return;
            }
            pathMeasure.getPosTan(clamp(start, 0f, pathMeasure.getLength() - 0.5f), segmentStart, null);
            pathMeasure.getPosTan(clamp(end, 0f, pathMeasure.getLength() - 0.5f), segmentEnd, null);
            trailPaint.setStrokeWidth(strokeWidth);
            trailPaint.setShader(new LinearGradient(
                    segmentStart[0],
                    segmentStart[1],
                    segmentEnd[0],
                    segmentEnd[1],
                    buildSegmentColors(alpha, startFraction, endFraction),
                    gradientStops,
                    Shader.TileMode.CLAMP));
            canvas.drawPath(segmentPath, trailPaint);
            trailPaint.setShader(null);
        }

        private int[] buildSegmentColors(int alpha, float startFraction, float endFraction) {
            float span = Math.max(0.001f, endFraction - startFraction);
            for (int i = 0; i < gradientStops.length; i++) {
                float local = startFraction + gradientStops[i] * span;
                float factor = local < 0.5f ? local / 0.5f : (1f - local) / 0.5f;
                int colorAlpha = Math.round(alpha * clamp(factor, 0f, 1f));
                gradientColors[i] = withAlpha(WHITE, colorAlpha);
            }
            return gradientColors;
        }

        private void drawFooterHint(Canvas canvas, int width, int height) {
            String text = "Use DPAD Left / Right to update the preview";
            textPaint.setTextSize(dp(14));
            textPaint.setFakeBoldText(false);
            textPaint.setColor(withAlpha(WHITE, 130));
            textPaint.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText(text, width - dp(72), height - dp(18), textPaint);
            textPaint.setTextAlign(Paint.Align.LEFT);
        }

        private void drawMultiline(Canvas canvas, String text, float x, float y, float maxWidth, float textSize, int color) {
            textPaint.setTextSize(textSize);
            textPaint.setColor(color);
            textPaint.setFakeBoldText(false);
            int start = 0;
            float lineY = y;
            while (start < text.length()) {
                int count = textPaint.breakText(text, start, text.length(), true, maxWidth, null);
                if (count <= 0) {
                    break;
                }
                int end = Math.min(text.length(), start + count);
                canvas.drawText(text, start, end, x, lineY, textPaint);
                start = end;
                lineY += textSize * 1.35f;
            }
        }

        private void drawText(Canvas canvas, String text, float x, float baseline, float textSize, int color, boolean bold) {
            textPaint.setTextSize(textSize);
            textPaint.setColor(color);
            textPaint.setFakeBoldText(bold);
            textPaint.setTextAlign(Paint.Align.LEFT);
            canvas.drawText(text, x, baseline, textPaint);
        }

        private float normalize(float value, float max) {
            float result = value % max;
            return result < 0f ? result + max : result;
        }

        private float dp(float value) {
            return value * density;
        }

        private int withAlpha(int color, int alpha) {
            return (color & 0x00FFFFFF) | (Math.max(0, Math.min(alpha, 255)) << 24);
        }

        private float clamp(float value, float min, float max) {
            return Math.max(min, Math.min(max, value));
        }
    }

    private static final class DemoItem {
        final String title;
        final String category;
        final String description;
        final String meta;
        final int deepColor;
        final int accentColor;
        final int surfaceColor;

        DemoItem(String title,
                 String category,
                 String description,
                 String meta,
                 int deepColor,
                 int accentColor,
                 int surfaceColor) {
            this.title = title;
            this.category = category;
            this.description = description;
            this.meta = meta;
            this.deepColor = deepColor;
            this.accentColor = accentColor;
            this.surfaceColor = surfaceColor;
        }

        @Override
        public String toString() {
            return String.format(Locale.US, "%s (%s)", title, category);
        }
    }
}
