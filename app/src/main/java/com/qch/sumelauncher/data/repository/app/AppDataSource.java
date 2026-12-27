package com.qch.sumelauncher.data.repository.app;

import androidx.annotation.Nullable;

import com.qch.sumelauncher.data.model.event.PackageEvent;
import com.qch.sumelauncher.data.model.launcher.ActivityModel;

import java.util.List;

import io.reactivex.rxjava3.core.Observable;

public interface AppDataSource {
    List<ActivityModel> getActivityModelList(@Nullable String packageName);

    Observable<PackageEvent> observePackageEvents();
}