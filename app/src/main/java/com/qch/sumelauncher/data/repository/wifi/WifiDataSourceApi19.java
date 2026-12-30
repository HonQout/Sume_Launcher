package com.qch.sumelauncher.data.repository.wifi;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.qch.sumelauncher.utils.ConnectivityUtils;
import com.qch.sumelauncher.utils.WifiUtils;

import io.reactivex.rxjava3.core.Observable;

public class WifiDataSourceApi19 implements WifiDataSource {
    private static final String TAG = "WifiDataSourceApi19";
    private final Context appContext;

    public WifiDataSourceApi19(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
    }

    @SuppressWarnings("deprecation")
    @Override
    public Observable<WifiEvent> observeWifiEvents() {
        return Observable
                .<WifiEvent>create(emitter -> {
                    // Initialize
                    boolean isWifiEnabled = WifiUtils.isWifiEnabled(appContext);
                    if (isWifiEnabled) {
                        emitter.onNext(WifiEvent.Enabled.INSTANCE);
                    } else {
                        emitter.onNext(WifiEvent.Disabled.INSTANCE);
                    }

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
                            switch (action) {
                                case WifiManager.NETWORK_STATE_CHANGED_ACTION: {
                                    NetworkInfo networkInfo = intent.getParcelableExtra(WifiManager.EXTRA_NETWORK_INFO);
                                    if (networkInfo != null) {
                                        if (networkInfo.getType() == ConnectivityManager.TYPE_WIFI) {
                                            if (networkInfo.isConnected()) {
                                                emitter.onNext(WifiEvent.Connected.INSTANCE);
                                            } else {
                                                if (WifiUtils.isWifiEnabled(appContext)) {
                                                    emitter.onNext(WifiEvent.Disconnected.INSTANCE);
                                                } else {
                                                    emitter.onNext(WifiEvent.Disabled.INSTANCE);
                                                }
                                            }
                                        }
                                    }
                                    break;
                                }
                                case WifiManager.WIFI_STATE_CHANGED_ACTION: {
                                    int wifiState = intent.getIntExtra(
                                            WifiManager.EXTRA_WIFI_STATE,
                                            WifiManager.WIFI_STATE_UNKNOWN
                                    );
                                    if (wifiState == WifiManager.WIFI_STATE_DISABLED) {
                                        emitter.onNext(WifiEvent.Disabled.INSTANCE);
                                    } else if (wifiState == WifiManager.WIFI_STATE_ENABLED) {
                                        emitter.onNext(WifiEvent.Enabled.INSTANCE);
                                    }
                                    break;
                                }
                                case WifiManager.RSSI_CHANGED_ACTION: {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                        return;
                                    }
                                    int rssi = intent.getIntExtra(WifiManager.EXTRA_NEW_RSSI, -127);
                                    WifiUtils.SignalLevel signalLevel = WifiUtils.getSignalLevelBase(rssi);
                                    emitter.onNext(new WifiEvent.SignalLevelChanged(signalLevel));
                                    break;
                                }
                                case ConnectivityManager.CONNECTIVITY_ACTION: {
                                    NetworkInfo wifiInfo = ConnectivityUtils.getWifiNetworkInfo(appContext);
                                    if (wifiInfo != null) {
                                        if (wifiInfo.isConnected()) {
                                            emitter.onNext(WifiEvent.Connected.INSTANCE);
                                        } else {
                                            if (WifiUtils.isWifiEnabled(appContext)) {
                                                emitter.onNext(WifiEvent.Disconnected.INSTANCE);
                                            } else {
                                                emitter.onNext(WifiEvent.Disabled.INSTANCE);
                                            }
                                        }
                                    }
                                    break;
                                }
                            }
                        }
                    };
                    IntentFilter filter = new IntentFilter();
                    filter.addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION);
                    filter.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION);
                    filter.addAction(WifiManager.RSSI_CHANGED_ACTION);
                    filter.addAction(ConnectivityManager.CONNECTIVITY_ACTION);
                    ContextCompat.registerReceiver(appContext, receiver, filter, ContextCompat.RECEIVER_EXPORTED);

                    emitter.setCancellable(() -> {
                        try {
                            appContext.unregisterReceiver(receiver);
                        } catch (Exception ignored) {

                        }
                    });
                })
                .serialize();
    }
}