package com.qch.sumelauncher.ui.settings.permission;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.qch.sumelauncher.data.model.permission.PermissionModel;
import com.qch.sumelauncher.data.repository.permission.PermissionRepository;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;

@HiltViewModel
public class PermissionViewModel extends AndroidViewModel {
    private final String TAG = "PermissionViewModel";
    // data
    private final MutableLiveData<List<PermissionModel>> mRequestedPermissionModelList = new MutableLiveData<>();
    // persistence
    private final PermissionRepository permissionRepository;
    // rxjava3
    private final CompositeDisposable compositeDisposable = new CompositeDisposable();

    @Inject
    public PermissionViewModel(@NonNull Application application,
                               PermissionRepository permissionRepository) {
        super(application);
        this.permissionRepository = permissionRepository;
        init();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        compositeDisposable.clear();
    }

    private void init() {
        // permission repository
        Disposable disposable = permissionRepository.observePermissionListSnapshot()
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        permissionListSnapshot ->
                                mRequestedPermissionModelList.postValue(permissionListSnapshot.list),
                        throwable -> Log.e(TAG, "Stream error", throwable)
                );
        compositeDisposable.add(disposable);
    }

    public LiveData<List<PermissionModel>> getRequestedPermissionModelList() {
        return mRequestedPermissionModelList;
    }
}