package com.qch.sumelauncher.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.LauncherApps;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PermissionInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.ShortcutInfo;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Process;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.qch.sumelauncher.data.model.launcher.ActivityModel;
import com.qch.sumelauncher.data.model.permission.SortedPermissions;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ApplicationUtils {
    private static final String TAG = "ApplicationUtils";

    public enum ApplicationType {
        /**
         * Unknown application type.
         */
        UNKNOWN,
        /**
         * System application.
         */
        SYSTEM,
        /**
         * Updated system application.
         */
        UPDATED_SYSTEM,
        /**
         * User application.
         */
        USER
    }

    @Nullable
    public static PackageInfo getPackageInfo(@NonNull Context context,
                                             String packageName,
                                             int flags) {
        if (TextUtils.isEmpty(packageName)) {
            Log.e(TAG, "Cannot get packageInfo. The given packageName is null or empty.");
            return null;
        }
        PackageManager pm = context.getApplicationContext().getPackageManager();
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                return pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(flags));
            } else {
                return pm.getPackageInfo(packageName, flags);
            }
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "Failed to get packageInfo. Package " + packageName + " doesn't exist.", e);
            return null;
        }
    }

    @Nullable
    public static PackageInfo getPackageInfo(@NonNull Context context,
                                             String packageName,
                                             long flags) {
        if (TextUtils.isEmpty(packageName)) {
            Log.e(TAG, "Cannot get packageInfo. The given packageName is null or empty.");
            return null;
        }
        PackageManager pm = context.getApplicationContext().getPackageManager();
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                return pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(flags));
            } else {
                return pm.getPackageInfo(packageName, Math.toIntExact(flags));
            }
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "Failed to get packageInfo. Package " + packageName + " doesn't exist.", e);
            return null;
        }
    }

    @Nullable
    public static PackageInfo getPackageInfo(@NonNull Context context,
                                             String packageName) {
        return getPackageInfo(context, packageName, 0);
    }

    @Nullable
    public static ApplicationInfo getApplicationInfo(@NonNull Context context,
                                                     String packageName,
                                                     long flags) {
        if (TextUtils.isEmpty(packageName)) {
            Log.e(TAG, "Cannot get applicationInfo. The given packageName is null or empty.");
            return null;
        }
        PackageManager pm = context.getApplicationContext().getPackageManager();
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                return pm.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(flags));
            } else {
                return pm.getApplicationInfo(packageName, Math.toIntExact(flags));
            }
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "Cannot get applicationInfo. Package " + packageName + " doesn't exist.", e);
            return null;
        }
    }

    @Nullable
    public static ApplicationInfo getApplicationInfo(@NonNull Context context, String packageName) {
        return getApplicationInfo(context, packageName, 0);
    }

    @NonNull
    public static Drawable getApplicationIcon(@NonNull Context context, String packageName) {
        PackageManager pm = context.getApplicationContext().getPackageManager();
        if (TextUtils.isEmpty(packageName)) {
            Log.e(TAG, "Cannot get application icon. The given packageName is null or empty.");
            return pm.getDefaultActivityIcon();
        }
        try {
            return pm.getApplicationIcon(packageName);
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "Failed to get application icon. Package " + packageName + " doesn't exist.", e);
            return pm.getDefaultActivityIcon();
        }
    }

    @DrawableRes
    public static int getApplicationIconId(@NonNull Context context, String packageName) {
        ApplicationInfo applicationInfo = getApplicationInfo(context, packageName);
        if (applicationInfo == null) {
            return 0;
        }
        return applicationInfo.icon;
    }

    /**
     * Get the label of the application corresponding to the given {@code packageName}.
     */
    @Nullable
    public static String getApplicationLabel(@NonNull Context context, String packageName) {
        ApplicationInfo applicationInfo = getApplicationInfo(context, packageName);
        if (applicationInfo == null) {
            return null;
        }
        PackageManager pm = context.getApplicationContext().getPackageManager();
        return applicationInfo.loadLabel(pm).toString();
    }

    @Nullable
    public static String getVersionName(Context context, String packageName) {
        PackageInfo packageInfo = getPackageInfo(context, packageName);
        return packageInfo == null ? null : packageInfo.versionName;
    }

    public static ApplicationType getApplicationType(@NonNull Context context, String packageName) {
        ApplicationInfo applicationInfo = getApplicationInfo(context, packageName);
        if (applicationInfo != null) {
            int flags = applicationInfo.flags;
            if ((flags & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0) {
                return ApplicationType.UPDATED_SYSTEM;
            } else if ((flags & ApplicationInfo.FLAG_SYSTEM) != 0) {
                return ApplicationType.SYSTEM;
            } else {
                return ApplicationType.USER;
            }
        }
        return ApplicationType.UNKNOWN;
    }

    public static List<ShortcutInfo> getShortcuts(@NonNull Context context, String packageName) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
            LauncherApps launcherApps =
                    (LauncherApps) context.getSystemService(Context.LAUNCHER_APPS_SERVICE);
            if (launcherApps == null) {
                return Collections.emptyList();
            }
            try {
                if (launcherApps.hasShortcutHostPermission()) {
                    LauncherApps.ShortcutQuery query = new LauncherApps.ShortcutQuery();
                    query.setPackage(packageName);
                    query.setQueryFlags(
                            LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC
                                    | LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED
                                    | LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST
                    );
                    return launcherApps.getShortcuts(query, Process.myUserHandle());
                }
            } catch (Exception e) {
                Log.e(TAG, "Failed to get shortcuts of package " + packageName + ".", e);
                return Collections.emptyList();
            }
        }
        return Collections.emptyList();
    }

    /**
     * Launch a shortcut of the specified application. This method takes effects on devices running
     * Android 7.1 (API Level 25) or above.
     *
     * @return {@code true} if and only if the shortcut is successfully launched; {@code false}
     * otherwise.
     */
    public static boolean launchAppShortcut(@NonNull Context context,
                                            String packageName,
                                            String shortcutId) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
            if (TextUtils.isEmpty(packageName)) {
                Log.e(TAG, "Cannot launch shortcut. The given packageName is null or empty.");
                return false;
            }
            if (TextUtils.isEmpty(shortcutId)) {
                Log.e(TAG, "Cannot launch shortcut. The given shortcutId is null or empty.");
                return false;
            }
            LauncherApps launcherApps =
                    (LauncherApps) context.getSystemService(Context.LAUNCHER_APPS_SERVICE);
            if (launcherApps == null) {
                return false;
            }
            try {
                if (launcherApps.hasShortcutHostPermission()) {
                    launcherApps.startShortcut(
                            packageName,
                            shortcutId,
                            null,
                            null,
                            Process.myUserHandle()
                    );
                    return true;
                }
            } catch (Exception e) {
                Log.e(TAG, "Failed to launch shortcut " + shortcutId + " of package "
                        + packageName + ".", e);
                return false;
            }
        }
        return false;
    }

    @Nullable
    public static ActivityInfo getActivityInfo(@NonNull Context context,
                                               String packageName,
                                               String activityName) {
        if (TextUtils.isEmpty(packageName)) {
            Log.e(TAG, "Cannot get activityInfo. The given packageName is empty.");
            return null;
        }
        if (TextUtils.isEmpty(activityName)) {
            Log.e(TAG, "Cannot get activityInfo. The given activityName is empty.");
            return null;
        }
        PackageManager pm = context.getApplicationContext().getPackageManager();
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                return pm.getActivityInfo(
                        new ComponentName(packageName, activityName),
                        PackageManager.ComponentInfoFlags.of(0)
                );
            } else {
                return pm.getActivityInfo(new ComponentName(packageName, activityName), 0);
            }
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "Failed to get activityInfo. Activity " + activityName + " of package "
                    + packageName + " doesn't exist.", e);
        }
        return null;
    }

    @NonNull
    public static Drawable getActivityIcon(@NonNull Context context,
                                           String packageName,
                                           String activityName) {
        PackageManager pm = context.getApplicationContext().getPackageManager();
        if (TextUtils.isEmpty(packageName)) {
            Log.e(TAG, "Cannot get activity icon. The given packageName is empty.");
            return pm.getDefaultActivityIcon();
        }
        if (TextUtils.isEmpty(activityName)) {
            Log.e(TAG, "Cannot get activity icon. The given activityName is empty.");
            return pm.getDefaultActivityIcon();
        }
        try {
            return pm.getActivityIcon(new ComponentName(packageName, activityName));
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "Failed to get activity icon. Activity " + activityName + " of package "
                    + packageName + " doesn't exist.", e);
        }
        return pm.getDefaultActivityIcon();
    }

    /**
     * Get the id of icon of the activity corresponding to the given {@code activityInfo}.
     *
     * @return The id of icon of the activity corresponding to the given {@code activityInfo}, or
     * the id of icon of the application corresponding to the given {@code activityInfo} if the
     * activity doesn't specify an icon. Returns {@code 0} if the given {@code activityInfo} is
     * null.
     */
    @DrawableRes
    public static int getActivityIconId(@Nullable ActivityInfo activityInfo) {
        return activityInfo == null ? 0 : activityInfo.getIconResource();
    }

    /**
     * Get the id of icon of the activity specified by the ActivityInfo of the activity with the
     * given {@code packageName} and {@code activityName}.
     *
     * @return The id of icon of the activity specified by the ActivityInfo of the activity with the
     * given {@code packageName} and {@code activityName}, or {@code 0} if the given
     * {@code packageName} or {@code activityName} is null.
     */
    @DrawableRes
    public static int getActivityIconId(@NonNull Context context,
                                        String packageName,
                                        String activityName) {
        ActivityInfo activityInfo = getActivityInfo(context, packageName, activityName);
        return getActivityIconId(activityInfo);
    }

    @Nullable
    public static String getActivityLabel(@NonNull Context context, ActivityInfo activityInfo) {
        PackageManager pm = context.getApplicationContext().getPackageManager();
        return activityInfo == null ? null : activityInfo.loadLabel(pm).toString();
    }

    @Nullable
    public static ComponentName getLauncherActivity(@NonNull Context context, String packageName) {
        if (TextUtils.isEmpty(packageName)) {
            Log.e(TAG, "Cannot get launcher activity. The given packageName is empty.");
            return null;
        }
        PackageManager pm = context.getApplicationContext().getPackageManager();
        Intent launchIntent = pm.getLaunchIntentForPackage(packageName);
        return launchIntent == null ? null : launchIntent.getComponent();
    }

    /**
     * Get a list of launcher activities.
     *
     * @param packageName Specify which package should these activities belong to. Pass null or
     *                    empty string ("") to get all activities of all installed packages.
     */
    public static List<ResolveInfo> getLauncherActivityList(@NonNull Context context,
                                                            @Nullable String packageName) {
        PackageManager pm = context.getApplicationContext().getPackageManager();
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        if (!TextUtils.isEmpty(packageName)) {
            intent.setPackage(packageName);
        }
        return pm.queryIntentActivities(intent, 0);
    }

    /**
     * Get a list of ActivityModel of all launchable activity of certain application(s).
     *
     * @param packageName Specify which package should these ActivityModels belong to. Pass null
     *                    or empty string ("") to get all ActivityModels of all installed packages.
     */
    @NonNull
    public static List<ActivityModel> getActivityModelList(@NonNull Context context,
                                                           @Nullable String packageName) {
        List<ResolveInfo> launcherActivityList = getLauncherActivityList(context, packageName);
        List<ActivityModel> activityModelList = new ArrayList<>();
        for (ResolveInfo resolveInfo : launcherActivityList) {
            if (resolveInfo == null || resolveInfo.activityInfo == null) {
                continue;
            }
            ActivityModel activityModel = ActivityModel.fromActivityInfo(context, resolveInfo.activityInfo);
            activityModelList.add(activityModel);
        }
        return activityModelList;
    }

    /**
     * Check if the activity specified by the given packageName and activityName exists. In other
     * words, check if there is an application with the given packageName installed, and it has an
     * activity named the given activityName.
     */
    public static boolean hasActivity(@NonNull Context context,
                                      @Nullable String packageName,
                                      @Nullable String activityName) {
        return getActivityInfo(context, packageName, activityName) != null;
    }

    @Nullable
    public static PermissionInfo getPermissionInfo(@NonNull Context context, String permissionName) {
        PackageManager pm = context.getApplicationContext().getPackageManager();
        try {
            return pm.getPermissionInfo(permissionName, 0);
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "Failed to get permission info. Failed to find a permission with the given name.", e);
            return null;
        }
    }

    @Nullable
    public static String getPermissionLabel(@NonNull Context context, PermissionInfo permissionInfo) {
        if (permissionInfo == null) {
            return null;
        }
        PackageManager pm = context.getApplicationContext().getPackageManager();
        return permissionInfo.loadLabel(pm).toString();
    }

    @Nullable
    public static String getPermissionDescription(@NonNull Context context, PermissionInfo permissionInfo) {
        if (permissionInfo == null) {
            return null;
        }
        PackageManager pm = context.getApplicationContext().getPackageManager();
        CharSequence charSequence = permissionInfo.loadDescription(pm);
        return charSequence == null ? null : charSequence.toString();
    }

    /**
     * Get sorted permissions (defined, requested and those don't exist in the system) of the
     * package with the given {@code packageName}.
     */
    public static SortedPermissions getSortedPermissions(@NonNull Context context,
                                                         String packageName) {
        PackageInfo packageInfo = getPackageInfo(context, packageName, PackageManager.GET_PERMISSIONS);
        SortedPermissions sortedPermissions = new SortedPermissions();
        if (packageInfo != null) {
            if (packageInfo.permissions != null) {
                sortedPermissions.permissionDefinedList.addAll(Arrays.asList(packageInfo.permissions));
            }
            if (packageInfo.requestedPermissions != null) {
                for (String permission : packageInfo.requestedPermissions) {
                    PermissionInfo permissionInfo = getPermissionInfo(context, permission);
                    if (permissionInfo == null) {
                        sortedPermissions.permissionNotFoundList.add(permission);
                    } else {
                        sortedPermissions.permissionRequestedList.add(permissionInfo);
                    }
                }
            }
        }
        return sortedPermissions;
    }
}