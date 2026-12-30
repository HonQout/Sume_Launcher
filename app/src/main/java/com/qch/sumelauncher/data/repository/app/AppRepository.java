package com.qch.sumelauncher.data.repository.app;

import android.content.Context;
import android.content.pm.LauncherApps;
import android.os.Build;
import android.os.Process;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.qch.sumelauncher.data.model.launcher.ActivityModel;
import com.qch.sumelauncher.data.repository.locale.LocaleChangeDataSource;
import com.qch.sumelauncher.utils.ListWrapper;
import com.qch.sumelauncher.utils.SetWrapper;

import java.text.Collator;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.Schedulers;

@Singleton
public class AppRepository {
    private static final String TAG = "AppRepository";

    private final Context appContext;
    private final LocaleChangeDataSource localeChangeDataSource;
    private final AppDataSource fallbackSource;

    private volatile AppDataSource primarySource;
    private volatile boolean primaryInitialized = false;

    @Inject
    public AppRepository(@ApplicationContext Context context,
                         LocaleChangeDataSource localeChangeDataSource) {
        this.appContext = context;
        this.localeChangeDataSource = localeChangeDataSource;
        this.fallbackSource = new PackageManagerDataSource(appContext);
    }

    private synchronized AppDataSource activeSource() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (!primaryInitialized) {
                primaryInitialized = true;
                try {
                    LauncherApps launcherApps = getLauncherAppsService(appContext);
                    if (launcherApps != null) {
                        launcherApps.getActivityList(null, Process.myUserHandle());
                        primarySource = new LauncherAppsDataSource(appContext, launcherApps);
                    } else {
                        Log.w(TAG, "LauncherApps service is null. Falling back to PackageManager.");
                    }
                } catch (Exception e) {
                    Log.w(TAG, "LauncherApps is unavailable. Falling back to PackageManager.", e);
                    primarySource = null;
                }
            }
        }
        return primarySource != null ? primarySource : fallbackSource;
    }

    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    @SuppressWarnings("ObsoleteSdkInt")
    private static LauncherApps getLauncherAppsService(@NonNull Context context) {
        Context appContext = context.getApplicationContext();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return appContext.getSystemService(LauncherApps.class);
        } else {
            return (LauncherApps) appContext.getSystemService(Context.LAUNCHER_APPS_SERVICE);
        }
    }

    private List<ActivityModel> getActivityModelList(@Nullable String packageName) {
        try {
            return activeSource().getActivityModelList(packageName);
        } catch (Exception e) {
            Log.e(TAG, "Failed to get list of ActivityModel of package " + packageName, e);
            return Collections.emptyList();
        }
    }

    private List<ActivityModel> sortActivityModelList(List<ActivityModel> list) {
        Collator collator = Collator.getInstance();
        return ListWrapper.fromList(list)
                .sortedWith((o1, o2) -> collator.compare(
                        o1.getLabel().toLowerCase(),
                        o2.getLabel().toLowerCase()
                ))
                .toList();
    }

    public Observable<AppListSnapshot> observeAppListSnapshot() {
        Observable<PackageEvent> packageFlow = activeSource()
                .observePackageEvents()
                .onErrorResumeNext(throwable -> {
                    Log.w(TAG, "Primary event stream failed, switching to fallback.", throwable);
                    return fallbackSource.observePackageEvents();
                });
        Observable<PackageEvent> localeFlow = localeChangeDataSource
                .observeLocaleChangedEvents()
                .map(ignored -> PackageEvent.FullRefresh.INSTANCE);
        return Observable.merge(packageFlow, localeFlow)
                .debounce(150, TimeUnit.MILLISECONDS)
                .scan(new AppListSnapshot(), (current, packageEvent) -> {
                    List<ActivityModel> updatedList;
                    if (packageEvent instanceof PackageEvent.FullRefresh) {
                        updatedList = sortActivityModelList(getActivityModelList(null));
                    } else if (packageEvent instanceof PackageEvent.PackageAdded) {
                        String packageName = ((PackageEvent.PackageAdded) packageEvent).packageName;
                        List<ActivityModel> toAdd = getActivityModelList(packageName);
                        List<ActivityModel> merged = ListWrapper.fromList(current.list)
                                .filterNot(activityModel -> Objects.equals(
                                        activityModel.getPackageName(),
                                        ((PackageEvent.PackageAdded) packageEvent).packageName)
                                )
                                .plus(toAdd)
                                .toList();
                        updatedList = sortActivityModelList(merged);
                    } else if (packageEvent instanceof PackageEvent.PackageRemoved) {
                        updatedList = ListWrapper.fromList(current.list)
                                .filterNot(activityModel -> Objects.equals(
                                        activityModel.getPackageName(),
                                        ((PackageEvent.PackageRemoved) packageEvent).packageName
                                ))
                                .toList();
                    } else if (packageEvent instanceof PackageEvent.PackageChanged) {
                        String packageName = ((PackageEvent.PackageChanged) packageEvent).packageName;
                        List<ActivityModel> toAdd = getActivityModelList(packageName);
                        List<ActivityModel> merged = ListWrapper.fromList(current.list)
                                .filterNot(activityModel -> Objects.equals(
                                        activityModel.getPackageName(),
                                        ((PackageEvent.PackageChanged) packageEvent).packageName)
                                )
                                .plus(toAdd)
                                .toList();
                        updatedList = sortActivityModelList(merged);
                    } else if (packageEvent instanceof PackageEvent.PackagesSuspended) {
                        Set<String> toRemove = ListWrapper
                                .fromList(((PackageEvent.PackagesSuspended) packageEvent).packageNames)
                                .filterNotNull()
                                .toSet();
                        updatedList = ListWrapper.fromList(current.list)
                                .filterNot(activityModel ->
                                        toRemove.contains(activityModel.getPackageName()))
                                .toList();
                    } else if (packageEvent instanceof PackageEvent.PackagesUnsuspended) {
                        Set<String> toRemove = ListWrapper
                                .fromList(((PackageEvent.PackagesUnsuspended) packageEvent).packageNames)
                                .filterNotNull()
                                .toSet();
                        List<ActivityModel> kept = ListWrapper.fromList(current.list)
                                .filterNot(activityModel ->
                                        toRemove.contains(activityModel.getPackageName())
                                )
                                .toList();
                        List<ActivityModel> added = SetWrapper.fromSet(toRemove)
                                .flatMap(this::getActivityModelList)
                                .toList();
                        List<ActivityModel> result = ListWrapper.fromList(kept)
                                .plus(added)
                                .toList();
                        updatedList = sortActivityModelList(result);
                    } else if (packageEvent instanceof PackageEvent.PackagesUnavailable) {
                        Set<String> toRemove = ListWrapper
                                .fromList(((PackageEvent.PackagesUnavailable) packageEvent).packageNames)
                                .filterNotNull()
                                .toSet();
                        updatedList = ListWrapper.fromList(current.list)
                                .filterNot(activityModel ->
                                        toRemove.contains(activityModel.getPackageName()))
                                .toList();
                    } else if (packageEvent instanceof PackageEvent.PackagesAvailable) {
                        Set<String> toRemove = ListWrapper
                                .fromList(((PackageEvent.PackagesAvailable) packageEvent).packageNames)
                                .filterNotNull()
                                .toSet();
                        List<ActivityModel> kept = ListWrapper.fromList(current.list)
                                .filterNot(activityModel ->
                                        toRemove.contains(activityModel.getPackageName())
                                )
                                .toList();
                        List<ActivityModel> added = SetWrapper.fromSet(toRemove)
                                .flatMap(this::getActivityModelList)
                                .toList();
                        List<ActivityModel> result = ListWrapper.fromList(kept)
                                .plus(added)
                                .toList();
                        updatedList = sortActivityModelList(result);
                    } else {
                        updatedList = current.list;
                    }
                    return new AppListSnapshot(updatedList, packageEvent);
                })
                .distinctUntilChanged()
                .subscribeOn(Schedulers.io());
    }
}