package com.familygrid.app.ui.dashboard;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.familygrid.app.FamilyGridApp;
import com.familygrid.app.data.repository.FamilyRepository;

public class DashboardViewModel extends AndroidViewModel {

    private final FamilyRepository repository;

    public DashboardViewModel(@NonNull Application application) {
        super(application);
        this.repository = ((FamilyGridApp) application).getRepository();
    }

    public LiveData<Integer> getMemberCount() {
        return repository.observeMemberCount();
    }

    public LiveData<Integer> getBrandCount() {
        return repository.observeBrandCount();
    }

    public LiveData<Integer> getPurchaseCount() {
        return repository.observePurchaseCount();
    }

    public LiveData<Integer> getEventCount() {
        return repository.observeEventCount();
    }

    public LiveData<Integer> getPendingTaskCount() {
        return repository.observePendingTaskCount();
    }

    public void triggerSync(@NonNull FamilyRepository.SyncCallback callback) {
        repository.syncUnsyncedMembers(callback);
    }
}
