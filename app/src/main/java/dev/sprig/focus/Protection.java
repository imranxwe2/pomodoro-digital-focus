package dev.sprig.focus;

import android.app.admin.*;
import android.content.*;

public class Protection extends DeviceAdminReceiver {
    static ComponentName id(Context c) { return new ComponentName(c, Protection.class); }
    static boolean enabled(Context c) {
        DevicePolicyManager d = c.getSystemService(DevicePolicyManager.class);
        return d != null && d.isAdminActive(id(c));
    }
    static Intent activate(Context c) {
        return new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
            .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, id(c))
            .putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "Requires deactivation before uninstall. No lock, password or erase policies requested.");
    }
}
