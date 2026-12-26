package com.familygrid.app.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class SignupRequest {

    @SerializedName("full_name")
    private final String fullName;

    @SerializedName("email")
    private final String email;

    @SerializedName("mobile")
    private final String mobile;

    @SerializedName("password")
    private final String password;

    public SignupRequest(String fullName, String email, String mobile, String password) {
        this.fullName = fullName;
        this.email = email;
        this.mobile = mobile;
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getMobile() {
        return mobile;
    }

    public String getPassword() {
        return password;
    }
}
