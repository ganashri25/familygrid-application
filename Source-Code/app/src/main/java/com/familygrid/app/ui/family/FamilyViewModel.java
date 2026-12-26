package com.familygrid.app.ui.family;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.familygrid.app.FamilyGridApp;
import com.familygrid.app.data.local.FamilyMemberEntity;
import com.familygrid.app.data.repository.FamilyRepository;

import java.util.List;

public class FamilyViewModel extends AndroidViewModel {

    private final FamilyRepository repository;

    public FamilyViewModel(@NonNull Application application) {
        super(application);
        this.repository = ((FamilyGridApp) application).getRepository();
    }

    public LiveData<List<FamilyMemberEntity>> getMembers() {
        return repository.observeMembers();
    }

    public void addMember(@NonNull String name, @NonNull String role, String phone, String email) {
        repository.addMember(new FamilyMemberEntity(name, role, phone, email, false, false));
    }

    public void addMemberDetails(@NonNull String name,
                                 @NonNull String relationship,
                                 String ageOrDob,
                                 String notes) {
        FamilyMemberEntity member = new FamilyMemberEntity(name, relationship, "", "", false, false);
        member.setAgeOrDob(ageOrDob == null ? "" : ageOrDob);
        member.setNotes(notes == null ? "" : notes);
        repository.addMember(member);
    }

    public void updateMember(@NonNull FamilyMemberEntity member,
                             @NonNull String name,
                             @NonNull String role,
                             String phone,
                             String email) {
        member.setFullName(name);
        member.setRole(role);
        member.setPhone(phone);
        member.setEmail(email);
        repository.updateMember(member);
    }

    public void deleteMember(@NonNull FamilyMemberEntity member) {
        repository.deleteMember(member);
    }
}
