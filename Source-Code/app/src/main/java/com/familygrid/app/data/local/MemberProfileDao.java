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
public interface MemberProfileDao {

    @Query("SELECT * FROM family_members WHERE id = :memberId LIMIT 1")
    LiveData<FamilyMemberEntity> observeMember(long memberId);

    @Query("SELECT * FROM member_measurements ORDER BY id DESC")
    LiveData<List<MemberMeasurementEntity>> observeAllMeasurements();

    @Query("SELECT * FROM member_measurements WHERE id = :measurementId LIMIT 1")
    LiveData<MemberMeasurementEntity> observeMeasurementById(long measurementId);

    @Query("SELECT * FROM member_measurements WHERE member_id = :memberId ORDER BY id DESC")
    LiveData<List<MemberMeasurementEntity>> observeMeasurements(long memberId);

    @Query("SELECT * FROM member_brand_sizes ORDER BY brand_name COLLATE NOCASE ASC, id DESC")
    LiveData<List<MemberBrandSizeEntity>> observeAllBrandSizes();

    @Query("SELECT * FROM member_brand_sizes WHERE member_id = :memberId ORDER BY brand_name COLLATE NOCASE ASC, id DESC")
    LiveData<List<MemberBrandSizeEntity>> observeBrandSizes(long memberId);

    @Query("SELECT * FROM member_purchases ORDER BY id DESC")
    LiveData<List<MemberPurchaseEntity>> observeAllPurchases();

    @Query("SELECT COUNT(*) FROM member_purchases")
    LiveData<Integer> observePurchaseCount();

    @Query("SELECT * FROM member_purchases WHERE member_id = :memberId ORDER BY id DESC")
    LiveData<List<MemberPurchaseEntity>> observePurchases(long memberId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertMeasurement(MemberMeasurementEntity measurement);

    @Update
    void updateMeasurement(MemberMeasurementEntity measurement);

    @Delete
    void deleteMeasurement(MemberMeasurementEntity measurement);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertBrandSize(MemberBrandSizeEntity brandSize);

    @Update
    void updateBrandSize(MemberBrandSizeEntity brandSize);

    @Delete
    void deleteBrandSize(MemberBrandSizeEntity brandSize);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertPurchase(MemberPurchaseEntity purchase);

    @Update
    void updatePurchase(MemberPurchaseEntity purchase);

    @Delete
    void deletePurchase(MemberPurchaseEntity purchase);
}
