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
public interface BrandDao {

    @Query("SELECT * FROM brands ORDER BY name COLLATE NOCASE ASC")
    LiveData<List<BrandEntity>> observeAll();

    @Query("SELECT COUNT(*) FROM brands")
    LiveData<Integer> observeCount();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(BrandEntity brand);

    @Update
    void update(BrandEntity brand);

    @Delete
    void delete(BrandEntity brand);
}
