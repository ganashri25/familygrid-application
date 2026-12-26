package com.familygrid.app.ui.measurements;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.familygrid.app.FamilyGridApp;
import com.familygrid.app.data.local.FamilyMemberEntity;
import com.familygrid.app.data.local.MemberMeasurementEntity;
import com.familygrid.app.data.repository.FamilyRepository;

import java.util.List;

public class MeasurementsViewModel extends AndroidViewModel {

    private final FamilyRepository repository;

    public MeasurementsViewModel(@NonNull Application application) {
        super(application);
        this.repository = ((FamilyGridApp) application).getRepository();
    }

    public LiveData<List<FamilyMemberEntity>> getMembers() {
        return repository.observeMembers();
    }

    public LiveData<List<MemberMeasurementEntity>> getMeasurementsForMember(long memberId) {
        return repository.observeMeasurements(memberId);
    }

    public LiveData<MemberMeasurementEntity> getMeasurementById(long measurementId) {
        return repository.observeMeasurementById(measurementId);
    }

    public void addMeasurement(@NonNull MemberMeasurementEntity measurement) {
        repository.addMeasurement(measurement);
    }

    public void updateMeasurement(@NonNull MemberMeasurementEntity measurement) {
        repository.updateMeasurement(measurement);
    }

    public void deleteMeasurement(@NonNull MemberMeasurementEntity measurement) {
        repository.deleteMeasurement(measurement);
    }
}
