package com.qch.sumelauncher.ui.topbar;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.qch.sumelauncher.data.repository.wifi.WifiEvent;
import com.qch.sumelauncher.data.repository.wifi.WifiRepository;
import com.qch.sumelauncher.persistence.PreferenceRepository;
import com.qch.sumelauncher.utils.WifiUtils;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;

@HiltViewModel
public class WifiViewModel extends AndroidViewModel {
    private static final String TAG = "WifiViewModel";

    public enum WifiIconState {
        HIDDEN,
        NOT_CONNECTED,
        CONNECTED_0,
        CONNECTED_1,
        CONNECTED_2
    }

    // data
    private final MutableLiveData<Boolean> mWifiEnabled = new MutableLiveData<>();
    private final MutableLiveData<Boolean> mWifiConnected = new MutableLiveData<>();
    private final MutableLiveData<WifiUtils.SignalLevel> mWifiSignalLevel = new MutableLiveData<>();
    private final MutableLiveData<WifiIconState> mIconState = new MutableLiveData<>();
    private boolean isIconVisible = true;
    // repository
    private final PreferenceRepository preferenceRepository;
    private final WifiRepository wifiRepository;
    // rxjava3
    private final CompositeDisposable compositeDisposable = new CompositeDisposable();

    @Inject
    public WifiViewModel(@NonNull Application application,
                         PreferenceRepository preferenceRepository,
                         WifiRepository wifiRepository) {
        super(application);
        this.preferenceRepository = preferenceRepository;
        this.wifiRepository = wifiRepository;
        init();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        compositeDisposable.clear();
    }

    private void init() {
        // Top bar icon - Wi-Fi
        compositeDisposable.add(preferenceRepository
                .getBooleanFlowable("wifi", true)
                .subscribe(
                        aBoolean -> {
                            if (aBoolean) {
                                restoreIconState();
                                isIconVisible = true;
                            } else {
                                isIconVisible = false;
                                mIconState.postValue(WifiIconState.HIDDEN);
                            }
                        },
                        throwable -> Log.e(TAG, "Failed to get value of key wifi.", throwable)
                )
        );
        // Wi-Fi factory
        compositeDisposable.add(wifiRepository
                .observeWifiSnapshot()
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        wifiSnapshot -> {
                            WifiEvent wifiEvent = wifiSnapshot.lastEvent;
                            if (wifiEvent instanceof WifiEvent.Enabled) {
                                Log.i(TAG, "Wifi is enabled.");
                                mWifiEnabled.postValue(true);
                            } else if (wifiEvent instanceof WifiEvent.Connected) {
                                Log.i(TAG, "Wifi is connected.");
                                mWifiConnected.postValue(true);
                            } else if (wifiEvent instanceof WifiEvent.SignalLevelChanged) {
                                WifiUtils.SignalLevel signalLevel
                                        = ((WifiEvent.SignalLevelChanged) wifiEvent).signalLevel;
                                Log.i(TAG, "Wifi signal level has changed. New value: " + signalLevel.getLevel());
                                mWifiSignalLevel.postValue(signalLevel);
                                if (isIconVisible) {
                                    mIconState.postValue(getIconStateInternal(signalLevel));
                                }
                            } else if (wifiEvent instanceof WifiEvent.Disconnected) {
                                Log.i(TAG, "Wifi is disconnected.");
                                mWifiConnected.postValue(false);
                            } else if (wifiEvent instanceof WifiEvent.Disabled) {
                                Log.i(TAG, "Wifi is disabled.");
                                mWifiEnabled.postValue(false);
                            }
                        },
                        throwable -> Log.e(TAG, "Stream error", throwable)
                ));
    }

    public void update() {

    }

    public LiveData<Boolean> getWifiEnabled() {
        return mWifiEnabled;
    }

    public LiveData<WifiUtils.SignalLevel> getWifiSignalLevel() {
        return mWifiSignalLevel;
    }

    public void setWifiIconState(WifiIconState state) {
        mIconState.postValue(state);
    }

    public void restoreIconState() {
        WifiUtils.SignalLevel signalLevel = mWifiSignalLevel.getValue();
        if (signalLevel == null) {
            mIconState.postValue(WifiIconState.HIDDEN);
            return;
        }
        mIconState.postValue(getIconStateInternal(signalLevel));
    }

    private WifiIconState getIconStateInternal(WifiUtils.SignalLevel signalLevel) {
        return switch (signalLevel) {
            case DEFAULT -> WifiIconState.NOT_CONNECTED;
            case LEVEL_0 -> WifiIconState.CONNECTED_0;
            case LEVEL_1 -> WifiIconState.CONNECTED_1;
            case LEVEL_2 -> WifiIconState.CONNECTED_2;
            default -> WifiIconState.HIDDEN;
        };
    }

    public LiveData<WifiIconState> getIconState() {
        return mIconState;
    }
}