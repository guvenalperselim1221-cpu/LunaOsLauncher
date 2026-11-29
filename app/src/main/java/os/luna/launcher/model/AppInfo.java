package os.luna.launcher.model;

import android.graphics.drawable.Drawable;

/** Immutable snapshot of one launchable app, as seen by the drawer and home grid. */
public final class AppInfo {
    public final String packageName;
    public final String activityName;
    public final String label;
    public final Drawable icon;

    public AppInfo(String packageName, String activityName, String label, Drawable icon) {
        this.packageName = packageName;
        this.activityName = activityName;
        this.label = label;
        this.icon = icon;
    }
}
