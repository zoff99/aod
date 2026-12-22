package com.zoffcc.applications.aod;

/**
 * Position and shape of the "screen edge" light frame, in pixels.
 *
 * The automatic frame sits just inside the screen. The adjustments move it,
 * make it wider or higher, and make its corners rounder. All adjustments
 * are 0 by default, which gives exactly the automatic frame.
 *
 * Pure math without Android classes, so it is host tested.
 */
public final class EdgeFrame
{
    /** The frame never gets smaller than this, whatever is configured. */
    static final float MIN_SIZE = 20f;
    /** Automatic corner radius, as a part of the shorter screen side. */
    static final float AUTO_CORNER = 0.06f;

    public float left;
    public float top;
    public float right;
    public float bottom;
    public float corner;

    /**
     * @param screenW      screen width
     * @param screenH      screen height
     * @param inset        distance of the automatic frame to the screen edge
     * @param offsetX      moves the frame: positive is right
     * @param offsetY      moves the frame: positive is down
     * @param widthChange  added to the width, half of it on each side
     * @param heightChange added to the height, half of it on each side
     * @param cornerChange added to the automatic corner radius
     */
    public static EdgeFrame of(int screenW, int screenH, float inset,
                               int offsetX, int offsetY,
                               int widthChange, int heightChange, int cornerChange)
    {
        float width = Math.max(MIN_SIZE, screenW - 2f * inset + widthChange);
        float height = Math.max(MIN_SIZE, screenH - 2f * inset + heightChange);
        float centerX = screenW / 2f + offsetX;
        float centerY = screenH / 2f + offsetY;

        EdgeFrame frame = new EdgeFrame();
        frame.left = centerX - width / 2f;
        frame.top = centerY - height / 2f;
        frame.right = centerX + width / 2f;
        frame.bottom = centerY + height / 2f;

        // 0 is a sharp corner; more than half a side cannot be drawn
        float wanted = Math.min(screenW, screenH) * AUTO_CORNER + cornerChange;
        float biggest = Math.min(width, height) / 2f;
        frame.corner = Math.max(0f, Math.min(biggest, wanted));
        return frame;
    }
}
