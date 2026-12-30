package com.qch.sumelauncher.data.repository.wifi;

import androidx.annotation.Nullable;

import com.qch.sumelauncher.utils.WifiUtils;

import java.util.Objects;

public abstract class WifiEvent {
    public static final class Unknown extends WifiEvent {
        public static final Unknown INSTANCE = new Unknown();

        private Unknown() {

        }
    }

    public static final class Enabled extends WifiEvent {
        public static final Enabled INSTANCE = new Enabled();

        private Enabled() {

        }
    }

    public static final class Connected extends WifiEvent {
        public static final Connected INSTANCE = new Connected();

        private Connected() {

        }
    }

    public static final class SignalLevelChanged extends WifiEvent {
        public final WifiUtils.SignalLevel signalLevel;

        public SignalLevelChanged(WifiUtils.SignalLevel signalLevel) {
            this.signalLevel = signalLevel;
        }

        @Override
        public boolean equals(@Nullable Object obj) {
            if (this == obj) {
                return true;
            }

            if (!(obj instanceof SignalLevelChanged)) {
                return false;
            }

            SignalLevelChanged that = (SignalLevelChanged) obj;
            return Objects.equals(signalLevel, that.signalLevel);
        }

        @Override
        public int hashCode() {
            return Objects.hash(signalLevel);
        }
    }

    public static final class Disconnected extends WifiEvent {
        public static final Disconnected INSTANCE = new Disconnected();

        private Disconnected() {

        }
    }

    public static final class Disabled extends WifiEvent {
        public static final Disabled INSTANCE = new Disabled();

        private Disabled() {

        }
    }
}