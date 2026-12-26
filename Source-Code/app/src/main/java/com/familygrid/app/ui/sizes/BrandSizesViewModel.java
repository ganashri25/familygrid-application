package com.familygrid.app.ui.sizes;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.familygrid.app.FamilyGridApp;
import com.familygrid.app.data.local.BrandEntity;
import com.familygrid.app.data.local.FamilyMemberEntity;
import com.familygrid.app.data.local.MemberBrandSizeEntity;
import com.familygrid.app.data.repository.FamilyRepository;

import java.util.List;

public class BrandSizesViewModel extends AndroidViewModel {

    private final FamilyRepository repository;

    public BrandSizesViewModel(@NonNull Application application) {
        super(application);
        this.repository = ((FamilyGridApp) application).getRepository();
    }

    public LiveData<List<MemberBrandSizeEntity>> getAllBrandSizes() {
        return repository.observeAllBrandSizes();
    }

    public LiveData<List<FamilyMemberEntity>> getMembers() {
        return repository.observeMembers();
    }

    public LiveData<List<BrandEntity>> getBrands() {
        return repository.observeBrands();
    }

    public void addBrandSize(@NonNull MemberBrandSizeEntity entity) {
        repository.addBrandSize(entity);
    }

    public void updateBrandSize(@NonNull MemberBrandSizeEntity entity) {
        repository.updateBrandSize(entity);
    }

    public void deleteBrandSize(@NonNull MemberBrandSizeEntity entity) {
        repository.deleteBrandSize(entity);
    }
}
