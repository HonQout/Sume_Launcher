package com.qch.sumelauncher.ui.topbar;

import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.qch.sumelauncher.utils.BatteryUtils;

public class BatteryViewModel extends AndroidViewModel {
    // data
    private final MutableLiveData<Integer> mPercentage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> mIsCharging = new MutableLiveData<>();
    private final MutableLiveData<BatteryUtils.PluggedType> mPluggedType = new MutableLiveData<>();
    // broadcast receiver
    private BroadcastReceiver broadcastReceiver;

    public BatteryViewModel(@NonNull Application application) {
        super(application);
        init();
        registerBroadcastReceiver();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        unregisterBroadcastReceiver();
    }

    private void init() {
        Intent batteryStatus = BatteryUtils.getBatteryChangedIntent(getApplication());
        if (batteryStatus == null) {
            return;
        }
        BatteryUtils.PowerStatus powerStatus = new BatteryUtils.PowerStatus(batteryStatus);
        mPercentage.postValue(powerStatus.percentage);
        mIsCharging.postValue(powerStatus.isCharging);
        mPluggedType.postValue(powerStatus.pluggedType);
    }

    private void registerBroadcastReceiver() {
        if (broadcastReceiver != null) {
            return;
        }
        broadcastReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent batteryStatus) {
                if (batteryStatus == null) {
                    return;
                }
                BatteryUtils.PowerStatus powerStatus = new BatteryUtils.PowerStatus(batteryStatus);
                mPercentage.postValue(powerStatus.percentage);
                mIsCharging.postValue(powerStatus.isCharging);
                mPluggedType.postValue(powerStatus.pluggedType);
            }
        };
        IntentFilter intentFilter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        getApplication().registerReceiver(broadcastReceiver, intentFilter);
    }

    private void unregisterBroadcastReceiver() {
        if (broadcastReceiver != null) {
            getApplication().unregisterReceiver(broadcastReceiver);
            broadcastReceiver = null;
        }
    }

    public LiveData<Integer> getLevel() {
        return mPercentage;
    }

    public int getLevelValue() {
        return mPercentage.getValue() == null ? 0 : mPercentage.getValue();
    }

    public LiveData<Boolean> getIsCharging() {
        return mIsCharging;
    }

    public LiveData<BatteryUtils.PluggedType> getPluggedType() {
        return mPluggedType;
    }
}