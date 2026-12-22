package com.zoffcc.applications.aod;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Host tests for the screen-takeover gate: the overlay steps aside while
 * any fullScreenIntent notification (incoming call, alarm) is active and
 * comes back only when the last one is gone.
 * ./gradlew :app:testDebugUnitTest
 */
public class TakeoverGateTest
{
    @Test
    public void firstKeyActivatesLastRemovalDeactivates()
    {
        TakeoverGate g = new TakeoverGate();
        assertFalse(g.active());
        assertTrue(g.add("call-1"));
        assertTrue(g.active());
        assertTrue(g.remove("call-1"));
        assertFalse(g.active());
    }

    @Test
    public void overlappingTakeoversStayActiveUntilAllAreGone()
    {
        TakeoverGate g = new TakeoverGate();
        assertTrue(g.add("call-1"));
        assertFalse(g.add("alarm-2"));      // second key: state unchanged
        assertTrue(g.active());
        assertFalse(g.remove("call-1"));    // one left: still active
        assertTrue(g.active());
        assertTrue(g.remove("alarm-2"));    // last one: state changed
        assertFalse(g.active());
    }

    @Test
    public void duplicateAddAndUnknownRemoveChangeNothing()
    {
        TakeoverGate g = new TakeoverGate();
        assertTrue(g.add("call-1"));
        assertFalse(g.add("call-1"));       // same key re-posted
        assertFalse(g.remove("never-seen"));
        assertTrue(g.active());
    }

    @Test
    public void nullKeysAreIgnored()
    {
        TakeoverGate g = new TakeoverGate();
        assertFalse(g.add(null));
        assertFalse(g.active());
        g.add("call-1");
        assertFalse(g.remove(null));
        assertTrue(g.active());
    }

    @Test
    public void clearResetsForAReload()
    {
        TakeoverGate g = new TakeoverGate();
        g.add("call-1");
        g.add("alarm-2");
        g.clear();
        assertFalse(g.active());
        assertTrue(g.add("call-3"));        // fresh start after reload
    }

    @Test
    public void withoutALimitItOwnsTheScreenAsLongAsItLasts()
    {
        assertTrue(TakeoverGate.remainingMs(false, 0L) > 0L);
        assertTrue(TakeoverGate.remainingMs(false, 3600000L) > 0L);
        assertTrue(TakeoverGate.remainingMs(false, -5L) > 0L);
    }

    @Test
    public void withTheLimitItOwnsTheScreenOnlyForAMinute()
    {
        assertEquals(60000L, TakeoverGate.remainingMs(true, 0L));
        assertEquals(1L, TakeoverGate.remainingMs(true, 59999L));
        assertEquals(0L, TakeoverGate.remainingMs(true, 60000L));
        assertEquals(0L, TakeoverGate.remainingMs(true, 86400000L));
        // posted "in the future": the clock was changed, do not wait forever
        assertEquals(0L, TakeoverGate.remainingMs(true, -86400000L));
    }

    @Test
    public void removedKeyCanBeAddedAgain()
    {
        TakeoverGate g = new TakeoverGate();
        g.add("call-1");
        g.remove("call-1");
        assertTrue(g.add("call-1"));        // a second incoming call
        assertTrue(g.active());
    }
}
