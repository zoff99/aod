package com.zoffcc.applications.aod;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A short list of "name=value;" entries kept in one text setting.
 *
 * The text can come from a hand-edited backup file, so broken entries are
 * ignored and every list has a maximum length. Pure Java, host tested.
 */
public final class EntryList
{
    private EntryList()
    {
        // only static methods
    }

    /** The entries in their stored order, at most max of them. Never null. */
    public static LinkedHashMap<String, String> parse(String text, int max)
    {
        LinkedHashMap<String, String> entries = new LinkedHashMap<>();
        if (text == null)
        {
            return entries;
        }
        int start = 0;
        while (start < text.length() && entries.size() < max)
        {
            int end = text.indexOf(';', start);
            if (end < 0)
            {
                end = text.length();
            }
            String entry = text.substring(start, end);
            int equals = entry.indexOf('=');
            if (equals > 0)
            {
                entries.put(entry.substring(0, equals), entry.substring(equals + 1));
            }
            start = end + 1;
        }
        return entries;
    }

    /**
     * The text with this entry first. An older entry of the same name is
     * replaced, or only removed when the value is null. If the list gets too
     * long, the last entries are dropped.
     */
    public static String putFirst(String text, String name, String value, int max)
    {
        LinkedHashMap<String, String> old = parse(text, max);
        old.remove(name);
        LinkedHashMap<String, String> result = new LinkedHashMap<>();
        if (value != null)
        {
            result.put(name, value);
        }
        result.putAll(old);
        return toText(result, max);
    }

    /**
     * For lists whose values are times: stores the time, unless a newer one is
     * already there, and keeps the newest entries, newest first.
     */
    public static String putTime(String text, String name, long time, int max)
    {
        LinkedHashMap<String, String> entries = parse(text, max);
        if (toTime(entries.get(name)) >= time)
        {
            return text;
        }
        entries.put(name, String.valueOf(time));

        List<Map.Entry<String, String>> sorted = new ArrayList<>(entries.entrySet());
        sorted.sort((a, b) -> Long.compare(toTime(b.getValue()), toTime(a.getValue())));
        LinkedHashMap<String, String> result = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : sorted)
        {
            result.put(entry.getKey(), entry.getValue());
        }
        return toText(result, max);
    }

    /** The stored time, or 0 when there is none or it is not a number. */
    public static long toTime(String value)
    {
        if (value == null)
        {
            return 0L;
        }
        try
        {
            return Long.parseLong(value);
        }
        catch (NumberFormatException e)
        {
            return 0L;
        }
    }

    private static String toText(LinkedHashMap<String, String> entries, int max)
    {
        StringBuilder text = new StringBuilder();
        int count = 0;
        for (Map.Entry<String, String> entry : entries.entrySet())
        {
            if (count >= max)
            {
                break;
            }
            text.append(entry.getKey()).append('=').append(entry.getValue()).append(';');
            count++;
        }
        return text.toString();
    }
}
