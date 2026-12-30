# Sume Launcher

**English** | [简体中文](./README.zh.md)

![targetSdk](https://img.shields.io/badge/targetSdk-37-34A853?style=flat-square&logo=android&logoColor=white)
![minSdk](https://img.shields.io/badge/minSdk-19-34A853?style=flat-square&logo=android&logoColor=white)

## Description
Sume Launcher is a launcher app designed for E-ink Readers running Android OS. Its name comes from Latin sumere, which means "take", and can be extended to "acquire", corresponding to the aim of reading: acquiring knowledge. 

## Features
This app is dedicated to satisfy fundamental requirements while being as smooth as possible. 
1. In regard to the common problem of performance existing among E-ink Readers, this app uses ViewPager2 instead of GridLayout to realize launcher pages. For those devices which have a great amount of applications installed, it is capable to collect the pages which are not used at the moment automatically to ensure smoothness and low memory usage. 
2. This app provides app drawer to manage installed apps. Therefore, you can put your favorite apps on launcher pages and ignore those you do not often use or cannot uninstall. Most actions can be done without dragging, which is usually a difficult operation on most E-ink Reader's 2-point touchscreen.
3. Some E-ink Readers provide PageUp and PageDown keys to switch pages. This app is optimized for these devices, which means that you can switch pages by using these keys.
4. For the devices which have status bar hidden, this app provides a simple simulated status bar. You can view the status of time, date, ringer mode, airplane mode, Wi-Fi, Bluetooth and battery.
5. For the devices which have Settings application hidden, this app provides a simple control center. You can open Settings page of Wi-Fi, Bluetooth, sound and display, or lock the screen by just pressing a button after Device Admin activated.

## Dependencies

| Name                  | Author / Maintainer    | Website                                                                  | Version                           |
|-----------------------|------------------------|--------------------------------------------------------------------------|-----------------------------------|
| Activity              | Google (AndroidX)      | https://developer.android.com/jetpack/androidx/releases/activity         | 1.13.1 / 1.11.0 / 1.8.2           |
| AppCompat             | Google (AndroidX)      | https://developer.android.com/jetpack/androidx/releases/appcompat        | 1.7.1 / 1.6.1                     |
| ConstraintLayout      | Google (AndroidX)      | https://developer.android.com/jetpack/androidx/releases/constraintlayout | 2.2.1 / 2.1.4                     |
| Core KTX              | Google (AndroidX)      | https://developer.android.com/jetpack/androidx/releases/core             | 1.20.0 / 1.19.1 / 1.17.0 / 1.12.0 |
| DataStore             | Google (AndroidX)      | https://developer.android.com/jetpack/androidx/releases/datastore        | 1.3.0 / 1.2.1 / 1.1.7 / 1.0.0     |
| Desugar JDK Libs      | Google (Android Tools) | https://developer.android.com/studio/build/desugaring                    | 2.1.5                             |
| Espresso Core         | Google (AndroidX Test) | https://developer.android.com/jetpack/androidx/releases/test             | 3.7.0                             |
| Ext JUnit             | Google (AndroidX Test) | https://developer.android.com/jetpack/androidx/releases/test             | 1.3.0                             |
| Glide                 | Bumptech               | https://github.com/bumptech/glide                                        | 5.0.10 / 5.0.7 / 4.16.0           |
| Gson                  | Google                 | https://github.com/google/gson                                           | 2.15.0                            |
| Hilt                  | Google (Dagger)        | https://dagger.dev/hilt/                                                 | 2.61                              |
| JUnit 4               | JUnit Team             | https://junit.org/junit4/                                                | 4.13.2                            |
| Material Components   | Google                 | https://github.com/material-components/material-components-android       | 1.14.0 / 1.13.0 / 1.11.0          |
| MultiDex              | Google (AndroidX)      | https://developer.android.com/jetpack/androidx/releases/multidex         | 2.0.1                             |
| Preference            | Google (AndroidX)      | https://developer.android.com/jetpack/androidx/releases/preference       | 1.2.1                             |
| RecyclerView          | Google (AndroidX)      | https://developer.android.com/jetpack/androidx/releases/recyclerview     | 1.4.0 / 1.3.2                     |
| Room                  | Google (AndroidX)      | https://developer.android.com/jetpack/androidx/releases/room             | 2.8.5 / 2.7.2 / 2.5.2             |
| RxAndroid             | ReactiveX              | https://github.com/ReactiveX/RxAndroid                                   | 3.0.2                             |
| RxJava                | ReactiveX              | https://github.com/ReactiveX/RxJava                                      | 3.1.12                            |
| Startup Runtime       | Google (AndroidX)      | https://developer.android.com/jetpack/androidx/releases/startup          | 1.1.1                             |
| Android Gradle Plugin | Google (Android Tools) | https://developer.android.com/build                                      | 9.5.3                             |
| Kotlin Android Plugin | JetBrains              | https://kotlinlang.org/docs/gradle.html                                  | 2.5.0                             |
| KSP                   | Google                 | https://github.com/google/ksp                                            | 2.3.16                            |

## Quick start
### System requirements
Starting from version 1.4.4 (14), the minimum SDK version of this application has been downgraded from Android 6.0 (23) to Android 4.4 (19). Please download the version according to the version of system of your device.\
If you are using a device with higher version, it is recommended for you to download the version with the highest minimum supported API version among all usable versions. This is because providing compatibility to older versions means using older libraries and API invocations, which may have performance or safety issues.
#### Recommended Version
Android 11 (API 30) or above, armeabi-v7a or arm64-v8a
#### Minimum version
minApi24：Android 7.0 (API 24) or above, armeabi-v7a (32-bit) or arm64-v8a (64-bit)\
minApi23：Android 6.0 (API 23) or above, armeabi-v7a (32-bit) or arm64-v8a (64-bit)\
minApi21：Android 5.0 (API 21) or above, armeabi-v7a (32-bit) or arm64-v8a (64-bit)\
minApi19：Android 4.4 (API 19) or above, armeabi-v7a (32-bit) or arm64-v8a (64-bit) (Android 4.4 doesn't support 64-bit)

### Installation guide
1. Click the latest version in Releases block on the right side of the page and open the page of version details;
2. Scroll down, find Sume_Launcher_`<Version Name>`_`<Other Arguments>`.apk in Assets block and click it to download;
3. Enable "Install Apps From Unknown Source" in Settings;
4. Import the package into your device and click to install.