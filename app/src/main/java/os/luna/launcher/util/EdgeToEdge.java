package os.luna.launcher.util;

import android.app.Activity;
import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Draws behind the system status/navigation bars on every Android version —
 * not just API 35+, where Android 15 enforces this regardless of what the
 * app asks for — and pads the given root view by the system bar insets so
 * content never sits under them. Call once per Activity, right after
 * setContentView.
 */
public final class EdgeToEdge {
    private EdgeToEdge() {}

    public static void apply(Activity activity, View root) {
        WindowCompat.setDecorFitsSystemWindows(activity.getWindow(), false);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }
}
