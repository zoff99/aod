package com.zoffcc.applications.aod;

import android.content.Context;
import android.graphics.Color;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The app quirk "own color for each Threema chat": which chats were seen
 * lately and which color the user picked for them. While the quirk is off,
 * nothing is stored and no color is changed.
 */
public final class ThreemaColors
{
    private ThreemaColors()
    {
        // only static methods
    }

    /** How many of the last chats are remembered. */
    public static final int MAX_SEEN = 20;
    /** How many chats can have a color; after that the oldest choice is dropped. */
    public static final int MAX_COLORS = 100;

    /** One line of the list on the settings screen. */
    public static final class Chat
    {
        /** "package/number", see ThreemaChat. */
        public final String name;
        /** The color the user picked, or Color.TRANSPARENT for none. */
        public final int color;
        /** Time of the last notification, or 0 when not among the last chats. */
        public final long time;

        Chat(String name, int color, long time)
        {
            this.name = name;
            this.color = color;
            this.time = time;
        }
    }

    public static boolean enabled(Context c)
    {
        return Prefs.get(c).getBoolean(Prefs.QUIRK_THREEMA_COLORS,
                SettingsSchema.defBool(Prefs.QUIRK_THREEMA_COLORS));
    }

    /** The color for this notification, or Color.TRANSPARENT when there is none. */
    public static int colorFor(Context c, String pkg, int notificationId)
    {
        String name = ThreemaChat.nameOf(pkg, notificationId);
        if (name == null || !enabled(c))
        {
            return Color.TRANSPARENT;
        }
        return toColor(EntryList.parse(colorsText(c), MAX_COLORS).get(name));
    }

    /** Color.TRANSPARENT removes the color. */
    public static void setColor(Context c, String name, int color)
    {
        String value = null;
        if (color != Color.TRANSPARENT)
        {
            value = String.format("#%08X", color);
        }
        String text = EntryList.putFirst(colorsText(c), name, value, MAX_COLORS);
        Prefs.get(c).edit().putString(Prefs.QUIRK_THREEMA_CHAT_COLORS, text).apply();
    }

    /** Puts the chat of this notification on the list of the last chats. */
    public static void remember(Context c, String pkg, int notificationId, long time)
    {
        String name = ThreemaChat.nameOf(pkg, notificationId);
        if (name == null || !enabled(c))
        {
            return;
        }
        String old = seenText(c);
        String text = EntryList.putTime(old, name, time, MAX_SEEN);
        if (!text.equals(old))
        {
            Prefs.get(c).edit().putString(Prefs.QUIRK_THREEMA_SEEN, text).apply();
        }
    }

    /** The last chats, newest first, then all other chats that have a color. */
    public static List<Chat> chats(Context c)
    {
        Map<String, String> colors = EntryList.parse(colorsText(c), MAX_COLORS);
        Map<String, String> seen = EntryList.parse(seenText(c), MAX_SEEN);
        List<Chat> chats = new ArrayList<>();
        for (Map.Entry<String, String> entry : seen.entrySet())
        {
            String name = entry.getKey();
            chats.add(new Chat(name, toColor(colors.get(name)), EntryList.toTime(entry.getValue())));
        }
        for (Map.Entry<String, String> entry : colors.entrySet())
        {
            String name = entry.getKey();
            // skip broken entries of an edited backup file
            if (!seen.containsKey(name) && ThreemaChat.numberIn(name) != null)
            {
                chats.add(new Chat(name, toColor(entry.getValue()), 0L));
            }
        }
        return chats;
    }

    private static String colorsText(Context c)
    {
        return Prefs.get(c).getString(Prefs.QUIRK_THREEMA_CHAT_COLORS,
                SettingsSchema.defString(Prefs.QUIRK_THREEMA_CHAT_COLORS));
    }

    private static String seenText(Context c)
    {
        return Prefs.get(c).getString(Prefs.QUIRK_THREEMA_SEEN, "");
    }

    private static int toColor(String value)
    {
        if (value == null)
        {
            return Color.TRANSPARENT;
        }
        try
        {
            return Color.parseColor(value);
        }
        catch (Exception e)
        {
            // a broken entry from an edited backup file
            return Color.TRANSPARENT;
        }
    }
}
