package com.qch.sumelauncher.room.dao;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import com.qch.sumelauncher.room.entity.PageEntity;

import java.util.List;

/**
 * The DAO (Data Access Object) of Launcher Page.
 */
@Dao
public interface PageDao {
    @Transaction
    @Query("SELECT * FROM pages WHERE layout_name = :layoutName ORDER BY page_rank ASC")
    LiveData<List<PageEntity>> getPagesOfLayout(@NonNull String layoutName);

    @Query("SELECT COUNT(*) FROM pages WHERE layout_name = :layoutName")
    int getPageCountOfLayout(@NonNull String layoutName);

    @Query("SELECT COUNT(*) FROM pages WHERE layout_name = :layoutName")
    LiveData<Integer> getPageCountOfLayoutLiveData(@NonNull String layoutName);

    /**
     * Insert a page into the database. Replace the existing page when running into conflicts.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertPage(PageEntity pageEntity);

    /**
     * Delete a page from the database by its position.
     */
    @Query("DELETE FROM pages WHERE layout_name = :layoutName AND page_rank = :pageRank")
    void deletePageByPosition(String layoutName, int pageRank);

    /**
     * Shift the pages whose {@code pageRank} is no less than {@code targetPageRank} right.
     */
    @Query("UPDATE pages SET page_rank = page_rank + 1 " +
            "WHERE layout_name = :layoutName AND page_rank >= :targetPageRank")
    void shiftPagesRightSync(String layoutName, int targetPageRank);

    /**
     * Shift the pages whose {@code pageRank} is bigger than {@code targetPageRank} left.
     */
    @Query("UPDATE pages SET page_rank = page_rank - 1 " +
            "WHERE layout_name = :layoutName AND page_rank > :targetPageRank")
    void shiftPagesLeftSync(String layoutName, int targetPageRank);

    @Query("SELECT page_id FROM pages WHERE layout_name = :layoutName AND page_rank = :pageRank")
    long getPageIdByPositionSync(String layoutName, int pageRank);
}