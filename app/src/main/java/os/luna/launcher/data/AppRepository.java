package os.luna.launcher.data;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.util.LruCache;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import os.luna.launcher.model.AppInfo;

/**
 * Loads every launchable app via the package manager and keeps decoded icons
 * in a small in-memory cache so the drawer and home grid don't re-decode on
 * every scroll. Not a singleton tied to Application to keep lifecycle simple;
 * callers hold one instance per Activity and let it get collected with it.
 */
public final class AppRepository {

    private final PackageManager pm;
    private final LruCache<String, Drawable> iconCache = new LruCache<>(200);
    private List<AppInfo> cachedApps;

    public AppRepository(Context context) {
        this.pm = context.getApplicationContext().getPackageManager();
    }

    /** Full, alphabetically sorted list of apps with a launcher entry. Cached after first call. */
    public List<AppInfo> getAllApps() {
        if (cachedApps != null) return cachedApps;

        Intent launcherIntent = new Intent(Intent.ACTION_MAIN);
        launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> resolved = pm.queryIntentActivities(launcherIntent, 0);
        Map<String, AppInfo> byPackage = new HashMap<>();

        for (ResolveInfo info : resolved) {
            String pkg = info.activityInfo.packageName;
            // One entry per package: first launcher activity found wins, matching
            // how every stock launcher collapses multi-activity apps to one icon.
            if (byPackage.containsKey(pkg)) continue;

            String label = info.loadLabel(pm).toString();
            Drawable icon = loadIcon(pkg, info);
            byPackage.put(pkg, new AppInfo(pkg, info.activityInfo.name, label, icon));
        }

        List<AppInfo> apps = new ArrayList<>(byPackage.values());
        Collections.sort(apps, Comparator.comparing(a -> a.label.toLowerCase()));
        cachedApps = apps;
        return apps;
    }

    public AppInfo findByPackage(String packageName) {
        for (AppInfo app : getAllApps()) {
            if (app.packageName.equals(packageName)) return app;
        }
        return null;
    }

    private Drawable loadIcon(String pkg, ResolveInfo info) {
        Drawable cached = iconCache.get(pkg);
        if (cached != null) return cached;
        Drawable icon = info.loadIcon(pm);
        iconCache.put(pkg, icon);
        return icon;
    }

    /** Launches an app the same way the system launcher does: via its launch intent. */
    public boolean launch(Context context, String packageName) {
        Intent launchIntent = pm.getLaunchIntentForPackage(packageName);
        if (launchIntent == null) return false;
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(launchIntent);
        return true;
    }

    /** Invalidate the cache, e.g. after an ACTION_PACKAGE_ADDED/REMOVED broadcast. */
    public void invalidate() {
        cachedApps = null;
    }
}
