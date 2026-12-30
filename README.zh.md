# 秀墨启动器

[English](./README.md) | **简体中文**

![targetSdk](https://img.shields.io/badge/targetSdk-37-34A853?style=flat-square&logo=android&logoColor=white)
![minSdk](https://img.shields.io/badge/minSdk-19-34A853?style=flat-square&logo=android&logoColor=white)

## 简介
秀墨启动器是一个为运行Android操作系统的电纸书阅读器设计的桌面应用程序。它的名字来源于拉丁语sumere，意为“拿”，引申为“获取”，对应于阅读的目的：获取知识。

## 核心功能
此应用力图在满足基础需求的同时尽可能提升流畅度。
1. 针对电纸书普遍存在的性能问题，此应用使用ViewPager2而非GridLayout实现启动器页面。对于安装了较多应用、需要多个页面显示应用程序的设备，它能够自动回收暂时不需要的页面，保证流畅性和较低的内存占用。
2. 此应用提供应用抽屉以管理已安装的应用。因此，您可以将喜欢的应用放置在桌面上，并忽略那些不常用或不可卸载的应用。多数操作都可以不通过拖动完成，因为它在多数电纸书的2点触控屏幕上通常是一个很难的操作。
3. 部分电纸书具有翻页按键。此应用已针对这些设备进行优化，意味着您可以通过这些按键翻页。
4. 对于隐藏状态栏的设备，此应用提供了一个简单的模拟状态栏。您可以查看时间、日期、铃声模式、飞行模式、Wi-Fi、蓝牙和电池的状态。
5. 对于隐藏设置应用的设备，此应用提供了一个简单的控制中心。您可以打开Wi-Fi、蓝牙、声音和显示等常用设置，也可以通过激活设备管理器实现一键锁屏。

## 依赖库

| 名称                  | 作者 / 维护方          | 网站                                                                     | 版本                              |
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

## 快速上手
### 系统要求
从1.4.4 (14)版本开始，此应用最低支持的系统版本从Android 6.0 (23)降低到Android 4.4 (19)。请根据您的设备的系统版本下载对应的版本。\
如果您使用高版本的设备，建议您下载可用的最低支持API版本最高的版本。因为兼容旧版本意味着使用更老旧的库和API调用，它们可能存在性能或安全问题。
#### 推荐系统版本
所有版本：Android 11 (API 30) 及以上，armeabi-v7a（32位）和arm64-v8a（64位）
#### 最低系统版本
minApi24：Android 7.0 (API 24) 及以上，armeabi-v7a（32位）和arm64-v8a（64位）
minApi23：Android 6.0 (API 23) 及以上，armeabi-v7a（32位）和arm64-v8a（64位）
minApi21：Android 5.0 (API 21) 及以上，armeabi-v7a（32位）和arm64-v8a（64位）
minApi19：Android 4.4 (API 19) 及以上，armeabi-v7a（32位）和arm64-v8a（64位）（Android 4.4不支持64位）

### 安装指南
注意
1. 在页面右侧Releases中点击最新版本，打开版本详情页面。
2. 下滑，找到Assets中的Sume_Launcher_`<版本名称>`_`<其它参数>`.apk，点击下载。
3. 在设备上启用“安装未知来源的应用”功能。
4. 将安装包导入设备，点击安装。