package com.zoffcc.applications.aod;

import java.util.HashSet;

/**
 * Tracks the notifications that take over the screen -- an incoming call
 * or an alarm, recognised by the presence of a fullScreenIntent. While
 * any of them is active the AOD overlay must step aside: our window is
 * an accessibility overlay, which sits above every app window, so the
 * calling screen can only become visible when we hide ourselves.
 *
 * Pure key set, host tested. The notification listener feeds it (before
 * any app filtering -- an excluded app's incoming call still owns the
 * screen); the overlay service only sees the resulting boolean.
 */
public final class TakeoverGate
{
    /** How long a limited notification may own the screen. */
    static final long CLEARABLE_LIMIT_MS = 60000L;

    private final HashSet<String> keys = new HashSet<>();

    /**
     * A real call or alarm cannot be swiped away and ends by itself. Some
     * apps use a fullScreenIntent for a normal message too, and that one can
     * stay for days. With the limit it only gets a short time to show itself.
     *
     * @param limited the user can swipe the notification away, and the
     *                setting for this limit is on
     * @param ageMs   time since it was posted; negative after a clock change
     * @return how much longer it may own the screen, 0 when it may not
     */
    public static long remainingMs(boolean limited, long ageMs)
    {
        if (!limited)
        {
            return Long.MAX_VALUE;
        }
        if (ageMs < 0L || ageMs >= CLEARABLE_LIMIT_MS)
        {
            return 0L;
        }
        return CLEARABLE_LIMIT_MS - ageMs;
    }

    /**
     * @return true when this changed the active state (first key added)
     */
    public boolean add(String key)
    {
        if (key == null) { return false; }
        boolean before = !keys.isEmpty();
        keys.add(key);
        return !before && !keys.isEmpty();
    }

    /**
     * @return true when this changed the active state (last key removed)
     */
    public boolean remove(String key)
    {
        if (key == null) { return false; }
        boolean before = !keys.isEmpty();
        keys.remove(key);
        return before && keys.isEmpty();
    }

    public boolean active() { return !keys.isEmpty(); }

    public void clear() { keys.clear(); }
}
