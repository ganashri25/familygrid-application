package com.familygrid.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Room entity representing a member inside the FamilyGrid household.
 */
@Entity(tableName = "family_members")
public class FamilyMemberEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    @ColumnInfo(name = "full_name")
    private String fullName;

    @NonNull
    @ColumnInfo(name = "role")
    private String role;

    @ColumnInfo(name = "age_or_dob")
    private String ageOrDob;

    @ColumnInfo(name = "notes")
    private String notes;

    @ColumnInfo(name = "phone")
    private String phone;

    @ColumnInfo(name = "email")
    private String email;

    @ColumnInfo(name = "is_online")
    private boolean online;

    @ColumnInfo(name = "synced")
    private boolean synced;

    public FamilyMemberEntity(
            @NonNull String fullName,
            @NonNull String role,
            String phone,
            String email,
            boolean online,
            boolean synced
    ) {
        this.fullName = fullName;
        this.role = role;
        this.ageOrDob = "";
        this.notes = "";
        this.phone = phone;
        this.email = email;
        this.online = online;
        this.synced = synced;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @NonNull
    public String getFullName() {
        return fullName;
    }

    public void setFullName(@NonNull String fullName) {
        this.fullName = fullName;
    }

    @NonNull
    public String getRole() {
        return role;
    }

    public void setRole(@NonNull String role) {
        this.role = role;
    }

    public String getAgeOrDob() {
        return ageOrDob;
    }

    public void setAgeOrDob(String ageOrDob) {
        this.ageOrDob = ageOrDob;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }

    public boolean isSynced() {
        return synced;
    }

    public void setSynced(boolean synced) {
        this.synced = synced;
    }
}
