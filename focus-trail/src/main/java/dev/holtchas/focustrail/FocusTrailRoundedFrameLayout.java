package dev.holtchas.focustrail;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Outline;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;

/**
 * FrameLayout with real rounded clipping and a matching focus-trail radius.
 *
 * 带真实圆角裁剪的 FrameLayout，并把同一圆角半径提供给焦点流光使用。
 */
public class FocusTrailRoundedFrameLayout extends FrameLayout implements FocusTrailShapeProvider {
    private float radiusPx;

    public FocusTrailRoundedFrameLayout(Context context) {
        this(context, null);
    }

    public FocusTrailRoundedFrameLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public FocusTrailRoundedFrameLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    private void init(Context context, AttributeSet attrs) {
        if (attrs != null) {
            TypedArray array = context.obtainStyledAttributes(attrs, R.styleable.FocusTrailRoundedFrameLayout);
            radiusPx = array.getDimension(R.styleable.FocusTrailRoundedFrameLayout_focusTrailClipRadius, 0f);
            array.recycle();
        }
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radiusPx);
            }
        });
        setClipToOutline(radiusPx > 0f);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            setDefaultFocusHighlightEnabled(false);
        }
    }

    /**
     * Sets the visual clipping radius in pixels.
     *
     * 设置实际裁剪圆角，单位 px；焦点流光会复用这个半径。
     */
    public void setClipRadius(float radiusPx) {
        this.radiusPx = Math.max(0f, radiusPx);
        setClipToOutline(this.radiusPx > 0f);
        invalidateOutline();
        invalidate();
    }

    @Override
    public float getFocusTrailCornerRadiusPx() {
        return radiusPx;
    }
}
