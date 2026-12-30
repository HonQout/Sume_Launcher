package com.qch.sumelauncher.utils;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;

public class BatteryUtils {
    public enum PluggedType {
        UNKNOWN,
        AC,
        DOCK,
        USB,
        WIRELESS
    }

    public static class PowerStatus {
        public int level = -1;
        public int scale = -1;
        public int percentage = -1;
        public boolean isCharging = false;
        public PluggedType pluggedType = PluggedType.UNKNOWN;

        public PowerStatus(Intent batteryStatus) {
            if (batteryStatus == null) {
                return;
            }
            // Initialize battery percentage
            level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            percentage = (int) (level * 100 / (float) scale);
            // Initialize battery status
            int status = batteryStatus.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING
                    || status == BatteryManager.BATTERY_STATUS_FULL;
            // Initialize plug type
            int plugged = batteryStatus.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1);
            pluggedType = getPluggedType(plugged);
        }
    }

    public static Intent getBatteryChangedIntent(Context context) {
        IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        return context.registerReceiver(null, filter);
    }

    public static PluggedType getPluggedType(int plugged) {
        switch (plugged) {
            case BatteryManager.BATTERY_PLUGGED_AC: {
                return PluggedType.AC;
            }
            case BatteryManager.BATTERY_PLUGGED_DOCK: {
                return PluggedType.DOCK;
            }
            case BatteryManager.BATTERY_PLUGGED_USB: {
                return PluggedType.USB;
            }
            case BatteryManager.BATTERY_PLUGGED_WIRELESS: {
                return PluggedType.WIRELESS;
            }
            default: {
                return PluggedType.UNKNOWN;
            }
        }
    }
}