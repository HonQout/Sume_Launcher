package com.qch.sumelauncher.ui.launcher.activity;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.qch.sumelauncher.data.repository.app.PackageEvent;
import com.qch.sumelauncher.data.model.launcher.ActivityModel;
import com.qch.sumelauncher.data.model.launcher.GridSize;
import com.qch.sumelauncher.data.model.launcher.IconModel;
import com.qch.sumelauncher.data.model.launcher.PageWithIconModels;
import com.qch.sumelauncher.data.repository.app.AppRepository;
import com.qch.sumelauncher.multithread.AppExecutors;
import com.qch.sumelauncher.persistence.PreferenceRepository;
import com.qch.sumelauncher.room.entity.IconEntity;
import com.qch.sumelauncher.room.relation.PageWithIconEntities;
import com.qch.sumelauncher.room.repository.LauncherRepository;
import com.qch.sumelauncher.utils.ApplicationUtils;
import com.qch.sumelauncher.utils.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

@HiltViewModel
public class LauncherViewModel extends AndroidViewModel {
    private static final String TAG = "LauncherViewModel";

    public enum LauncherState {
        LAUNCHER,
        APPS
    }

    public enum InsertPagePosition {
        BEFORE,
        AFTER
    }

    // data
    private final MutableLiveData<GridSize> mGridSize = new MutableLiveData<>(GridSize.DEFAULT_VALUE);
    private LiveData<Integer> pageCount;
    private final MediatorLiveData<List<PageWithIconEntities>> pagedIconEntityList = new MediatorLiveData<>();
    private final MediatorLiveData<List<PageWithIconModels>> pagedIconModelList = new MediatorLiveData<>();
    private final MutableLiveData<List<ActivityModel>> mActivityModelList = new MutableLiveData<>();
    private final MutableLiveData<Integer> mDrawerColumnCount = new MutableLiveData<>();
    private LauncherState launcherState = LauncherState.LAUNCHER;
    private int currentPageIndex;
    // repository
    private LauncherRepository launcherRepository;
    private final AppRepository appRepository;
    private final PreferenceRepository preferenceRepository;
    // rxjava3
    private final CompositeDisposable compositeDisposable = new CompositeDisposable();

    @Inject
    public LauncherViewModel(@NonNull Application application,
                             AppRepository appRepository,
                             PreferenceRepository preferenceRepository) {
        super(application);
        this.appRepository = appRepository;
        this.preferenceRepository = preferenceRepository;
        init();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        compositeDisposable.clear();
    }

