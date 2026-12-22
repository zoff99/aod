package com.zoffcc.applications.aod;

/**
 * Burn-in protection for the camera ring.
 *
 * The usual tiny move is smaller than the ring line is thick, so a part of
 * the line would be lit in every position. The ring therefore also gets a
 * bit smaller or bigger with every move.
 *
 * Pure math without Android classes, so it is host tested.
 */
public final class RingGap
{
    private RingGap() {}

    /** Gap from the camera to the middle of the line, in line thicknesses. */
    static final float NORMAL = 1.6f;

    /** Change of the gap for each burn-in position. The first is no change. */
    private static final float[] CHANGE = {0f, -0.8f, 0.4f, -0.4f, 0.8f};

    /**
     * @param strokePx thickness of the ring line in pixels
     * @param position burn-in position, any number is fine
     * @return the gap from the camera to the middle of the line in pixels
     */
    public static float px(float strokePx, int position)
    {
        // floorMod and not %, so a negative number cannot crash
        int index = Math.floorMod(position, CHANGE.length);
        return strokePx * (NORMAL + CHANGE[index]);
    }
}
