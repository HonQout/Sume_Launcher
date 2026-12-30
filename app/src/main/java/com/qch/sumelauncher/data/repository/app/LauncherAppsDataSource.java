package com.qch.sumelauncher.data.repository.app;

import android.content.Context;
import android.content.pm.LauncherActivityInfo;
import android.content.pm.LauncherApps;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.UserHandle;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.qch.sumelauncher.data.model.launcher.ActivityModel;
import com.qch.sumelauncher.utils.ArrayUtils;
import com.qch.sumelauncher.utils.ListWrapper;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import io.reactivex.rxjava3.core.Observable;

@RequiresApi(Build.VERSION_CODES.LOLLIPOP)
public class LauncherAppsDataSource implements AppDataSource {
    private final Context appContext;
    private final LauncherApps launcherApps;
    private final UserHandle userHandle;

    public LauncherAppsDataSource(@NonNull Context context, LauncherApps launcherApps) {
        this.appContext = context.getApplicationContext();
        this.launcherApps = launcherApps;
        this.userHandle = Process.myUserHandle();
    }

    @Override
    public List<ActivityModel> getActivityModelList(@Nullable String packageName) {
        List<LauncherActivityInfo> list = launcherApps.getActivityList(packageName, userHandle);
        return ListWrapper.fromList(list)
                .mapNotNull(launcherActivityInfo -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        return ActivityModel.fromActivityInfo(
                                appContext,
                                launcherActivityInfo.getActivityInfo()
                        );
                    } else {
                        return ActivityModel.fromComponents(
                                appContext,
                                launcherActivityInfo.getComponentName().getPackageName(),
                                launcherActivityInfo.getComponentName().getClassName()
                        );
                    }
                })
                .distinctBy(ActivityModel::getKey)
                .toList();
    }

    @Override
    public Observable<PackageEvent> observePackageEvents() {
        return Observable.create(emitter -> {
            emitter.onNext(PackageEvent.FullRefresh.INSTANCE);

            LauncherApps.Callback callback = new LauncherApps.Callback() {
                @Override
                public void onPackageAdded(String packageName, UserHandle user) {
                    if (Objects.equals(user, userHandle) && !TextUtils.isEmpty(packageName)) {
                        emitter.onNext(new PackageEvent.PackageAdded(packageName));
                    }
                }

                @Override
                public void onPackageChanged(String packageName, UserHandle user) {
                    if (Objects.equals(user, userHandle) && !TextUtils.isEmpty(packageName)) {
                        emitter.onNext(new PackageEvent.PackageChanged(packageName));
                    }
                }

                @Override
                public void onPackageRemoved(String packageName, UserHandle user) {
                    if (Objects.equals(user, userHandle) && !TextUtils.isEmpty(packageName)) {
                        emitter.onNext(new PackageEvent.PackageRemoved(packageName));
                    }
                }

                @Override
                public void onPackagesAvailable(String[] packageNames, UserHandle user, boolean replacing) {
                    if (Objects.equals(user, userHandle) && !ArrayUtils.isNullOrEmpty(packageNames)) {
                        emitter.onNext(new PackageEvent.PackagesAvailable(Arrays.asList(packageNames)));
                    }
                }

                @Override
                public void onPackagesUnavailable(String[] packageNames, UserHandle user, boolean replacing) {
                    if (Objects.equals(user, userHandle) && !ArrayUtils.isNullOrEmpty(packageNames)) {
                        emitter.onNext(new PackageEvent.PackagesUnavailable(Arrays.asList(packageNames)));
                    }
                }

                @Override
                public void onPackagesSuspended(String[] packageNames, UserHandle user) {
                    if (Objects.equals(user, userHandle) && !ArrayUtils.isNullOrEmpty(packageNames)) {
                        emitter.onNext(new PackageEvent.PackagesSuspended(Arrays.asList(packageNames)));
                    }
                }

                @Override
                public void onPackagesUnsuspended(String[] packageNames, UserHandle user) {
                    if (Objects.equals(user, userHandle) && !ArrayUtils.isNullOrEmpty(packageNames)) {
                        emitter.onNext(new PackageEvent.PackagesUnsuspended(Arrays.asList(packageNames)));
                    }
                }
            };
            Handler mainHandler = new Handler(Looper.getMainLooper());
            launcherApps.registerCallback(callback, mainHandler);

            emitter.setCancellable(() -> {
                try {
                    launcherApps.unregisterCallback(callback);
                } catch (Exception ignored) {

                }
            });
        });
    }
}