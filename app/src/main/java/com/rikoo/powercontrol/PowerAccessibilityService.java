package com.rikoo.powercontrol;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

public class PowerAccessibilityService extends AccessibilityService {
    public static final int ACTION_POWER_MENU = 1;
    public static final int ACTION_REBOOT = 2;
    private static PowerAccessibilityService instance;

    public static PowerAccessibilityService getInstance() { return instance; }

    @Override public void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }

    @Override public void onInterrupt() { }

    public void doAction(int action) {
        if (action == ACTION_POWER_MENU) {
            performGlobalAction(GLOBAL_ACTION_POWER_DIALOG);
        } else if (action == ACTION_REBOOT) {
            // Available from Android 7.0 (API 24). App minSdk is 26.
            performGlobalAction(GLOBAL_ACTION_REBOOT);
        }
    }

    @Override public void onDestroy() {
        instance = null;
        super.onDestroy();
    }
}
