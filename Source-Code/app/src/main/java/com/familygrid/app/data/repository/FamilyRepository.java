package com.familygrid.app.data.repository;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.familygrid.app.data.local.AppDatabase;
import com.familygrid.app.data.local.BrandDao;
import com.familygrid.app.data.local.BrandEntity;
import com.familygrid.app.data.local.FamilyEventDao;
import com.familygrid.app.data.local.FamilyEventEntity;
import com.familygrid.app.data.local.FamilyMemberDao;
import com.familygrid.app.data.local.FamilyMemberEntity;
import com.familygrid.app.data.local.FamilyTaskDao;
import com.familygrid.app.data.local.FamilyTaskEntity;
import com.familygrid.app.data.local.MemberBrandSizeEntity;
import com.familygrid.app.data.local.MemberMeasurementEntity;
import com.familygrid.app.data.local.MemberProfileDao;
import com.familygrid.app.data.local.MemberPurchaseEntity;
import com.familygrid.app.data.local.NoteDao;
import com.familygrid.app.data.local.NoteEntity;
import com.familygrid.app.data.remote.ApiClient;
import com.familygrid.app.data.remote.FamilyGridApiService;
import com.familygrid.app.data.remote.dto.ApiResponse;
import com.familygrid.app.data.remote.dto.MemberDto;
import com.familygrid.app.util.AppExecutors;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Single source of truth coordinating local Room storage and the API-ready Retrofit service.
 */
public class FamilyRepository {

    public interface SyncCallback {
        void onComplete(boolean success, String message);
    }

    private static volatile FamilyRepository instance;

    private final AppDatabase database;
    private final FamilyMemberDao memberDao;
    private final FamilyEventDao eventDao;
    private final FamilyTaskDao taskDao;
    private final MemberProfileDao profileDao;
    private final BrandDao brandDao;
    private final NoteDao noteDao;
    private final FamilyGridApiService apiService;
    private final AppExecutors executors;

    private FamilyRepository(@NonNull Context context) {
        this.database = AppDatabase.getInstance(context);
        this.memberDao = database.familyMemberDao();
        this.eventDao = database.familyEventDao();
        this.taskDao = database.familyTaskDao();
        this.profileDao = database.memberProfileDao();
        this.brandDao = database.brandDao();
        this.noteDao = database.noteDao();
        this.apiService = ApiClient.getService();
        this.executors = AppExecutors.getInstance();
    }

