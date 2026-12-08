package os.luna.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Toast;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;

import os.luna.launcher.adapter.FolderAdapter;
import os.luna.launcher.data.AppRepository;
import os.luna.launcher.data.PrefsManager;
import os.luna.launcher.databinding.ActivityFolderBinding;
import os.luna.launcher.model.FolderInfo;

/**
 * Transparent bottom-sheet-style screen for one folder: rename it, remove
 * apps from it, or delete it outright. Launching an app from inside a folder
 * is handled on the home grid itself; this screen only edits the folder.
 */
public final class FolderActivity extends Activity {

    public static final String EXTRA_FOLDER_ID = "folder_id";

    private ActivityFolderBinding binding;
    private PrefsManager prefs;
    private FolderInfo folder;
    private FolderAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFolderBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Bottom-anchored card: draw edge-to-edge but only grow the bottom
        // padding (by the nav bar inset, added to the 20dp already set in
        // XML) so Save/Delete clear a gesture or 3-button nav bar. Left/top/
        // right stay exactly as designed.
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        int basePadding = binding.getRoot().getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), basePadding + bars.bottom);
            return insets;
        });

        prefs = new PrefsManager(this);
        AppRepository repository = new AppRepository(this);

        String folderId = getIntent().getStringExtra(EXTRA_FOLDER_ID);
        folder = prefs.loadFolder(folderId);
        if (folder == null) {
            finish();
            return;
        }

        binding.folderNameInput.setText(folder.name);
        adapter = new FolderAdapter(folder.packageNames, repository, this::removeApp);
        binding.folderGrid.setLayoutManager(new GridLayoutManager(this, 4));
        binding.folderGrid.setAdapter(adapter);

        binding.btnSaveFolder.setOnClickListener(v -> {
            String newName = binding.folderNameInput.getText().toString().trim();
            folder.name = newName.isEmpty() ? getString(R.string.folder_name_hint) : newName;
            prefs.saveFolder(folder);
            finish();
        });

        binding.btnDeleteFolder.setOnClickListener(v -> {
            prefs.deleteFolder(folder.id);
            Toast.makeText(this, R.string.action_remove_folder, Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void removeApp(String packageName) {
        folder.packageNames.remove(packageName);
        adapter.notifyDataSetChanged();
        prefs.saveFolder(folder);
    }
}
