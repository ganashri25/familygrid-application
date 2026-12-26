package com.familygrid.app.data.remote.dto;

import com.google.gson.annotations.SerializedName;

/**
 * Network DTO for syncing family member profiles with the REST API.
 */
public class MemberDto {

    @SerializedName("id")
    private Long id;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("role")
    private String role;

    @SerializedName("phone")
    private String phone;

    @SerializedName("email")
    private String email;

    @SerializedName("is_online")
    private boolean online;

    public MemberDto(Long id, String fullName, String role, String phone, String email, boolean online) {
        this.id = id;
        this.fullName = fullName;
        this.role = role;
        this.phone = phone;
        this.email = email;
        this.online = online;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getRole() {
        return role;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public boolean isOnline() {
        return online;
    }
}
