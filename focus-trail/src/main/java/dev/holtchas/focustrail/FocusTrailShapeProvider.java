package dev.holtchas.focustrail;

/**
 * Optional hook for views whose visual corner radius should be reused by the focus trail.
 *
 * 可选接口：当 View 的真实圆角需要同步给焦点流光时实现它。
 */
public interface FocusTrailShapeProvider {
    /**
     * Returns the corner radius used by the focus trail, in pixels.
     *
     * 返回焦点流光应使用的圆角半径，单位 px。
     */
    float getFocusTrailCornerRadiusPx();
}
