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
public interface FamilyMemberDao {

    @Query("SELECT * FROM family_members ORDER BY full_name ASC")
    LiveData<List<FamilyMemberEntity>> observeAll();

    @Query("SELECT COUNT(*) FROM family_members")
    LiveData<Integer> observeCount();

    @Query("SELECT * FROM family_members WHERE synced = 0")
    List<FamilyMemberEntity> getUnsyncedMembers();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(FamilyMemberEntity member);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<FamilyMemberEntity> members);

    @Update
    void update(FamilyMemberEntity member);

    @Delete
    void delete(FamilyMemberEntity member);
}
