package os.luna.launcher;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import os.luna.launcher.adapter.HomeAdapter;
import os.luna.launcher.data.AppRepository;
import os.luna.launcher.data.PrefsManager;
import os.luna.launcher.databinding.ActivityMainBinding;
import os.luna.launcher.model.FolderInfo;
import os.luna.launcher.model.HomeItem;

/**
 * The Home screen. launchMode="singleInstance" (set in the manifest) means
 * pressing Home always returns to this one running instance instead of
 * stacking new copies, matching how every other launcher behaves.
 */
public final class MainActivity extends AppCompatActivity implements HomeAdapter.Listener {

    private ActivityMainBinding binding;
    private AppRepository repository;
    private PrefsManager prefs;
    private HomeAdapter adapter;

    private final BroadcastReceiver packageChangeReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            repository.invalidate();
            adapter.notifyDataSetChanged();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        os.luna.launcher.util.EdgeToEdge.apply(this, binding.getRoot());

        repository = new AppRepository(this);
        prefs = new PrefsManager(this);

        List<HomeItem> items = prefs.loadHomeLayout();
        adapter = new HomeAdapter(items, repository, this);

        binding.homeGrid.setLayoutManager(new GridLayoutManager(this, computeSpanCount()));
        binding.homeGrid.setAdapter(adapter);
        attachDragHandling();
        updateEmptyState(items);

        binding.btnOpenDrawer.setOnClickListener(v -> {
            startActivity(new Intent(this, AppDrawerActivity.class));
            overridePendingTransition(R.anim.slide_up_in, R.anim.stay_still);
        });

        binding.btnSettings.setOnClickListener(v -> {
            startActivity(new Intent(this, SettingsActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Folder / drawer / settings screens can change the layout or icon set
        // while this Activity is paused, so re-read it every time we're shown.
        adapter.replaceAll(prefs.loadHomeLayout());
        updateEmptyState(adapter.getItems());

        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_PACKAGE_ADDED);
        filter.addAction(Intent.ACTION_PACKAGE_REMOVED);
        filter.addDataScheme("package");
        // Plain registerReceiver(receiver, filter) throws SecurityException at
        // runtime on API 33+ once targetSdk is 33 or higher (ours is 35) — an
        // export flag became mandatory. PACKAGE_ADDED/REMOVED are protected
        // system broadcasts only the OS can send, so NOT_EXPORTED is correct:
        // no other app needs to be able to trigger this receiver directly.
        ContextCompat.registerReceiver(
                this, packageChangeReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(packageChangeReceiver);
    }

    private int computeSpanCount() {
        float widthDp = getResources().getConfiguration().screenWidthDp;
        int span = Math.round(widthDp / 80f);
        return Math.max(3, Math.min(6, span));
    }

    private void attachDragHandling() {
        ItemTouchHelper helper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(
                ItemTouchHelper.UP | ItemTouchHelper.DOWN | ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT, 0) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                   @NonNull RecyclerView.ViewHolder viewHolder,
                                   @NonNull RecyclerView.ViewHolder target) {
                adapter.onItemMove(viewHolder.getBindingAdapterPosition(), target.getBindingAdapterPosition());
                return true;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                // Reordering only: swipe-to-remove isn't wired up, so nothing to do here.
            }

            @Override
            public void clearView(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
                super.clearView(recyclerView, viewHolder);
                adapter.commitOrder(); // persist once per drag, not once per frame
            }
        });
        helper.attachToRecyclerView(binding.homeGrid);
    }

    private void updateEmptyState(List<HomeItem> items) {
        binding.emptyHomeHint.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onAppClick(String packageName) {
        if (!repository.launch(this, packageName)) {
            Toast.makeText(this, R.string.empty_home, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onFolderClick(FolderInfo folder) {
        Intent intent = new Intent(this, FolderActivity.class);
        intent.putExtra(FolderActivity.EXTRA_FOLDER_ID, folder.id);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_up_in, R.anim.stay_still);
    }

    @Override
    public void onItemLongClick(int position, HomeItem item, View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(0, 1, 0, R.string.action_remove_from_home);
        if (item.type == HomeItem.Type.APP) {
            menu.getMenu().add(0, 2, 1, R.string.action_app_info);
        }
        menu.setOnMenuItemClickListener(menuItem -> {
            int id = menuItem.getItemId();
            if (id == 1) {
                List<HomeItem> items = adapter.getItems();
                items.remove(position);
                adapter.notifyItemRemoved(position);
                prefs.saveHomeLayout(items);
                updateEmptyState(items);
                return true;
            } else if (id == 2) {
                openAppInfo(item.appPackageName);
                return true;
            }
            return false;
        });
        menu.show();
    }

    @Override
    public void onOrderChanged(List<HomeItem> newOrder) {
        prefs.saveHomeLayout(newOrder);
    }

    private void openAppInfo(String packageName) {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.parse("package:" + packageName));
        startActivity(intent);
    }
}
