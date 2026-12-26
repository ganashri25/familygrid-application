package com.familygrid.app.ui.family;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.familygrid.app.FamilyGridApp;
import com.familygrid.app.data.local.FamilyMemberEntity;
import com.familygrid.app.data.local.MemberBrandSizeEntity;
import com.familygrid.app.data.local.MemberMeasurementEntity;
import com.familygrid.app.data.local.MemberPurchaseEntity;
import com.familygrid.app.data.repository.FamilyRepository;

import java.util.List;

public class MemberProfileViewModel extends AndroidViewModel {

    private final FamilyRepository repository;

    public MemberProfileViewModel(@NonNull Application application) {
        super(application);
        this.repository = ((FamilyGridApp) application).getRepository();
    }

    public LiveData<FamilyMemberEntity> getMember(long memberId) {
        return repository.observeMember(memberId);
    }

    public LiveData<List<MemberMeasurementEntity>> getMeasurements(long memberId) {
        return repository.observeMeasurements(memberId);
    }

    public LiveData<List<MemberBrandSizeEntity>> getBrandSizes(long memberId) {
        return repository.observeBrandSizes(memberId);
    }

    public LiveData<List<MemberPurchaseEntity>> getPurchases(long memberId) {
        return repository.observePurchases(memberId);
    }

    public void updateMember(@NonNull FamilyMemberEntity member) {
        repository.updateMember(member);
    }

    public void deleteMember(@NonNull FamilyMemberEntity member) {
        repository.deleteMember(member);
    }

    public void addMeasurement(@NonNull MemberMeasurementEntity measurement) {
        repository.addMeasurement(measurement);
    }

    public void addBrandSize(@NonNull MemberBrandSizeEntity brandSize) {
        repository.addBrandSize(brandSize);
    }

    public void addPurchase(@NonNull MemberPurchaseEntity purchase) {
        repository.addPurchase(purchase);
    }
}
