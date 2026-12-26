package com.familygrid.app.ui.brands;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.familygrid.app.FamilyGridApp;
import com.familygrid.app.data.local.BrandEntity;
import com.familygrid.app.data.repository.FamilyRepository;

import java.util.List;

public class BrandsViewModel extends AndroidViewModel {

    private final FamilyRepository repository;

    public BrandsViewModel(@NonNull Application application) {
        super(application);
        this.repository = ((FamilyGridApp) application).getRepository();
    }

    public LiveData<List<BrandEntity>> getBrands() {
        return repository.observeBrands();
    }

    public void addBrand(@NonNull String name, String category, String notes) {
        repository.addBrand(new BrandEntity(name, category, notes));
    }

    public void updateBrand(@NonNull BrandEntity brand, @NonNull String name, String category, String notes) {
        brand.setName(name);
        brand.setCategory(category == null ? "" : category);
        brand.setNotes(notes == null ? "" : notes);
        repository.updateBrand(brand);
    }

    public void deleteBrand(@NonNull BrandEntity brand) {
        repository.deleteBrand(brand);
    }
}
