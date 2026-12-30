package com.qch.sumelauncher.application;

import android.app.Application;
import android.content.Context;

import androidx.multidex.MultiDex;

import com.qch.sumelauncher.multithread.AppExecutors;

import dagger.hilt.android.HiltAndroidApp;

@HiltAndroidApp
public class MyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize AppExecutors
        AppExecutors.getInstance();
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this);
    }
}