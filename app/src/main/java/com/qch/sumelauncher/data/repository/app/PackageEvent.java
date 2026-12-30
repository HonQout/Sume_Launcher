package com.qch.sumelauncher.data.repository.app;

import java.util.List;

public abstract class PackageEvent {
    public static final class FullRefresh extends PackageEvent {
        public static final FullRefresh INSTANCE = new FullRefresh();

        private FullRefresh() {

        }
    }

    public static final class PackageAdded extends PackageEvent {
        public final String packageName;

        public PackageAdded(String packageName) {
            this.packageName = packageName;
        }
    }

    public static final class PackageChanged extends PackageEvent {
        public final String packageName;

        public PackageChanged(String packageName) {
            this.packageName = packageName;
        }
    }

    public static final class PackageRemoved extends PackageEvent {
        public final String packageName;

        public PackageRemoved(String packageName) {
            this.packageName = packageName;
        }
    }

    public static final class PackagesSuspended extends PackageEvent {
        public final List<String> packageNames;

        public PackagesSuspended(List<String> packageNames) {
            this.packageNames = packageNames;
        }
    }

    public static final class PackagesUnsuspended extends PackageEvent {
        public final List<String> packageNames;

        public PackagesUnsuspended(List<String> packageNames) {
            this.packageNames = packageNames;
        }
    }

    public static final class PackagesUnavailable extends PackageEvent {
        public final List<String> packageNames;

        public PackagesUnavailable(List<String> packageNames) {
            this.packageNames = packageNames;
        }
    }

    public static final class PackagesAvailable extends PackageEvent {
        public final List<String> packageNames;

        public PackagesAvailable(List<String> packageNames) {
            this.packageNames = packageNames;
        }
    }
}