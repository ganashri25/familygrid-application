package com.familygrid.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface FamilyEventDao {

    @Query("SELECT * FROM family_events ORDER BY id DESC")
    LiveData<List<FamilyEventEntity>> observeAll();

    @Query("SELECT COUNT(*) FROM family_events")
    LiveData<Integer> observeCount();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(FamilyEventEntity event);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<FamilyEventEntity> events);

    @Delete
    void delete(FamilyEventEntity event);
}
