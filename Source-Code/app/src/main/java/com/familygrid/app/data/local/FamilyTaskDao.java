package com.familygrid.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface FamilyTaskDao {

    @Query("SELECT * FROM family_tasks ORDER BY completed ASC, id DESC")
    LiveData<List<FamilyTaskEntity>> observeAll();

    @Query("SELECT COUNT(*) FROM family_tasks WHERE completed = 0")
    LiveData<Integer> observePendingCount();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(FamilyTaskEntity task);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<FamilyTaskEntity> tasks);

    @Update
    void update(FamilyTaskEntity task);

    @Delete
    void delete(FamilyTaskEntity task);
}
