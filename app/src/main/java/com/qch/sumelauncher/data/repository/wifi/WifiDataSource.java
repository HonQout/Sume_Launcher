package com.qch.sumelauncher.data.repository.wifi;

import io.reactivex.rxjava3.core.Observable;

public interface WifiDataSource {
    Observable<WifiEvent> observeWifiEvents();
}