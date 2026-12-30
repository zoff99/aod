package com.zoffcc.applications.aod;

import android.content.Context;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

/**
 * The language of the app. Android itself remembers the choice, not our
 * settings file, so it is never part of an export or import.
 *
 * The languages are in donottranslate.xml: language_tags and language_names.
 * The first entry is an empty tag: use the language of the phone.
 */
final class AppLanguage
{
    private AppLanguage()
    {
        // only static methods
    }

    /** Position of the chosen language in language_tags. */
    static int selected(Context c)
    {
        String[] tags = c.getResources().getStringArray(R.array.language_tags);
        return indexOf(tags, AppCompatDelegate.getApplicationLocales().toLanguageTags());
    }

    /** Android draws the open screens again in the new language. */
    static void select(Context c, int position)
    {
        if (position == selected(c))
        {
            return;
        }
        String[] tags = c.getResources().getStringArray(R.array.language_tags);
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tags[position]));
    }

    /** An unknown language counts as position 0, the language of the phone. */
    static int indexOf(String[] tags, String chosen)
    {
        for (int i = 0; i < tags.length; i++)
        {
            if (tags[i].equals(chosen))
            {
                return i;
            }
        }
        return 0;
    }
}
