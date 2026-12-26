package com.familygrid.app.ui.search;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.familygrid.app.FamilyGridApp;
import com.familygrid.app.data.local.BrandEntity;
import com.familygrid.app.data.local.FamilyMemberEntity;
import com.familygrid.app.data.local.MemberBrandSizeEntity;
import com.familygrid.app.data.local.MemberMeasurementEntity;
import com.familygrid.app.data.local.MemberPurchaseEntity;
import com.familygrid.app.data.repository.FamilyRepository;

import java.util.List;

public class SearchViewModel extends AndroidViewModel {

    private final FamilyRepository repository;

    public SearchViewModel(@NonNull Application application) {
        super(application);
        this.repository = ((FamilyGridApp) application).getRepository();
    }

    public LiveData<List<FamilyMemberEntity>> getMembers() {
        return repository.observeMembers();
    }

    public LiveData<List<BrandEntity>> getBrands() {
        return repository.observeBrands();
    }

    public LiveData<List<MemberBrandSizeEntity>> getBrandSizes() {
        return repository.observeAllBrandSizes();
    }

    public LiveData<List<MemberMeasurementEntity>> getMeasurements() {
        return repository.observeAllMeasurements();
    }

    public LiveData<List<MemberPurchaseEntity>> getPurchases() {
        return repository.observeAllPurchases();
    }
}
