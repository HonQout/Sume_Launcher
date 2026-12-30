package com.qch.sumelauncher.data.repository.wifi;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;

import com.qch.sumelauncher.utils.WifiUtils;

import io.reactivex.rxjava3.core.Observable;

@RequiresApi(Build.VERSION_CODES.LOLLIPOP)
public class WifiDataSourceApi21 implements WifiDataSource {
    private static final String TAG = "WifiDataSourceApi21";
    private final Context appContext;
    private final ConnectivityManager connectivityManager;

    public WifiDataSourceApi21(@NonNull Context context,
                               @NonNull ConnectivityManager connectivityManager) {
        this.appContext = context.getApplicationContext();
        this.connectivityManager = connectivityManager;
    }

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
                    // It is necessary to emit a default signal level on devices with API 21 to 29
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
                        emitter.onNext(new WifiEvent.SignalLevelChanged(WifiUtils.SignalLevel.DEFAULT));
                    }

                    // This broadcast receiver is in charge of monitoring enabling and disabling of Wi-Fi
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
                            }
                        }
                    };
                    IntentFilter filter = new IntentFilter();
                    filter.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION);
                    filter.addAction(WifiManager.RSSI_CHANGED_ACTION);
                    ContextCompat.registerReceiver(appContext, receiver, filter, ContextCompat.RECEIVER_EXPORTED);

                    // Connectivity manager is in charge of monitoring the state of Wi-Fi connection and
                    // changes of Wi-Fi signal level
                    NetworkRequest request = new NetworkRequest.Builder()
                            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                            .build();
                    ConnectivityManager.NetworkCallback wifiCallback = new ConnectivityManager.NetworkCallback() {
                        @Override
                        public void onAvailable(@NonNull Network network) {
                            Log.i(TAG, "Wifi is connected.");
                            super.onAvailable(network);
                            emitter.onNext(WifiEvent.Connected.INSTANCE);
                        }

                        @Override
                        public void onLost(@NonNull Network network) {
                            Log.i(TAG, "Wifi is lost.");
                            super.onLost(network);
                            emitter.onNext(WifiEvent.Disconnected.INSTANCE);
                            if (WifiUtils.isWifiEnabled(appContext)) {
                                emitter.onNext(new WifiEvent.SignalLevelChanged(WifiUtils.SignalLevel.DEFAULT));
                            } else {
                                emitter.onNext(new WifiEvent.SignalLevelChanged(WifiUtils.SignalLevel.UNKNOWN));
                            }
                        }

                        @Override
                        public void onCapabilitiesChanged(@NonNull Network network,
                                                          @NonNull NetworkCapabilities networkCapabilities) {
                            Log.i(TAG, "Wifi network capabilities have changed.");
                            super.onCapabilitiesChanged(network, networkCapabilities);
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                WifiUtils.SignalLevel signalLevel
                                        = WifiUtils.getSignalLevelApi30(appContext, networkCapabilities);
                                emitter.onNext(new WifiEvent.SignalLevelChanged(signalLevel));
                            }
                        }

                        @Override
                        public void onLinkPropertiesChanged(@NonNull Network network,
                                                            @NonNull LinkProperties linkProperties) {
                            Log.i(TAG, "Wifi link properties have changed.");
                            super.onLinkPropertiesChanged(network, linkProperties);
                        }
                    };
                    connectivityManager.registerNetworkCallback(request, wifiCallback);

                    emitter.setCancellable(() -> {
                        try {
                            appContext.unregisterReceiver(receiver);
                            connectivityManager.unregisterNetworkCallback(wifiCallback);
                        } catch (Exception ignored) {

                        }
                    });
                })
                .serialize();
    }
}