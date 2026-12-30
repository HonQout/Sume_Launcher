package com.qch.sumelauncher.data.repository.wifi;

import android.content.Context;
import android.net.ConnectivityManager;
import android.os.Build;
import android.util.Log;

import com.qch.sumelauncher.utils.ConnectivityUtils;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.Schedulers;

@Singleton
public class WifiRepository {
    private static final String TAG = "WifiRepository";

    private final Context appContext;
    private final WifiDataSource fallbackSource;

    private volatile WifiDataSource primarySource;
    private volatile boolean primaryInitialized = false;

    @Inject
    public WifiRepository(@ApplicationContext Context appContext) {
        this.appContext = appContext;
        this.fallbackSource = new WifiDataSourceApi19(appContext);
    }

    private synchronized WifiDataSource activeSource() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (!primaryInitialized) {
                primaryInitialized = true;
                try {
                    ConnectivityManager connectivityManager = ConnectivityUtils.getConnectivityManager(appContext);
                    if (connectivityManager != null) {
                        primarySource = new WifiDataSourceApi21(appContext, connectivityManager);
                    } else {
                        Log.w(TAG, "ConnectivityManager service is null. Falling back to BroadcastReceiver.");
                    }

                } catch (Exception e) {
                    Log.w(TAG, "ConnectivityManager is unavailable. Falling back to BroadcastReceiver.", e);
                    primarySource = null;
                }
            }
        }
        return primarySource != null ? primarySource : fallbackSource;
    }

    public Observable<WifiSnapshot> observeWifiSnapshot() {
        Observable<WifiEvent> wifiFlow = activeSource()
                .observeWifiEvents()
                .onErrorResumeNext(throwable -> {
                    Log.w(TAG, "Primary event stream failed, switching to fallback.", throwable);
                    return fallbackSource.observeWifiEvents();
                });
        return wifiFlow
                .scan(
                        new WifiSnapshot(),
                        (wifiSnapshot, wifiEvent) -> new WifiSnapshot(wifiEvent)
                )
                .distinctUntilChanged()
                .subscribeOn(Schedulers.io());
    }
}