package com.qch.sumelauncher.room.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.qch.sumelauncher.room.entity.LayoutEntity;

import java.util.List;

/**
 * The DAO (Data Access Object) of Layout.
 */
@Dao
public interface LayoutDao {
    @Query("SELECT * FROM layouts")
    List<LayoutEntity> getAll();

    @Query("SELECT * FROM layouts WHERE is_default = 1")
    LayoutEntity getDefault();

    @Query("SELECT * FROM layouts WHERE row_count = :rowCount AND column_count = :columnCount")
    LayoutEntity getLayoutBySize(int rowCount, int columnCount);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertLayout(LayoutEntity layoutEntity);
}