package com.qch.sumelauncher.data.repository.app;

import androidx.annotation.Nullable;

import com.qch.sumelauncher.data.model.event.PackageEvent;
import com.qch.sumelauncher.data.model.launcher.ActivityModel;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class AppListSnapshot {
    public final List<ActivityModel> list;
    public final PackageEvent lastEvent;

    public AppListSnapshot() {
        this(Collections.emptyList(), PackageEvent.FullRefresh.INSTANCE);
    }

    public AppListSnapshot(List<ActivityModel> list, PackageEvent lastEvent) {
        this.list = list;
        this.lastEvent = lastEvent;
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof AppListSnapshot)) {
            return false;
        }

        AppListSnapshot that = (AppListSnapshot) obj;
        return Objects.equals(list, that.list)
                && Objects.equals(lastEvent, that.lastEvent);
    }

    @Override
    public int hashCode() {
        return Objects.hash(list, lastEvent);
    }
}