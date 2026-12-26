package com.familygrid.app.data.remote;

import com.familygrid.app.data.remote.dto.ApiResponse;
import com.familygrid.app.data.remote.dto.AuthData;
import com.familygrid.app.data.remote.dto.DashboardSummaryDto;
import com.familygrid.app.data.remote.dto.ForgotPasswordRequest;
import com.familygrid.app.data.remote.dto.LoginRequest;
import com.familygrid.app.data.remote.dto.MemberDto;
import com.familygrid.app.data.remote.dto.SignupRequest;
import com.familygrid.app.data.remote.dto.UserProfileDto;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;

/**
 * Retrofit contract for the FamilyGrid FastAPI backend (/api/v1).
 */
public interface FamilyGridApiService {

    @GET("health")
    Call<ApiResponse<Map<String, String>>> health();

    @POST("auth/login")
    Call<ApiResponse<AuthData>> login(@Body LoginRequest request);

    @POST("auth/signup")
    Call<ApiResponse<AuthData>> signup(@Body SignupRequest request);

    @POST("auth/logout")
    Call<ApiResponse<Void>> logout();

    @POST("auth/forgot-password")
    Call<ApiResponse<Void>> forgotPassword(@Body ForgotPasswordRequest request);

    @GET("users/me")
    Call<ApiResponse<UserProfileDto>> getProfile();

    @DELETE("users/me")
    Call<ApiResponse<Void>> deleteAccount();

    @GET("dashboard/summary")
    Call<ApiResponse<DashboardSummaryDto>> getDashboardSummary();

    @GET("members")
    Call<ApiResponse<List<MemberDto>>> fetchMembers();

    @POST("members/sync")
    Call<ApiResponse<List<MemberDto>>> syncMembers(@Body List<MemberDto> members);
}