    private void init() {
        // app repository
        Disposable disposable1 = appRepository.observeAppListSnapshot()
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        appListSnapshot -> {
                            mActivityModelList.postValue(appListSnapshot.list);
                            PackageEvent packageEvent = appListSnapshot.lastEvent;
                            if (packageEvent instanceof PackageEvent.PackageRemoved) {
                                String packageName = ((PackageEvent.PackageRemoved) packageEvent).packageName;
                                deleteIconsByPackageAsync(packageName);
                            } else if (packageEvent instanceof PackageEvent.PackagesSuspended) {
                                List<String> packageNames = ((PackageEvent.PackagesSuspended) packageEvent).packageNames;
                                for (String packageName : packageNames) {
                                    deleteIconsByPackageAsync(packageName);
                                }
                            } else if (packageEvent instanceof PackageEvent.PackageChanged) {
                                String packageName = ((PackageEvent.PackageChanged) packageEvent).packageName;
                                deleteInvalidIconsByPackageAsync(packageName);
                            }
                        },
                        throwable -> Log.e(TAG, "Stream error", throwable)
                );
        compositeDisposable.add(disposable1);
        // grid size
        Disposable disposable2 = preferenceRepository
                .getStringFlowable("grid_size", GridSize.DEFAULT_VALUE.toString())
                .subscribe(string -> {
                            GridSize gridSize = GridSize.parse(string, GridSize.DEFAULT_VALUE);
                            mGridSize.postValue(gridSize);
                        },
                        throwable -> Log.e(TAG, "Cannot get value of key grid_size.", throwable)
                );
        compositeDisposable.add(disposable2);
        // database
        launcherRepository = new LauncherRepository(getApplication());
        initLauncherLayout();
    }

    private void initLauncherLayout() {
        LiveData<List<PageWithIconEntities>> rawPagedIconEntityList = Transformations.switchMap(
                mGridSize,
                gridSize -> gridSize == null ? new MutableLiveData<>(Collections.emptyList()) :
                        launcherRepository.getPagedIconListInLayout(gridSize.toString())
        );
        pagedIconModelList.addSource(rawPagedIconEntityList, rawList -> {
            if (rawList == null) {
                pagedIconEntityList.postValue(new ArrayList<>());
                return;
            }
            AppExecutors.getInstance().cpu().execute(() -> {
                List<PageWithIconEntities> pageWithIconEntitiesList = new ArrayList<>();
                List<PageWithIconModels> pageWithIconModelsList = new ArrayList<>();
                List<IconEntity> invalidIcons = new ArrayList<>();
                for (PageWithIconEntities pageWithIconEntities : rawList) {
                    List<IconEntity> validIconEntityList = new ArrayList<>();
                    List<IconModel> validIconModelList = new ArrayList<>();
                    if (pageWithIconEntities.list != null) {
                        for (IconEntity iconEntity : pageWithIconEntities.list) {
                            if (ApplicationUtils.hasActivity(getApplication(),
                                    iconEntity.getPackageName(), iconEntity.getActivityName())) {
                                validIconEntityList.add(iconEntity);
                                validIconModelList.add(new IconModel(getApplication(), iconEntity));
                            } else {
                                invalidIcons.add(iconEntity);
                            }
                        }
                    }
                    PageWithIconEntities cleanedPageWithIconEntities = new PageWithIconEntities();
                    cleanedPageWithIconEntities.page = pageWithIconEntities.page;
                    cleanedPageWithIconEntities.list = validIconEntityList;
                    pageWithIconEntitiesList.add(cleanedPageWithIconEntities);
                    pageWithIconModelsList.add(new PageWithIconModels(pageWithIconEntities.page, validIconModelList));
                }
                pagedIconEntityList.postValue(pageWithIconEntitiesList);
                pagedIconModelList.postValue(pageWithIconModelsList);
                if (!invalidIcons.isEmpty()) {
                    launcherRepository.deleteIconListSync(invalidIcons);
                }
            });
        });
        pageCount = Transformations.switchMap(
                mGridSize,
                gridSize -> launcherRepository.getPageCount(gridSize.toString())
        );
    }

    private void refreshPagedIconModelList() {
        AppExecutors.getInstance().cpu().execute(() -> {
            List<PageWithIconEntities> pageWithIconEntitiesList = pagedIconEntityList.getValue();
            if (CollectionUtils.isNullOrEmpty(pageWithIconEntitiesList)) {
                return;
            }
            List<PageWithIconModels> pageWithIconModelsList = new ArrayList<>();
            for (PageWithIconEntities pageWithIconEntities : pageWithIconEntitiesList) {
                List<IconModel> iconModelList = new ArrayList<>();
                if (pageWithIconEntities.list != null) {
                    for (IconEntity iconEntity : pageWithIconEntities.list) {
                        if (ApplicationUtils.hasActivity(getApplication(),
                                iconEntity.getPackageName(), iconEntity.getActivityName())) {
                            iconModelList.add(new IconModel(getApplication(), iconEntity));
                        }
                    }
                }
                pageWithIconModelsList.add(new PageWithIconModels(pageWithIconEntities.page, iconModelList));
            }
            pagedIconModelList.postValue(pageWithIconModelsList);
        });
    }

    public void setLauncherState(LauncherState launcherState) {
        this.launcherState = launcherState;
    }

    public LauncherState getLauncherState() {
        return launcherState;
    }

    public LiveData<GridSize> getGridSize() {
        return mGridSize;
    }

    public String getGridSizeString() {
        return mGridSize.getValue() == null ? null : mGridSize.getValue().toString();
    }

    public LiveData<Integer> getPageCount() {
        return pageCount;
    }

    public int getPageCountValue() {
        if (pageCount != null) {
            Integer value = pageCount.getValue();
            if (value != null) {
                return value;
            }
        }
        return 1;
    }

    public void setCurrentPageIndex(int newValue) {
        if (newValue >= 0 && newValue < getPageCountValue()) {
            currentPageIndex = newValue;
        }
    }

    public int getCurrentPageIndex() {
        return currentPageIndex;
    }

    public void setDrawerColumnCount(int newValue) {
        mDrawerColumnCount.postValue(newValue);
    }

    public LiveData<Integer> getDrawerColumnCount() {
        return mDrawerColumnCount;
    }

    public LiveData<List<ActivityModel>> getActivityModelList() {
        return mActivityModelList;
    }

    public LiveData<List<PageWithIconModels>> getPagedIconModelList() {
        return pagedIconModelList;
    }

    public Completable insertIconAsync(@NonNull IconEntity iconEntity) {
        return launcherRepository.insertIconAsync(iconEntity)
                .subscribeOn(Schedulers.io());
    }

    public Completable insertIconAsync(int cellX, int cellY, String packageName, String activityName) {
        String layoutName = getGridSizeString();
        if (layoutName == null) {
            throw new IllegalArgumentException("Layout name is null.");
        }

        int pageRank = getCurrentPageIndex();
        if (pageRank < 0) {
            throw new IllegalArgumentException("Current page rank is null.");
        }

        return launcherRepository.insertIconAsync(layoutName, pageRank, cellX, cellY, packageName, activityName)
                .subscribeOn(Schedulers.io());
    }

    public void deleteIconAsync(@NonNull IconEntity iconEntity) {
        launcherRepository.deleteIconAsync(iconEntity)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe();
    }

    public void deleteIconsAsync(@NonNull IconEntity[] iconEntities) {
        launcherRepository.deleteIconsAsync(iconEntities)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe();
    }

    public void deleteIconByPositionAsync(@NonNull String layoutName, int pageRank, int cellX, int cellY) {
        launcherRepository.deleteIconByPositionAsync(layoutName, pageRank, cellX, cellY)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe();
    }

    public void deleteIconByPositionAsync(@NonNull IconEntity iconEntity) {
        String layoutName = getGridSizeString();
        if (layoutName == null) {
            return;
        }

        int pageRank = getCurrentPageIndex();
        if (pageRank < 0) {
            return;
        }

        deleteIconByPositionAsync(layoutName, pageRank, iconEntity.getCellX(), iconEntity.getCellY());
    }

    public void deleteIconsByPackageAsync(@NonNull String packageName) {
        launcherRepository.deleteIconsByPackageAsync(packageName)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe();
    }

    public void deleteInvalidIconsByPackageAsync(@NonNull String packageName) {
        launcherRepository.deleteInvalidIconsByPackageAsync(packageName)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe();
    }

    public void insertPage(String layoutName, InsertPagePosition position) {
        if (getCurrentPageIndex() < 0) {
            return;
        }
        switch (position) {
            case BEFORE: {
                launcherRepository.insertPageAt(layoutName, getCurrentPageIndex())
                        .subscribeOn(AndroidSchedulers.mainThread())
                        .subscribe();
                break;
            }
            case AFTER: {
                launcherRepository.insertPageAt(layoutName, getCurrentPageIndex() + 1)
                        .subscribeOn(AndroidSchedulers.mainThread())
                        .subscribe();
                break;
            }
            default: {
                throw new IllegalArgumentException("Argument position is illegal.");
            }
        }
    }

    public void insertPage(InsertPagePosition position) {
        String layoutName = getGridSizeString();
        insertPage(layoutName, position);
    }

    public void deletePage() {
        String layoutName = getGridSizeString();
        if (layoutName == null) {
            return;
        }

        int pageRank = getCurrentPageIndex();
        if (pageRank < 0) {
            return;
        }

        deletePage(layoutName, pageRank);
    }

    public void deletePage(String layoutName, int pageRank) {
        launcherRepository.deletePageAt(layoutName, pageRank)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe();
    }
}