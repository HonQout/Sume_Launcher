package com.qch.sumelauncher.data.repository.locale;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;

import androidx.core.content.ContextCompat;

import java.util.Locale;
import java.util.Objects;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.Schedulers;

@Singleton
public class LocaleChangeDataSource {
    private final Context appContext;

    @Inject
    public LocaleChangeDataSource(@ApplicationContext Context context) {
        this.appContext = context;
    }

    public Observable<String> observeLocaleTag() {
        return Observable.<String>create(emitter -> {
                    final String[] lastTag = {getCurrentLocaleTag()};
                    emitter.onNext(lastTag[0]);

                    BroadcastReceiver receiver = new BroadcastReceiver() {
                        @Override
                        public void onReceive(Context context, Intent intent) {
                            if (intent == null || !Objects.equals(Intent.ACTION_LOCALE_CHANGED, intent.getAction())) {
                                return;
                            }
                            Schedulers.io().scheduleDirect(() -> {
                                if (emitter.isDisposed()) {
                                    return;
                                }

                                String previousTag = lastTag[0];
                                String currentTag = getCurrentLocaleTag();
                                for (int i = 0; i < 3; i++) {
                                    if (emitter.isDisposed()) {
                                        return;
                                    }
                                    if (!Objects.equals(currentTag, previousTag)) {
                                        break;
                                    }
                                    try {
                                        Thread.sleep(150L);
                                    } catch (InterruptedException e) {
                                        Thread.currentThread().interrupt();
                                        return;
                                    }
                                    currentTag = getCurrentLocaleTag();
                                }

                                if (!currentTag.equals(previousTag)) {
                                    lastTag[0] = currentTag;
                                    emitter.onNext(currentTag);
                                }
                            });
                        }
                    };

                    IntentFilter intentFilter = new IntentFilter(Intent.ACTION_LOCALE_CHANGED);

                    ContextCompat.registerReceiver(
                            appContext,
                            receiver,
                            intentFilter,
                            ContextCompat.RECEIVER_NOT_EXPORTED
                    );

                    emitter.setCancellable(() -> {
                        try {
                            appContext.unregisterReceiver(receiver);
                        } catch (Exception ignored) {

                        }
                    });
                })
                .distinctUntilChanged();
    }

    public Observable<Object> observeLocaleChangedEvents() {
        return observeLocaleTag()
                .skip(1)
                .map(tag -> new Object());
    }

    private String getCurrentLocaleTag() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            LocaleList systemLocales = Resources.getSystem().getConfiguration().getLocales();
            if (!systemLocales.isEmpty()) {
                return systemLocales.toLanguageTags();
            }
            LocaleList appLocales = appContext.getResources().getConfiguration().getLocales();
            if (!appLocales.isEmpty()) {
                return appLocales.toLanguageTags();
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            return Locale.getDefault().toLanguageTag();
        }
        Locale defaultLocale = Locale.getDefault();
        return defaultLocale.getLanguage() + "_" + defaultLocale.getCountry() + "_" + defaultLocale.getVariant();
    }
}