package com.familygrid.app.data.remote.dto;

import com.google.gson.annotations.SerializedName;

/**
 * Matches GET /api/v1/users/me response data from the FastAPI backend.
 */
public class UserProfileDto {

    @SerializedName("user_id")
    private long userId;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("email")
    private String email;

    @SerializedName("mobile")
    private String mobile;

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
