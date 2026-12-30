package com.qch.sumelauncher.ui.topbar;

import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.text.format.DateUtils;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class TimeViewModel extends AndroidViewModel {
    // data
    private final MutableLiveData<Long> mCurrentTime = new MutableLiveData<>();
    private final MutableLiveData<String> mCurrentTimeText = new MutableLiveData<>();
    private final MutableLiveData<String> mCurrentDateText = new MutableLiveData<>();

    // broadcast receiver
    private BroadcastReceiver timeBroadcastReceiver;

    @Inject
    public TimeViewModel(@NonNull Application application) {
        super(application);
        update(application);
        registerTimeBR();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        unregisterTimeBR();
    }

    public void update(@NonNull Context context) {
        long currentTime = System.currentTimeMillis();
        mCurrentTime.postValue(currentTime);
        mCurrentTimeText.postValue(DateUtils.formatDateTime(
                context,
                currentTime,
                DateUtils.FORMAT_SHOW_TIME
        ));
        mCurrentDateText.postValue(DateUtils.formatDateTime(
                context,
                currentTime,
                DateUtils.FORMAT_NO_YEAR
                        | DateUtils.FORMAT_SHOW_DATE
                        | DateUtils.FORMAT_ABBREV_MONTH
                        | DateUtils.FORMAT_SHOW_WEEKDAY
                        | DateUtils.FORMAT_ABBREV_WEEKDAY
        ));
    }

    private void registerTimeBR() {
        if (timeBroadcastReceiver != null) {
            return;
        }

        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        intentFilter.addAction(Intent.ACTION_DATE_CHANGED);
        intentFilter.addAction(Intent.ACTION_TIME_TICK);
        intentFilter.addAction(Intent.ACTION_TIME_CHANGED);

        timeBroadcastReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                update(getApplication());
            }
        };

        ContextCompat.registerReceiver(
                getApplication(),
                timeBroadcastReceiver,
                intentFilter,
                ContextCompat.RECEIVER_NOT_EXPORTED
        );
    }

    private void unregisterTimeBR() {
        if (timeBroadcastReceiver != null) {
            getApplication().unregisterReceiver(timeBroadcastReceiver);
            timeBroadcastReceiver = null;
        }
    }

    public LiveData<Long> getCurrentTime() {
        return mCurrentTime;
    }

    public LiveData<String> getCurrentTimeText() {
        return mCurrentTimeText;
    }

    public LiveData<String> getCurrentDateText() {
        return mCurrentDateText;
    }
}