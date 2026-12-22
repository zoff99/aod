package com.zoffcc.applications.aod;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.LauncherApps;
import android.content.pm.PackageManager;
import android.os.UserHandle;

/**
 * Finds an installed app by its package name, also when it is installed only
 * in the work profile. The normal lookup knows just the personal profile, so
 * such an app would have no icon and no name. Needs no extra permission.
 */
public final class AppLookup
{
    private AppLookup() {}

    /**
     * @return the app, never null
     * @throws PackageManager.NameNotFoundException when no profile has it
     */
    public static ApplicationInfo find(Context c, String pkg)
            throws PackageManager.NameNotFoundException
    {
        try
        {
            return c.getPackageManager().getApplicationInfo(pkg, 0);
        }
        catch (PackageManager.NameNotFoundException e)
        {
            ApplicationInfo info = findInOtherProfiles(c, pkg);
            if (info == null)
            {
                throw e;
            }
            return info;
        }
    }

    private static ApplicationInfo findInOtherProfiles(Context c, String pkg)
    {
        LauncherApps apps = (LauncherApps) c.getSystemService(Context.LAUNCHER_APPS_SERVICE);
        if (apps == null)
        {
            return null;
        }
        for (UserHandle profile : apps.getProfiles())
        {
            try
            {
                ApplicationInfo info = apps.getApplicationInfo(pkg, 0, profile);
                if (info != null)
                {
                    return info;
                }
            }
            catch (Exception ignored)
            {
                // not in this profile, or the profile is locked: try the next
            }
        }
        return null;
    }
}
