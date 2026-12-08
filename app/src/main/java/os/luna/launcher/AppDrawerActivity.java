package os.luna.launcher;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.PopupMenu;
import androidx.appcompat.widget.SearchView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import os.luna.launcher.adapter.DrawerAdapter;
import os.luna.launcher.data.AppRepository;
import os.luna.launcher.data.PrefsManager;
import os.luna.launcher.databinding.ActivityDrawerBinding;
import os.luna.launcher.model.AppInfo;

/** Full alphabetical app list with live search, opened from the Home screen's dock button. */
public final class AppDrawerActivity extends AppCompatActivity implements DrawerAdapter.Listener {

    private ActivityDrawerBinding binding;
    private AppRepository repository;
    private PrefsManager prefs;
    private DrawerAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDrawerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        os.luna.launcher.util.EdgeToEdge.apply(this, binding.getRoot());

        repository = new AppRepository(this);
        prefs = new PrefsManager(this);

        adapter = new DrawerAdapter(repository.getAllApps(), this);
        binding.drawerList.setLayoutManager(new LinearLayoutManager(this));
        binding.drawerList.setAdapter(adapter);

        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.getFilter().filter(newText);
                return true;
            }
        });
    }

    @Override
    public void onAppClick(AppInfo app) {
        repository.launch(this, app.packageName);
        finish();
        overridePendingTransition(android.R.anim.fade_in, R.anim.stay_still);
    }

    @Override
    public void onAppLongClick(AppInfo app, View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(0, 1, 0, R.string.action_add_to_home);
        menu.getMenu().add(0, 2, 1, R.string.action_app_info);
        menu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == 1) {
                prefs.addAppToHome(app.packageName);
                Toast.makeText(this, R.string.action_add_to_home, Toast.LENGTH_SHORT).show();
                return true;
            } else if (id == 2) {
                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                intent.setData(Uri.parse("package:" + app.packageName));
                startActivity(intent);
                return true;
            }
            return false;
        });
        menu.show();
    }
}
