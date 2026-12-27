package com.qch.sumelauncher.data.repository.permission;

import android.content.Context;

import com.qch.sumelauncher.data.model.permission.PermissionModel;
import com.qch.sumelauncher.data.model.permission.SortedPermissions;
import com.qch.sumelauncher.data.repository.locale.LocaleChangeDataSource;
import com.qch.sumelauncher.utils.ApplicationUtils;
import com.qch.sumelauncher.utils.ListWrapper;

import java.text.Collator;
import java.util.List;
import java.util.concurrent.TimeUnit;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import kotlin.Unit;

@Singleton
public class PermissionRepository {
    private static final String TAG = "PermissionRepository";

    private final Context appContext;
    private final LocaleChangeDataSource localeChangeDataSource;

    @Inject
    public PermissionRepository(@ApplicationContext Context context,
                                LocaleChangeDataSource localeChangeDataSource) {
        this.appContext = context;
        this.localeChangeDataSource = localeChangeDataSource;
    }

    private List<PermissionModel> getPermissionModelList() {
        SortedPermissions sortedPermissions
                = ApplicationUtils.getSortedPermissions(appContext, appContext.getPackageName());
        return ListWrapper.fromList(sortedPermissions.permissionRequestedList)
                .map(permissionInfo ->
                        PermissionModel.fromPermissionInfo(appContext, permissionInfo)
                )
                .toList();
    }

    private List<PermissionModel> sortPermissionModelList(List<PermissionModel> list) {
        Collator collator = Collator.getInstance();
        return ListWrapper.fromList(list)
                .sortedWith((o1, o2) -> collator.compare(
                        o1.getLabel().toLowerCase(),
                        o2.getLabel().toLowerCase()
                ))
                .toList();
    }

    public Observable<PermissionListSnapshot> observePermissionListSnapshot() {
        Observable<Object> localeFlow = localeChangeDataSource.observeLocaleChangedEvents();
        return Observable.merge(Single.just(Unit.INSTANCE).toObservable(), localeFlow)
                .debounce(150, TimeUnit.MILLISECONDS)
                .map(o ->
                        new PermissionListSnapshot(sortPermissionModelList(getPermissionModelList()))
                )
                .distinctUntilChanged()
                .observeOn(AndroidSchedulers.mainThread());
    }
}