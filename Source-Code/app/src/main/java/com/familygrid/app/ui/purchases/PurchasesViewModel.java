package com.familygrid.app.ui.purchases;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.familygrid.app.FamilyGridApp;
import com.familygrid.app.data.local.BrandEntity;
import com.familygrid.app.data.local.FamilyMemberEntity;
import com.familygrid.app.data.local.MemberPurchaseEntity;
import com.familygrid.app.data.repository.FamilyRepository;

import java.util.List;

public class PurchasesViewModel extends AndroidViewModel {

    private final FamilyRepository repository;

    public PurchasesViewModel(@NonNull Application application) {
        super(application);
        this.repository = ((FamilyGridApp) application).getRepository();
    }

    public LiveData<List<MemberPurchaseEntity>> getAllPurchases() {
        return repository.observeAllPurchases();
    }

    public LiveData<List<FamilyMemberEntity>> getMembers() {
        return repository.observeMembers();
    }

    public LiveData<List<BrandEntity>> getBrands() {
        return repository.observeBrands();
    }

    public void addPurchase(@NonNull MemberPurchaseEntity purchase) {
        repository.addPurchase(purchase);
    }

    public void updatePurchase(@NonNull MemberPurchaseEntity purchase) {
        repository.updatePurchase(purchase);
    }

    public void deletePurchase(@NonNull MemberPurchaseEntity purchase) {
        repository.deletePurchase(purchase);
    }
}
