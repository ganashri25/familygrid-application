package com.familygrid.app.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class AuthData {

    @SerializedName("token")
    private String token;

    @SerializedName("user_id")
    private long userId;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("email")
    private String email;

    @SerializedName("mobile")
    private String mobile;

    public String getToken() {
        return token;
    }

    public long getUserId() {
        return userId;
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
}
