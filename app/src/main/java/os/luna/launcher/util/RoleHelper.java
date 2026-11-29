package os.luna.launcher.util;

import android.app.Activity;
import android.app.role.RoleManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

/** Asks the system to make this app the default Home app, API-appropriately. */
public final class RoleHelper {

    private RoleHelper() {}

    public static void requestDefaultLauncher(Activity activity, int requestCode) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            RoleManager roleManager = activity.getSystemService(RoleManager.class);
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)
                    && !roleManager.isRoleHeld(RoleManager.ROLE_HOME)) {
                activity.startActivityForResult(
                        roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME), requestCode);
                return;
            }
        }
        // Pre-Q, or the role is already held / unavailable: the system's own
        // Home picker takes over the next time Home is pressed while more than
        // one launcher is installed. App details is the closest manual fallback.
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.parse("package:" + activity.getPackageName()));
        activity.startActivity(intent);
    }
}
