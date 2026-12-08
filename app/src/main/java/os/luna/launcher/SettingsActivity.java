package os.luna.launcher;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import os.luna.launcher.data.PrefsManager;
import os.luna.launcher.databinding.ActivitySettingsBinding;
import os.luna.launcher.util.RoleHelper;

public final class SettingsActivity extends AppCompatActivity {

    private static final int REQ_SET_DEFAULT_LAUNCHER = 100;

    private ActivitySettingsBinding binding;
    private PrefsManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        os.luna.launcher.util.EdgeToEdge.apply(this, binding.getRoot());

        prefs = new PrefsManager(this);

        int mode = prefs.getThemeMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        if (mode == AppCompatDelegate.MODE_NIGHT_NO) binding.radioLight.setChecked(true);
        else if (mode == AppCompatDelegate.MODE_NIGHT_YES) binding.radioDark.setChecked(true);
        else binding.radioSystem.setChecked(true);

        binding.themeGroup.setOnCheckedChangeListener((group, checkedId) -> {
            int newMode;
            if (checkedId == binding.radioLight.getId()) newMode = AppCompatDelegate.MODE_NIGHT_NO;
            else if (checkedId == binding.radioDark.getId()) newMode = AppCompatDelegate.MODE_NIGHT_YES;
            else newMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
            prefs.setThemeMode(newMode);
            AppCompatDelegate.setDefaultNightMode(newMode);
        });

        binding.btnChangeWallpaper.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SET_WALLPAPER);
            startActivity(Intent.createChooser(intent, getString(R.string.btn_change_wallpaper)));
        });

        binding.btnSetDefaultLauncher.setOnClickListener(v ->
                RoleHelper.requestDefaultLauncher(this, REQ_SET_DEFAULT_LAUNCHER));

        binding.btnResetLayout.setOnClickListener(v -> {
            prefs.resetHomeLayout();
            finish();
        });
    }
}
