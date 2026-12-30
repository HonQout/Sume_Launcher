package com.qch.sumelauncher.utils;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class UIUtils {
    /**
     * Set the view to fit system windows.
     * <p>
     * This method only takes effect on devices with API 21 or above.
     */
    @SuppressWarnings("obsoleteSdkInt")
    public static void setViewFitsSystemWindows(@NonNull View rootView) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            return;
        }
        ViewCompat.setOnApplyWindowInsetsListener(rootView, ((v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return windowInsets;
        }));
    }

    public static void handleStatusBarVisibility(@NonNull Window window, boolean visible) {
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, window.getDecorView());
        if (visible) {
            controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_DEFAULT);
            controller.show(WindowInsetsCompat.Type.statusBars());
        } else {
            controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            controller.hide(WindowInsetsCompat.Type.statusBars());
        }
    }

    @SuppressWarnings("deprecation,obsoleteSdkInt")
    public static void handleNavigationBarVisibility(@NonNull Window window, boolean visible) {
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, window.getDecorView());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (visible) {
                controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_DEFAULT);
                controller.show(WindowInsetsCompat.Type.navigationBars());
            } else {
                controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                controller.hide(WindowInsetsCompat.Type.navigationBars());
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            View decorView = window.getDecorView();
            int visibility = decorView.getSystemUiVisibility();
            int navigationMask = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
            if (visible) {
                visibility &= ~navigationMask;
            } else {
                visibility |= navigationMask;
            }
            decorView.setSystemUiVisibility(visibility);
        }
    }

    @SuppressWarnings("deprecation")
    public static void handleSystemBarVisibility(@NonNull Window window, boolean visible) {
        if (!visible) {
            window.setFlags(
                    WindowManager.LayoutParams.FLAG_FULLSCREEN,
                    WindowManager.LayoutParams.FLAG_FULLSCREEN
            );
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }
    }

    public static void forceHandleStatusBarVisibility(@NonNull Window window, boolean visible) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            handleStatusBarVisibility(window, visible);
        } else {
            handleSystemBarVisibility(window, visible);
        }
    }

    public static void forceHandleNavigationBarVisibility(@NonNull Window window, boolean visible) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            handleNavigationBarVisibility(window, visible);
        } else {
            handleSystemBarVisibility(window, visible);
        }
    }

    public static void setLightNavigationBars(@NonNull Window window) {
        final WindowInsetsControllerCompat windowInsetsController
                = WindowCompat.getInsetsController(window, window.getDecorView());
        windowInsetsController.setAppearanceLightNavigationBars(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.setNavigationBarContrastEnforced(true);
        }
    }

    public static void showSystemWallpaper(@NonNull Window window) {
        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
    }
}