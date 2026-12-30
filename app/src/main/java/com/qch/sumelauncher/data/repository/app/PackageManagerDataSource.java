package com.qch.sumelauncher.data.repository.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.qch.sumelauncher.data.model.launcher.ActivityModel;
import com.qch.sumelauncher.utils.ArrayUtils;
import com.qch.sumelauncher.utils.ListWrapper;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import io.reactivex.rxjava3.core.Observable;

public class PackageManagerDataSource implements AppDataSource {
    private final Context appContext;

    public PackageManagerDataSource(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
    }

    @Override
    public List<ActivityModel> getActivityModelList(@Nullable String packageName) {
        PackageManager pm = appContext.getPackageManager();
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        if (!TextUtils.isEmpty(packageName)) {
            intent.setPackage(packageName);
        }
        List<ResolveInfo> resolveInfos;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            resolveInfos = pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL));
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            resolveInfos = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL);
        } else {
            resolveInfos = pm.queryIntentActivities(intent, 0);
        }
        return ListWrapper.fromList(resolveInfos)
                .mapNotNull(resolveInfo -> {
                    ActivityInfo activityInfo = resolveInfo.activityInfo;
                    if (activityInfo == null) {
                        return null;
                    }
                    return ActivityModel.fromActivityInfo(appContext, activityInfo);
                })
                .distinctBy(activityModel -> activityModel.getKey())
                .toList();
    }

    @Override
    public Observable<PackageEvent> observePackageEvents() {
        return Observable.create(emitter -> {
            emitter.onNext(PackageEvent.FullRefresh.INSTANCE);

            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (intent == null) {
                        return;
                    }
                    String action = intent.getAction();
                    if (action == null) {
                        return;
                    }
                    String packageName = null;
                    Uri data = intent.getData();
                    if (data != null) {
                        packageName = data.getSchemeSpecificPart();
                    }

                    switch (action) {
                        case Intent.ACTION_PACKAGE_ADDED: {
                            boolean replacing = intent.getBooleanExtra(Intent.EXTRA_REPLACING, false);
                            if (!replacing && !TextUtils.isEmpty(packageName)) {
                                emitter.onNext(new PackageEvent.PackageAdded(packageName));
                            }
                            break;
                        }

                        case Intent.ACTION_PACKAGE_REMOVED: {
                            boolean replacing = intent.getBooleanExtra(Intent.EXTRA_REPLACING, false);
                            if (!replacing && !TextUtils.isEmpty(packageName)) {
                                emitter.onNext(new PackageEvent.PackageRemoved(packageName));
                            }
                            break;
                        }

                        case Intent.ACTION_PACKAGE_REPLACED: {
                            if (!TextUtils.isEmpty(packageName)) {
                                emitter.onNext(new PackageEvent.PackageChanged(packageName));
                            }
                            break;
                        }


                        case Intent.ACTION_EXTERNAL_APPLICATIONS_UNAVAILABLE: {
                            String[] packageNames = intent.getStringArrayExtra(Intent.EXTRA_CHANGED_PACKAGE_LIST);
                            if (!ArrayUtils.isNullOrEmpty(packageNames)) {
                                emitter.onNext(new PackageEvent.PackagesUnavailable(Arrays.asList(packageNames)));
                            }
                            break;
                        }

                        case Intent.ACTION_EXTERNAL_APPLICATIONS_AVAILABLE: {
                            String[] packageNames = intent.getStringArrayExtra(Intent.EXTRA_CHANGED_PACKAGE_LIST);
                            if (!ArrayUtils.isNullOrEmpty(packageNames)) {
                                emitter.onNext(new PackageEvent.PackagesAvailable(Arrays.asList(packageNames)));
                            }
                            break;
                        }

                        default: {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                if (Objects.equals(action, Intent.ACTION_PACKAGES_SUSPENDED)) {
                                    String[] packageNames = intent.getStringArrayExtra(Intent.EXTRA_CHANGED_PACKAGE_LIST);
                                    if (!ArrayUtils.isNullOrEmpty(packageNames)) {
                                        emitter.onNext(new PackageEvent.PackagesSuspended(Arrays.asList(packageNames)));
                                    }
                                } else if (Objects.equals(action, Intent.ACTION_PACKAGES_UNSUSPENDED)) {
                                    String[] packageNames = intent.getStringArrayExtra(Intent.EXTRA_CHANGED_PACKAGE_LIST);
                                    if (!ArrayUtils.isNullOrEmpty(packageNames)) {
                                        emitter.onNext(new PackageEvent.PackagesUnsuspended(Arrays.asList(packageNames)));
                                    }
                                }
                            }
                            break;
                        }
                    }
                }
            };

            IntentFilter packageIntentFilter = new IntentFilter();
            packageIntentFilter.addAction(Intent.ACTION_PACKAGE_ADDED);
            packageIntentFilter.addAction(Intent.ACTION_PACKAGE_REMOVED);
            packageIntentFilter.addAction(Intent.ACTION_PACKAGE_REPLACED);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                packageIntentFilter.addAction(Intent.ACTION_PACKAGES_SUSPENDED);
                packageIntentFilter.addAction(Intent.ACTION_PACKAGES_UNSUSPENDED);
            }

            IntentFilter storageIntentFilter = new IntentFilter();
            storageIntentFilter.addAction(Intent.ACTION_EXTERNAL_APPLICATIONS_UNAVAILABLE);
            storageIntentFilter.addAction(Intent.ACTION_EXTERNAL_APPLICATIONS_AVAILABLE);

            ContextCompat.registerReceiver(
                    appContext,
                    receiver,
                    packageIntentFilter,
                    ContextCompat.RECEIVER_NOT_EXPORTED
            );

            ContextCompat.registerReceiver(
                    appContext,
                    receiver,
                    storageIntentFilter,
                    ContextCompat.RECEIVER_NOT_EXPORTED
            );

            emitter.setCancellable(() -> {
                try {
                    appContext.unregisterReceiver(receiver);
                } catch (Exception ignored) {

                }
            });
        });
    }
}