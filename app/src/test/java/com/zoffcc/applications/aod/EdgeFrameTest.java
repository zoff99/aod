package com.zoffcc.applications.aod;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Host tests for the screen edge frame.
 * ./gradlew :app:testDebugUnitTest
 */
public class EdgeFrameTest
{
    private static final float EXACT = 0.001f;

    @Test
    public void withoutAdjustmentsItIsTheAutomaticFrame()
    {
        EdgeFrame f = EdgeFrame.of(1080, 1200, 20f, 0, 0, 0, 0, 0);
        assertEquals(20f, f.left, EXACT);
        assertEquals(20f, f.top, EXACT);
        assertEquals(1060f, f.right, EXACT);
        assertEquals(1180f, f.bottom, EXACT);
        assertEquals(64.8f, f.corner, EXACT);
    }

    @Test
    public void offsetsMoveTheFrameWithoutResizingIt()
    {
        EdgeFrame f = EdgeFrame.of(1080, 1200, 20f, 7, -5, 0, 0, 0);
        assertEquals(27f, f.left, EXACT);
        assertEquals(1067f, f.right, EXACT);
        assertEquals(15f, f.top, EXACT);
        assertEquals(1175f, f.bottom, EXACT);
    }

    @Test
    public void sizeChangesAreSplitOverBothSides()
    {
        EdgeFrame f = EdgeFrame.of(1080, 1200, 20f, 0, 0, 40, -10, 0);
        assertEquals(0f, f.left, EXACT);
        assertEquals(1080f, f.right, EXACT);
        assertEquals(25f, f.top, EXACT);
        assertEquals(1175f, f.bottom, EXACT);
    }

    @Test
    public void theCornerStaysBetweenSharpAndHalfASide()
    {
        assertEquals(94.8f, EdgeFrame.of(1080, 1200, 20f, 0, 0, 0, 0, 30).corner, EXACT);
        assertEquals(0f, EdgeFrame.of(1080, 1200, 20f, 0, 0, 0, 0, -500).corner, EXACT);
        assertEquals(520f, EdgeFrame.of(1080, 1200, 20f, 0, 0, 0, 0, 5000).corner, EXACT);
    }

    @Test
    public void absurdValuesNeverTurnTheFrameInsideOut()
    {
        EdgeFrame f = EdgeFrame.of(0, 0, 50f, 0, 0, -9999, -9999, -9999);
        assertTrue(f.right > f.left);
        assertTrue(f.bottom > f.top);
        assertTrue(f.corner >= 0f);
    }
}
