package os.luna.launcher.model;

import java.util.ArrayList;
import java.util.List;

/** A user-created group of apps shown as a single icon on the home grid. */
public final class FolderInfo {
    public final String id;
    public String name;
    public final List<String> packageNames = new ArrayList<>();

    public FolderInfo(String id, String name) {
        this.id = id;
        this.name = name;
    }
}
