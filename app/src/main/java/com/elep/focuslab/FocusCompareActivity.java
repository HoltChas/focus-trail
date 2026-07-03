package com.elep.focuslab;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.elep.focuslab.compose.ComposeFocusDemoActivity;

import dev.holtchas.focustrail.FocusTrailHelper;
import dev.holtchas.focustrail.FocusTrailRoundedFrameLayout;

/**
 * Sample app for the reusable FocusTrailLayout.
 *
 * The page borrows the Android TV immersive-list structure:
 * a large preview area, metadata on the left, and a focusable content row.
 */
public class FocusCompareActivity extends Activity {
    private ImmersiveBackdropView backdropView;
    private View composeSwitchView;
    private DemoItem[] items;
    private static final FocusTrailHelper.OnFocusedListener NO_FOCUS_CALLBACK = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        enterImmersiveMode();
        items = createItems();

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        root.setClipChildren(false);
        root.setClipToPadding(false);

        backdropView = new ImmersiveBackdropView(this, items);
        root.addView(backdropView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int screenHeight = getResources().getDisplayMetrics().heightPixels;
        int pagePadding = Math.max(dp(40), Math.min(dp(72), Math.round(screenWidth * 0.055f)));
        int cardGap = Math.max(dp(28), Math.min(dp(40), Math.round(screenWidth * 0.02f)));
        int cardWidth = Math.round((screenWidth - pagePadding * 2f - cardGap * (items.length - 1)) / items.length);
        int cardHeight = Math.round(cardWidth * 0.62f);

        TextView brand = createBrandView();
        FrameLayout.LayoutParams brandParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.LEFT);
        brandParams.leftMargin = pagePadding;
        brandParams.topMargin = Math.max(dp(24), Math.round(screenHeight * 0.032f));
        root.addView(brand, brandParams);

