package com.qch.sumelauncher.data.model.permission;

import android.content.Context;
import android.content.pm.PermissionInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.qch.sumelauncher.utils.ApplicationUtils;

public class PermissionModel {
    private final String name;
    private final String label;
    @Nullable
    private final String description;

    public PermissionModel(String name, String label, @Nullable String description) {
        this.name = name;
        this.label = label;
        this.description = description;
    }

    public static PermissionModel fromPermissionInfo(@NonNull Context context,
                                                     PermissionInfo permissionInfo) {

        String name = permissionInfo.name;
        String label = ApplicationUtils.getPermissionLabel(context, permissionInfo);
        String description = ApplicationUtils.getPermissionDescription(context, permissionInfo);
        return new PermissionModel(name, label, description);
    }


    public String getName() {
        return name;
    }

    public String getLabel() {
        return label;
    }

    @Nullable
    public String getDescription() {
        return description;
    }
}