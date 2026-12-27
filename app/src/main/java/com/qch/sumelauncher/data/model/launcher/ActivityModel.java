package com.qch.sumelauncher.data.model.launcher;

import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.ShortcutInfo;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.qch.sumelauncher.utils.ApplicationUtils;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

public class ActivityModel implements Serializable {
    private final String packageName;
    private final String activityName;
    private final String label;
    @DrawableRes
    private final int iconRes;
    private final List<ShortcutInfo> shortcutInfoList;

    public ActivityModel(String packageName,
                         String activityName,
                         String label,
                         int iconRes,
                         List<ShortcutInfo> shortcutInfoList) {
        this.packageName = packageName;
        this.activityName = activityName;
        this.label = label;
        this.iconRes = iconRes;
        this.shortcutInfoList = shortcutInfoList;
    }

    private static final ActivityModel EMPTY_INSTANCE = new ActivityModel(
            "",
            "",
            "",
            0,
            Collections.emptyList()
    );

    public static ActivityModel emptyInstance() {
        return EMPTY_INSTANCE;
    }

    public ActivityModel(@NonNull Context context, String packageName, String activityName) {
        this.packageName = packageName;
        this.activityName = activityName;
        ActivityInfo activityInfo = ApplicationUtils.getActivityInfo(context, packageName, activityName);
        this.label = ApplicationUtils.getActivityLabel(context, activityInfo);
        this.iconRes = ApplicationUtils.getActivityIconId(activityInfo);
        this.shortcutInfoList = ApplicationUtils.getShortcuts(context, packageName);
    }

    @NonNull
    public static ActivityModel fromComponents(@NonNull Context context,
                                               String packageName,
                                               String activityName) {
        ActivityInfo activityInfo = ApplicationUtils.getActivityInfo(context, packageName, activityName);
        if (activityInfo == null) {
            return EMPTY_INSTANCE;
        } else {
            return fromActivityInfo(context, activityInfo);
        }
    }

    @Nullable
    public static ActivityModel fromComponentsOrNull(@NonNull Context context,
                                                     String packageName,
                                                     String activityName) {
        ActivityInfo activityInfo = ApplicationUtils.getActivityInfo(context, packageName, activityName);
        if (activityInfo == null) {
            return null;
        } else {
            return fromActivityInfo(context, activityInfo);
        }
    }

    @NonNull
    public static ActivityModel fromActivityInfo(@NonNull Context context,
                                                 @NonNull ActivityInfo activityInfo) {
        String packageName = activityInfo.packageName;
        String activityName = activityInfo.name;
        String label = ApplicationUtils.getActivityLabel(context, activityInfo);
        if (label == null) {
            label = "";
        }
        int iconRes = ApplicationUtils.getActivityIconId(activityInfo);
        List<ShortcutInfo> shortcutInfoList = ApplicationUtils.getShortcuts(context, packageName);
        return new ActivityModel(
                packageName,
                activityName,
                label,
                iconRes,
                shortcutInfoList
        );
    }

    public String getPackageName() {
        return packageName;
    }

    public String getActivityName() {
        return activityName;
    }

    public String getKey() {
        return packageName + ":" + activityName;
    }

    public String getLabel() {
        return label;
    }

    @DrawableRes
    public int getIconRes() {
        return iconRes;
    }

    public List<ShortcutInfo> getShortcutList() {
        return shortcutInfoList;
    }
}