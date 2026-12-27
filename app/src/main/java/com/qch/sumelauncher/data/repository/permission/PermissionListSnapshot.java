package com.qch.sumelauncher.data.repository.permission;

import androidx.annotation.Nullable;

import com.qch.sumelauncher.data.model.permission.PermissionModel;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class PermissionListSnapshot {
    public final List<PermissionModel> list;

    public PermissionListSnapshot() {
        this(Collections.emptyList());
    }

    public PermissionListSnapshot(List<PermissionModel> list) {
        this.list = list;
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof PermissionListSnapshot)) {
            return false;
        }

        PermissionListSnapshot that = (PermissionListSnapshot) obj;
        return Objects.equals(list, that.list);
    }

    @Override
    public int hashCode() {
        return Objects.hash(list);
    }
}