package com.zoffcc.applications.aod;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Host tests for the burn-in protection of the camera ring.
 * ./gradlew :app:testDebugUnitTest
 */
public class RingGapTest
{
    private static final float EXACT = 0.001f;
    private static final float STROKE = 10f;
    private static final int POSITIONS = 5;

    @Test
    public void theFirstPositionIsTheNormalRing()
    {
        assertEquals(16f, RingGap.px(STROKE, 0), EXACT);
    }

    @Test
    public void theLineNeverTouchesTheCamera()
    {
        for (int position = 0; position < POSITIONS; position++)
        {
            float innerEdge = RingGap.px(STROKE, position) - STROKE / 2f;
            assertTrue("position " + position, innerEdge > 0f);
        }
    }

    @Test
    public void noPartOfTheLineIsLitInEveryPosition()
    {
        float smallest = RingGap.px(STROKE, 0);
        float biggest = RingGap.px(STROKE, 0);
        for (int position = 1; position < POSITIONS; position++)
        {
            smallest = Math.min(smallest, RingGap.px(STROKE, position));
            biggest = Math.max(biggest, RingGap.px(STROKE, position));
        }
        // the smallest and the biggest ring do not overlap at all
        assertTrue(biggest - smallest > STROKE);
    }

    @Test
    public void anyPositionNumberIsSafe()
    {
        assertEquals(RingGap.px(STROKE, 0), RingGap.px(STROKE, POSITIONS), EXACT);
        assertEquals(RingGap.px(STROKE, 4), RingGap.px(STROKE, -1), EXACT);
    }
}
