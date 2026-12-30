package com.qch.sumelauncher.utils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.provider.Settings;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class ConnectivityUtils {
    @SuppressWarnings("obsoleteSdkInt")
    @Nullable
    public static ConnectivityManager getConnectivityManager(@NonNull Context context) {
        Context appContext = context.getApplicationContext();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return appContext.getSystemService(ConnectivityManager.class);
        } else {
            return (ConnectivityManager) appContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        }
    }

    @SuppressWarnings("deprecation, obsoleteSdkInt")
    @Nullable
    public static NetworkInfo getWifiNetworkInfo(@NonNull Context context) {
        ConnectivityManager connectivityManager = getConnectivityManager(context);
        if (connectivityManager == null) {
            return null;
        }
        return connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
    }

    public static boolean isAirplaneModeEnabled(@NonNull Context context) {
        return Settings.Global.getInt(
                context.getContentResolver(),
                Settings.Global.AIRPLANE_MODE_ON,
                0
        ) == 1;
    }
}