    public static FamilyRepository getInstance(@NonNull Context context) {
        if (instance == null) {
            synchronized (FamilyRepository.class) {
                if (instance == null) {
                    instance = new FamilyRepository(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    // ---- Members ----

    public LiveData<List<FamilyMemberEntity>> observeMembers() {
        return memberDao.observeAll();
    }

    public LiveData<Integer> observeMemberCount() {
        return memberDao.observeCount();
    }

    public void addMember(@NonNull FamilyMemberEntity member) {
        executors.diskIO().execute(() -> memberDao.insert(member));
    }

    public void updateMember(@NonNull FamilyMemberEntity member) {
        member.setSynced(false);
        executors.diskIO().execute(() -> memberDao.update(member));
    }

    public void deleteMember(@NonNull FamilyMemberEntity member) {
        executors.diskIO().execute(() -> memberDao.delete(member));
    }

    // ---- Member Profile Details ----

    public LiveData<FamilyMemberEntity> observeMember(long memberId) {
        return profileDao.observeMember(memberId);
    }

    public LiveData<List<MemberMeasurementEntity>> observeAllMeasurements() {
        return profileDao.observeAllMeasurements();
    }

    public LiveData<MemberMeasurementEntity> observeMeasurementById(long measurementId) {
        return profileDao.observeMeasurementById(measurementId);
    }

    public LiveData<List<MemberMeasurementEntity>> observeMeasurements(long memberId) {
        return profileDao.observeMeasurements(memberId);
    }

    public LiveData<List<MemberBrandSizeEntity>> observeAllBrandSizes() {
        return profileDao.observeAllBrandSizes();
    }

    public LiveData<List<MemberBrandSizeEntity>> observeBrandSizes(long memberId) {
        return profileDao.observeBrandSizes(memberId);
    }

    public LiveData<List<MemberPurchaseEntity>> observeAllPurchases() {
        return profileDao.observeAllPurchases();
    }

    public LiveData<Integer> observePurchaseCount() {
        return profileDao.observePurchaseCount();
    }

    public LiveData<List<MemberPurchaseEntity>> observePurchases(long memberId) {
        return profileDao.observePurchases(memberId);
    }

    public void addMeasurement(@NonNull MemberMeasurementEntity measurement) {
        executors.diskIO().execute(() -> profileDao.insertMeasurement(measurement));
    }

    public void updateMeasurement(@NonNull MemberMeasurementEntity measurement) {
        executors.diskIO().execute(() -> profileDao.updateMeasurement(measurement));
    }

    public void deleteMeasurement(@NonNull MemberMeasurementEntity measurement) {
        executors.diskIO().execute(() -> profileDao.deleteMeasurement(measurement));
    }

    public void addBrandSize(@NonNull MemberBrandSizeEntity brandSize) {
        executors.diskIO().execute(() -> profileDao.insertBrandSize(brandSize));
    }

    public void updateBrandSize(@NonNull MemberBrandSizeEntity brandSize) {
        executors.diskIO().execute(() -> profileDao.updateBrandSize(brandSize));
    }

    public void deleteBrandSize(@NonNull MemberBrandSizeEntity brandSize) {
        executors.diskIO().execute(() -> profileDao.deleteBrandSize(brandSize));
    }

    public void addPurchase(@NonNull MemberPurchaseEntity purchase) {
        executors.diskIO().execute(() -> profileDao.insertPurchase(purchase));
    }

    public void updatePurchase(@NonNull MemberPurchaseEntity purchase) {
        executors.diskIO().execute(() -> profileDao.updatePurchase(purchase));
    }

    public void deletePurchase(@NonNull MemberPurchaseEntity purchase) {
        executors.diskIO().execute(() -> profileDao.deletePurchase(purchase));
    }

    // ---- Brands ----

    public LiveData<List<BrandEntity>> observeBrands() {
        return brandDao.observeAll();
    }

    public LiveData<Integer> observeBrandCount() {
        return brandDao.observeCount();
    }

    public void addBrand(@NonNull BrandEntity brand) {
        executors.diskIO().execute(() -> brandDao.insert(brand));
    }

    public void updateBrand(@NonNull BrandEntity brand) {
        executors.diskIO().execute(() -> brandDao.update(brand));
    }

    public void deleteBrand(@NonNull BrandEntity brand) {
        executors.diskIO().execute(() -> brandDao.delete(brand));
    }

    // ---- Notes ----

    public LiveData<List<NoteEntity>> observeNotes() {
        return noteDao.observeAll();
    }

    public LiveData<Integer> observeNoteCount() {
        return noteDao.observeCount();
    }

    public void addNote(@NonNull NoteEntity note) {
        executors.diskIO().execute(() -> noteDao.insert(note));
    }

    public void updateNote(@NonNull NoteEntity note) {
        executors.diskIO().execute(() -> noteDao.update(note));
    }

    public void deleteNote(@NonNull NoteEntity note) {
        executors.diskIO().execute(() -> noteDao.delete(note));
    }

    /**
     * Clears all local Room tables (used after permanent account deletion).
     */
    public void clearAllLocalData(@NonNull Runnable onComplete) {
        executors.diskIO().execute(() -> {
            database.clearAllTables();
            onComplete.run();
        });
    }

    // ---- Events ----

    public LiveData<List<FamilyEventEntity>> observeEvents() {
        return eventDao.observeAll();
    }

    public LiveData<Integer> observeEventCount() {
        return eventDao.observeCount();
    }

    public void addEvent(@NonNull FamilyEventEntity event) {
        executors.diskIO().execute(() -> eventDao.insert(event));
    }

    public void deleteEvent(@NonNull FamilyEventEntity event) {
        executors.diskIO().execute(() -> eventDao.delete(event));
    }

    // ---- Tasks ----

    public LiveData<List<FamilyTaskEntity>> observeTasks() {
        return taskDao.observeAll();
    }

    public LiveData<Integer> observePendingTaskCount() {
        return taskDao.observePendingCount();
    }

    public void addTask(@NonNull FamilyTaskEntity task) {
        executors.diskIO().execute(() -> taskDao.insert(task));
    }

    public void toggleTaskCompleted(@NonNull FamilyTaskEntity task, boolean completed) {
        task.setCompleted(completed);
        task.setSynced(false);
        executors.diskIO().execute(() -> taskDao.update(task));
    }

    public void deleteTask(@NonNull FamilyTaskEntity task) {
        executors.diskIO().execute(() -> taskDao.delete(task));
    }

    // ---- API-ready Remote Sync Hook ----

    public void syncUnsyncedMembers(@NonNull SyncCallback callback) {
        executors.networkIO().execute(() -> {
            List<FamilyMemberEntity> pending = memberDao.getUnsyncedMembers();
            if (pending.isEmpty()) {
                callback.onComplete(true, "All family records are already up to date.");
                return;
            }

            List<MemberDto> payload = new ArrayList<>();
            for (FamilyMemberEntity entity : pending) {
                payload.add(new MemberDto(
                        entity.getId(),
                        entity.getFullName(),
                        entity.getRole(),
                        entity.getPhone(),
                        entity.getEmail(),
                        entity.isOnline()
                ));
            }

            apiService.syncMembers(payload).enqueue(new Callback<ApiResponse<List<MemberDto>>>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse<List<MemberDto>>> call,
                                       @NonNull Response<ApiResponse<List<MemberDto>>> response) {
                    if (response.isSuccessful()) {
                        executors.diskIO().execute(() -> {
                            for (FamilyMemberEntity entity : pending) {
                                entity.setSynced(true);
                                memberDao.update(entity);
                            }
                        });
                        callback.onComplete(true, "Synced " + pending.size() + " member(s).");
                    } else {
                        callback.onComplete(false, "API returned HTTP " + response.code());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse<List<MemberDto>>> call,
                                      @NonNull Throwable throwable) {
                    callback.onComplete(false, "Offline mode — data safely stored locally.");
                }
            });
        });
    }
}
