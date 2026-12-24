package com.system.updatex;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.os.Build;
import android.view.accessibility.AccessibilityEvent;

public class KioskAccessibilityService extends AccessibilityService {

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        boolean isUnlocked = getSharedPreferences("fr4nx_state", MODE_PRIVATE)
                .getBoolean("is_unlocked", false);
        boolean isActivated = getSharedPreferences("fr4nx_state", MODE_PRIVATE)
                .getBoolean("is_activated", false);

        if (isUnlocked) return;
        if (!isActivated) return;

        if (event == null || event.getPackageName() == null) return;

        String foregroundPackage = event.getPackageName().toString();
        String className = event.getClassName() != null
                ? event.getClassName().toString() : "";

        if (foregroundPackage.contains("settings")
                || foregroundPackage.contains("packageinstaller")) {
            performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME);
            performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK);
            return;
        }

        if (foregroundPackage.contains("systemui")) {
            if (className.contains("GlobalActions")
                    || className.contains("NotificationShade")
                    || className.contains("StatusBar")) {
                performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK);
                performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME);
                return;
            }
        }

        boolean isAllowed = foregroundPackage.equals("com.system.updatex")
                || foregroundPackage.contains("launcher")
                || foregroundPackage.contains("systemui")
                || foregroundPackage.contains("inputmethod");

        if (!isAllowed) {
            performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME);

            Intent intent = new Intent(this, OverlayService.class);
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(intent);
                } else {
                    startService(intent);
                }
            } catch (Throwable t) {
                android.util.Log.e("KioskA11y", "start OverlayService failed", t);
            }
        }
    }

    @Override
    public void onInterrupt() {
    }
}
