package os.luna.launcher.model;

/** One slot on the home grid: either a single app or a folder. */
public final class HomeItem {
    public enum Type { APP, FOLDER }

    public final Type type;
    public final String appPackageName; // set when type == APP
    public final FolderInfo folder;     // set when type == FOLDER

    private HomeItem(Type type, String appPackageName, FolderInfo folder) {
        this.type = type;
        this.appPackageName = appPackageName;
        this.folder = folder;
    }

    public static HomeItem ofApp(String packageName) {
        return new HomeItem(Type.APP, packageName, null);
    }

    public static HomeItem ofFolder(FolderInfo folder) {
        return new HomeItem(Type.FOLDER, null, folder);
    }
}
