package com.qch.sumelauncher.data.repository.wifi;

import androidx.annotation.Nullable;

import java.util.Objects;

public class WifiSnapshot {
    public final WifiEvent lastEvent;

    public WifiSnapshot() {
        this(WifiEvent.Unknown.INSTANCE);
    }

    public WifiSnapshot(WifiEvent lastEvent) {
        this.lastEvent = lastEvent;
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof WifiSnapshot)) {
            return false;
        }

        WifiSnapshot that = (WifiSnapshot) obj;
        return Objects.equals(lastEvent, that.lastEvent);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lastEvent);
    }
}