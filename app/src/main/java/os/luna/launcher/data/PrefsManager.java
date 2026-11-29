package os.luna.launcher.data;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import os.luna.launcher.model.FolderInfo;
import os.luna.launcher.model.HomeItem;

/**
 * Persists the home screen layout and app preferences. Encoding is deliberately
 * plain delimited strings in SharedPreferences rather than JSON: the data is
 * small (a couple dozen entries at most) and this avoids a JSON dependency for
 * something this simple.
 */
public final class PrefsManager {

    private static final String PREFS = "lunaos_launcher_prefs";
    private static final String KEY_HOME_ORDER = "home_order"; // "app:pkg" or "folder:id", comma-joined
    private static final String KEY_FOLDER_IDS = "folder_ids";
    private static final String KEY_FOLDER_NAME_PREFIX = "folder_name_";
    private static final String KEY_FOLDER_APPS_PREFIX = "folder_apps_";
    private static final String KEY_THEME_MODE = "theme_mode"; // AppCompatDelegate MODE_NIGHT_*

    private final SharedPreferences prefs;

    public PrefsManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // ---------- Home layout ----------

    public List<HomeItem> loadHomeLayout() {
        List<HomeItem> items = new ArrayList<>();
        String raw = prefs.getString(KEY_HOME_ORDER, "");
        if (raw.isEmpty()) return items;

        for (String token : raw.split(",")) {
            if (token.startsWith("app:")) {
                items.add(HomeItem.ofApp(token.substring(4)));
            } else if (token.startsWith("folder:")) {
                FolderInfo folder = loadFolder(token.substring(7));
                if (folder != null) items.add(HomeItem.ofFolder(folder));
            }
        }
        return items;
    }

    public void saveHomeLayout(List<HomeItem> items) {
        StringBuilder sb = new StringBuilder();
        for (HomeItem item : items) {
            if (sb.length() > 0) sb.append(',');
            if (item.type == HomeItem.Type.APP) {
                sb.append("app:").append(item.appPackageName);
            } else {
                sb.append("folder:").append(item.folder.id);
            }
        }
        prefs.edit().putString(KEY_HOME_ORDER, sb.toString()).apply();
    }

    public void addAppToHome(String packageName) {
        List<HomeItem> items = loadHomeLayout();
        for (HomeItem item : items) {
            if (item.type == HomeItem.Type.APP && item.appPackageName.equals(packageName)) return;
        }
        items.add(HomeItem.ofApp(packageName));
        saveHomeLayout(items);
    }

    public void resetHomeLayout() {
        for (String id : getFolderIds()) {
            prefs.edit().remove(KEY_FOLDER_NAME_PREFIX + id).remove(KEY_FOLDER_APPS_PREFIX + id).apply();
        }
        prefs.edit().remove(KEY_HOME_ORDER).remove(KEY_FOLDER_IDS).apply();
    }

    // ---------- Folders ----------

    public FolderInfo createFolder(String name) {
        String id = UUID.randomUUID().toString();
        FolderInfo folder = new FolderInfo(id, name);
        Set<String> ids = getFolderIds();
        ids.add(id);
        prefs.edit()
                .putStringSet(KEY_FOLDER_IDS, ids)
                .putString(KEY_FOLDER_NAME_PREFIX + id, name)
                .putString(KEY_FOLDER_APPS_PREFIX + id, "")
                .apply();
        return folder;
    }

    public FolderInfo loadFolder(String id) {
        if (!getFolderIds().contains(id)) return null;
        String name = prefs.getString(KEY_FOLDER_NAME_PREFIX + id, "Folder");
        FolderInfo folder = new FolderInfo(id, name);
        String apps = prefs.getString(KEY_FOLDER_APPS_PREFIX + id, "");
        if (!apps.isEmpty()) {
            for (String pkg : apps.split(",")) folder.packageNames.add(pkg);
        }
        return folder;
    }

    public void saveFolder(FolderInfo folder) {
        prefs.edit()
                .putString(KEY_FOLDER_NAME_PREFIX + folder.id, folder.name)
                .putString(KEY_FOLDER_APPS_PREFIX + folder.id, String.join(",", folder.packageNames))
                .apply();
    }

    public void deleteFolder(String id) {
        Set<String> ids = getFolderIds();
        ids.remove(id);
        prefs.edit()
                .putStringSet(KEY_FOLDER_IDS, ids)
                .remove(KEY_FOLDER_NAME_PREFIX + id)
                .remove(KEY_FOLDER_APPS_PREFIX + id)
                .apply();

        List<HomeItem> items = loadHomeLayout();
        items.removeIf(item -> item.type == HomeItem.Type.FOLDER && item.folder.id.equals(id));
        saveHomeLayout(items);
    }

    private Set<String> getFolderIds() {
        return new LinkedHashSet<>(prefs.getStringSet(KEY_FOLDER_IDS, new LinkedHashSet<>()));
    }

    // ---------- Theme ----------

    public int getThemeMode(int defaultMode) {
        return prefs.getInt(KEY_THEME_MODE, defaultMode);
    }

    public void setThemeMode(int mode) {
        prefs.edit().putInt(KEY_THEME_MODE, mode).apply();
    }
}
