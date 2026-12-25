package com.zoffcc.applications.aod;

/**
 * Tells Threema chats apart by the number (id) of their notifications.
 * Threema calculates that number from the chat, so it is always the same for
 * the same chat. No name or text is needed for this.
 *
 * The rules come from NotificationIDs.kt in Threema's public source code
 * (https://github.com/threema-ch/threema-android), for all its editions:
 *  - a chat has a positive number, everything else a negative one;
 *  - each chat owns ten numbers in a row: the first one is for messages, the
 *    others are for extras such as reactions.
 */
public final class ThreemaChat
{
    private ThreemaChat()
    {
        // only static methods
    }

    private static final String APP = "ch.threema.app";
    private static final int NUMBERS_PER_CHAT = 10;

    public static boolean isSupported(String pkg)
    {
        return pkg != null && (pkg.equals(APP) || pkg.startsWith(APP + "."));
    }

    /**
     * The name under which a chat is stored: "package/number".
     *
     * @return null when this notification does not belong to a chat
     */
    public static String nameOf(String pkg, int notificationId)
    {
        if (!isSupported(pkg) || notificationId < NUMBERS_PER_CHAT)
        {
            return null;
        }
        int first = notificationId - (notificationId % NUMBERS_PER_CHAT);
        return pkg + "/" + first;
    }

    /**
     * The number part of a stored name.
     *
     * @return null when the name is not one that nameOf() would create
     */
    public static String numberIn(String name)
    {
        int slash = name.indexOf('/');
        if (slash < 0)
        {
            return null;
        }
        String number = name.substring(slash + 1);
        try
        {
            String expected = nameOf(name.substring(0, slash), Integer.parseInt(number));
            if (name.equals(expected))
            {
                return number;
            }
        }
        catch (NumberFormatException ignored)
        {
            // a broken entry from an edited backup file
        }
        return null;
    }
}