        LinearLayout switchRow = createSwitchRow();
        FrameLayout.LayoutParams switchParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.RIGHT);
        switchParams.leftMargin = pagePadding;
        switchParams.rightMargin = pagePadding;
        switchParams.topMargin = brandParams.topMargin;
        root.addView(switchRow, switchParams);

        TextView rowTitle = createRowTitle();
        FrameLayout.LayoutParams rowTitleParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.LEFT);
        rowTitleParams.leftMargin = pagePadding;
        rowTitleParams.bottomMargin = Math.max(dp(44), Math.round(screenHeight * 0.064f)) + cardHeight + dp(44);
        root.addView(rowTitle, rowTitleParams);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClipChildren(false);
        row.setClipToPadding(false);

        FrameLayout.LayoutParams rowParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                cardHeight + dp(44),
                Gravity.BOTTOM);
        rowParams.leftMargin = pagePadding;
        rowParams.rightMargin = pagePadding;
        rowParams.bottomMargin = Math.max(dp(44), Math.round(screenHeight * 0.064f));
        root.addView(row, rowParams);

        for (int i = 0; i < items.length; i++) {
            View card = createFocusableCard(items[i], i);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(cardWidth, cardHeight);
            params.leftMargin = i == 0 ? 0 : cardGap;
            row.addView(card, params);
        }

        setContentView(root);
        row.getChildAt(0).requestFocus();
        if (getIntent().getBooleanExtra("demoAutoAdvance", false)) {
            scheduleDemoFocusAdvance(row);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            enterImmersiveMode();
        }
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_UP
                && (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_CENTER || event.getKeyCode() == KeyEvent.KEYCODE_ENTER)
                && getCurrentFocus() == composeSwitchView) {
            openComposeDemo();
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    private void enterImmersiveMode() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    private TextView createBrandView() {
        TextView view = new TextView(this);
        view.setText("FOCUS TRAIL");
        view.setTextColor(Color.WHITE);
        view.setTextSize(18);
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setIncludeFontPadding(false);
        view.setLetterSpacing(0.08f);
        view.setPadding(0, dp(4), 0, dp(4));
        return view;
    }

    private TextView createRowTitle() {
        TextView view = new TextView(this);
        view.setText("Featured on TV");
        view.setTextColor(Color.WHITE);
        view.setTextSize(21);
        view.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        view.setIncludeFontPadding(false);
        return view;
    }

    private LinearLayout createSwitchRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClipChildren(false);
        row.setClipToPadding(false);
        row.addView(createSwitchButton("Native View", true, null));
        composeSwitchView = createSwitchButton("Compose", false, v -> openComposeDemo());
        row.addView(composeSwitchView);
        return row;
    }

    private void openComposeDemo() {
        startActivity(new Intent(this, ComposeFocusDemoActivity.class));
    }

    private void scheduleDemoFocusAdvance(LinearLayout row) {
        int[] sequence = new int[]{0, 1, 2, 3, 2, 1, 0};
        for (int i = 0; i < sequence.length; i++) {
            final int index = sequence[i];
            row.postDelayed(() -> {
                if (index < row.getChildCount()) {
                    row.getChildAt(index).requestFocus();
                }
            }, 900L + i * 2200L);
        }
    }

    private TextView createSwitchButton(String label, boolean selected, View.OnClickListener clickListener) {
        TextView view = new TextView(this);
        view.setText(label);
        view.setTextColor(selected ? Color.WHITE : 0xD8FFFFFF);
        view.setTextSize(14);
        view.setGravity(Gravity.CENTER);
        view.setFocusable(true);
        view.setFocusableInTouchMode(true);
        view.setPadding(dp(22), dp(10), dp(22), dp(10));
        view.setBackground(pillBackground(selected ? 0x66FFFFFF : 0x26000000,
                dp(2),
                selected ? 0x22FFFFFF : 0x14FFFFFF,
                dp(10)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.rightMargin = dp(10);
        view.setLayoutParams(params);
        if (clickListener != null) {
            view.setOnClickListener(clickListener);
            view.setOnKeyListener((target, keyCode, event) -> {
                if (event.getAction() == KeyEvent.ACTION_UP
                        && (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER)) {
                    clickListener.onClick(target);
                    return true;
                }
                return false;
            });
        }
        float focusedScale = selected
                ? FocusTrailHelper.WIDE_BUTTON_FOCUSED_SCALE
                : FocusTrailHelper.DEFAULT_FOCUSED_SCALE;
        FocusTrailHelper.bindTrailScaleFocus(NO_FOCUS_CALLBACK, focusedScale, view);
        view.setOnFocusChangeListener((target, hasFocus) -> {
            FocusTrailHelper.applyTrailScale(target, hasFocus, focusedScale);
            if (hasFocus && clickListener != null) {
                clickListener.onClick(target);
            }
        });
        return view;
    }

    private GradientDrawable pillBackground(int fillColor, int strokeWidth, int strokeColor, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(fillColor);
        drawable.setCornerRadius(radius);
        drawable.setStroke(strokeWidth, strokeColor);
        return drawable;
    }

    private View createFocusableCard(DemoItem item, int index) {
        FocusTrailRoundedFrameLayout layout = new FocusTrailRoundedFrameLayout(this);
        layout.setClipRadius(dp(20));
        layout.setFocusable(true);
        layout.setFocusableInTouchMode(true);
        layout.setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus) {
                backdropView.select(index);
            }
            FocusTrailHelper.applyTrailScale(view, hasFocus, FocusTrailHelper.DEFAULT_FOCUSED_SCALE);
        });
        layout.setOnClickListener(view -> view.requestFocus());
        layout.addView(new PosterCardView(this, item), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        return layout;
    }

    private DemoItem[] createItems() {
        return new DemoItem[]{
                new DemoItem("Northern Signal", "Drama series", "A quiet radio engineer follows a strange signal across frozen towns.", "97% match  |  New episode", "S1:E06", R.drawable.hero_northern_signal, R.drawable.poster_northern_signal),
                new DemoItem("Glass Garden", "Nature documentary", "A cinematic look at hidden ecosystems inside futuristic greenhouses.", "4K HDR  |  Editor's pick", "4K", R.drawable.hero_glass_garden, R.drawable.poster_glass_garden),
                new DemoItem("Orbit Kitchen", "Family adventure", "A young chef opens the first noodle shop on a space station.", "Trending  |  Family", "NEW", R.drawable.hero_orbit_kitchen, R.drawable.poster_orbit_kitchen),
                new DemoItem("City After Rain", "Slow cinema", "Neon streets, jazz clubs, and one taxi ride that changes everything.", "Award winner  |  2h 08m", "MOVIE", R.drawable.hero_city_after_rain, R.drawable.poster_city_after_rain),
                new DemoItem("Blue Hour Arcade", "Retro sci-fi", "Friends discover an arcade machine that stores forgotten memories.", "Top 10  |  Sci-fi", "TOP 10", R.drawable.hero_blue_hour_arcade, R.drawable.poster_blue_hour_arcade)
        };
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static final class ImmersiveBackdropView extends View {
        private static final long FADE_MS = 360L;
        private final DemoItem[] items;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Rect bitmapSrcRect = new Rect();
        private final RectF heroRect = new RectF();
        private final RectF chipRect = new RectF();
        private final RectF badgeRect = new RectF();
        private final Bitmap[] heroBitmaps;
        private int selectedIndex;
        private int previousIndex;
        private long animationStart;

        ImmersiveBackdropView(Context context, DemoItem[] items) {
            super(context);
            this.items = items;
            heroBitmaps = new Bitmap[items.length];
            for (int i = 0; i < items.length; i++) {
                heroBitmaps[i] = BitmapFactory.decodeResource(getResources(), items[i].heroResId);
            }
            textPaint.setColor(Color.WHITE);
            textPaint.setSubpixelText(true);
            textPaint.setLinearText(true);
        }

        void select(int index) {
            if (index == selectedIndex) {
                return;
            }
            previousIndex = selectedIndex;
            selectedIndex = index;
            animationStart = System.currentTimeMillis();
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int width = getWidth();
            int height = getHeight();
            if (width <= 0 || height <= 0) {
                return;
            }

            float progress = animationStart == 0L
                    ? 1f
                    : Math.min(1f, (System.currentTimeMillis() - animationStart) / (float) FADE_MS);
            drawBackdrop(canvas, items[previousIndex], 1f);
            drawBackdrop(canvas, items[selectedIndex], progress);
            drawScrims(canvas, width, height);
            drawContent(canvas, items[selectedIndex]);
            if (progress < 1f) {
                postInvalidateOnAnimation();
            }
        }

        private void drawBackdrop(Canvas canvas, DemoItem item, float alphaFraction) {
            int alpha = Math.round(255f * clamp(alphaFraction, 0f, 1f));
            heroRect.set(getWidth() * 0.24f, 0f, getWidth(), getHeight() * 0.82f);
            Bitmap bitmap = heroBitmaps[indexOf(item)];
            if (bitmap != null) {
                paint.setAlpha(alpha);
                drawBitmapCenterCrop(canvas, bitmap, heroRect, bitmapSrcRect, paint);
                paint.setAlpha(255);
            }
        }

        private int indexOf(DemoItem item) {
            for (int i = 0; i < items.length; i++) {
                if (items[i] == item) {
                    return i;
                }
            }
            return 0;
        }

        private void drawScrims(Canvas canvas, int width, int height) {
            paint.setShader(new LinearGradient(
                    0f,
                    0f,
                    width,
                    height,
                    new int[]{0xDC000000, 0x66000000, 0xF0000000},
                    new float[]{0f, 0.54f, 1f},
                    Shader.TileMode.CLAMP));
            canvas.drawRect(0f, 0f, width, height, paint);
            paint.setShader(null);

            paint.setShader(new LinearGradient(
                    0f,
                    0f,
                    0f,
                    height,
                    new int[]{0x3A000000, 0x00000000, 0xE8000000},
                    new float[]{0f, 0.46f, 1f},
                    Shader.TileMode.CLAMP));
            canvas.drawRect(0f, 0f, width, height, paint);
            paint.setShader(null);

            paint.setColor(0xC9000000);
            canvas.drawRect(0f, height - dp(278), width, height, paint);
        }

        private void drawContent(Canvas canvas, DemoItem item) {
            float left = dp(72);
            float top = dp(126);
            drawText(canvas, "FEATURED", left, top, dp(13), 0xB8FFFFFF, true);
            drawText(canvas, item.title, left, top + dp(66), dp(52), Color.WHITE, true);
            drawMultiline(canvas, item.description, left, top + dp(122), getWidth() * 0.42f, dp(20), 0xE2FFFFFF);
            chipRect.set(left, top + dp(196), left + dp(308), top + dp(238));
            paint.setColor(0x3DFFFFFF);
            canvas.drawRoundRect(chipRect, dp(21), dp(21), paint);
            drawText(canvas, item.meta, chipRect.left + dp(20), chipRect.top + dp(27), dp(15), Color.WHITE, false);

            badgeRect.set(left, top + dp(262), left + dp(170), top + dp(306));
            paint.setColor(0xE8FFFFFF);
            canvas.drawRoundRect(badgeRect, dp(20), dp(20), paint);
            drawText(canvas, "Watch now", badgeRect.left + dp(24), badgeRect.top + dp(28), dp(15), 0xFF121820, true);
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
                if (end < text.length()) {
                    int lastSpace = text.lastIndexOf(' ', end - 1);
                    if (lastSpace > start) {
                        end = lastSpace;
                    }
                }
                canvas.drawText(text, start, end, x, lineY, textPaint);
                start = end;
                while (start < text.length() && text.charAt(start) == ' ') {
                    start++;
                }
                lineY += textSize * 1.35f;
            }
        }

        private void drawText(Canvas canvas, String text, float x, float baseline, float textSize, int color, boolean bold) {
            textPaint.setTextSize(textSize);
            textPaint.setColor(color);
            textPaint.setFakeBoldText(bold);
            canvas.drawText(text, x, baseline, textPaint);
        }

        private int withAlpha(int color, int alpha) {
            return (color & 0x00FFFFFF) | (Math.max(0, Math.min(255, alpha)) << 24);
        }

        private float clamp(float value, float min, float max) {
            return Math.max(min, Math.min(max, value));
        }

        private int dp(float value) {
            return Math.round(value * getResources().getDisplayMetrics().density);
        }
    }

    private static final class PosterCardView extends View {
        private final DemoItem item;
        private final Bitmap posterBitmap;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Rect bitmapSrcRect = new Rect();
        private final RectF rect = new RectF();
        private final RectF badgeRect = new RectF();
        private final Path clipPath = new Path();
        private final Path playPath = new Path();

        PosterCardView(Context context, DemoItem item) {
            super(context);
            this.item = item;
            posterBitmap = BitmapFactory.decodeResource(getResources(), item.posterResId);
            textPaint.setColor(Color.WHITE);
            textPaint.setSubpixelText(true);
            textPaint.setLinearText(true);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            rect.set(0f, 0f, getWidth(), getHeight());
            clipPath.reset();
            clipPath.addRoundRect(rect, dp(18), dp(18), Path.Direction.CW);
            int saveCount = canvas.save();
            canvas.clipPath(clipPath);
            paint.setStyle(Paint.Style.FILL);
            if (posterBitmap != null) {
                drawBitmapCenterCrop(canvas, posterBitmap, rect, bitmapSrcRect, paint);
            } else {
                paint.setColor(0xFF202733);
                canvas.drawRoundRect(rect, dp(18), dp(18), paint);
            }

            badgeRect.set(dp(18), dp(18), dp(76), dp(44));
            paint.setColor(0xD7202730);
            canvas.drawRoundRect(badgeRect, dp(12), dp(12), paint);
            textPaint.setColor(Color.WHITE);
            textPaint.setTextSize(dp(11));
            textPaint.setFakeBoldText(true);
            canvas.drawText(item.badge, badgeRect.left + dp(11), badgeRect.top + dp(18), textPaint);

            paint.setShader(new LinearGradient(
                    0f,
                    getHeight() - dp(86),
                    0f,
                    getHeight(),
                    0x00000000,
                    0xD2000000,
                    Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, dp(18), dp(18), paint);
            paint.setShader(null);

            textPaint.setColor(Color.WHITE);
            textPaint.setTextSize(dp(16));
            textPaint.setFakeBoldText(true);
            canvas.drawText(item.title, dp(18), getHeight() - dp(32), textPaint);
            textPaint.setColor(0xB8FFFFFF);
            textPaint.setTextSize(dp(11));
            textPaint.setFakeBoldText(false);
            canvas.drawText(item.category, dp(18), getHeight() - dp(13), textPaint);
            canvas.restoreToCount(saveCount);
        }

        private int dp(float value) {
            return Math.round(value * getResources().getDisplayMetrics().density);
        }
    }

    private static void drawBitmapCenterCrop(Canvas canvas,
                                             Bitmap bitmap,
                                             RectF dest,
                                             Rect src,
                                             Paint paint) {
        float bitmapRatio = bitmap.getWidth() / (float) bitmap.getHeight();
        float destRatio = dest.width() / Math.max(1f, dest.height());
        if (bitmapRatio > destRatio) {
            int srcWidth = Math.round(bitmap.getHeight() * destRatio);
            int left = Math.max(0, (bitmap.getWidth() - srcWidth) / 2);
            src.set(left, 0, Math.min(bitmap.getWidth(), left + srcWidth), bitmap.getHeight());
        } else {
            int srcHeight = Math.round(bitmap.getWidth() / destRatio);
            int top = Math.max(0, (bitmap.getHeight() - srcHeight) / 2);
            src.set(0, top, bitmap.getWidth(), Math.min(bitmap.getHeight(), top + srcHeight));
        }
        canvas.drawBitmap(bitmap, src, dest, paint);
    }

    private static final class DemoItem {
        final String title;
        final String category;
        final String description;
        final String meta;
        final String badge;
        final int heroResId;
        final int posterResId;

        DemoItem(String title, String category, String description, String meta, String badge, int heroResId, int posterResId) {
            this.title = title;
            this.category = category;
            this.description = description;
            this.meta = meta;
            this.badge = badge;
            this.heroResId = heroResId;
            this.posterResId = posterResId;
        }
    }
}
