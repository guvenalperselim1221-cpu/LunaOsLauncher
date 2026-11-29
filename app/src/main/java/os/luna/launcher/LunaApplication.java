package os.luna.launcher;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import os.luna.launcher.data.PrefsManager;

/** Applies the saved theme choice before any Activity inflates its views. */
public final class LunaApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        PrefsManager prefs = new PrefsManager(this);
        int mode = prefs.getThemeMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        AppCompatDelegate.setDefaultNightMode(mode);
    }
}
