package com.familygrid.app.data.remote;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.familygrid.app.BuildConfig;
import com.familygrid.app.data.local.SessionManager;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Singleton Retrofit + OkHttp client configured from BuildConfig.API_BASE_URL.
 * Automatically attaches Bearer tokens from SessionManager without hard-coding secrets.
 */
public final class ApiClient {

    private static volatile FamilyGridApiService apiService;
    private static volatile SessionManager sessionManager;
    private static volatile String configuredBaseUrl = BuildConfig.API_BASE_URL;

    private ApiClient() {
    }

    public static void init(@NonNull Context context) {
        if (sessionManager == null) {
            synchronized (ApiClient.class) {
                if (sessionManager == null) {
                    sessionManager = new SessionManager(context.getApplicationContext());
                }
            }
        }
    }

    /**
     * Allows overriding the API base URL at runtime (for example in a dev settings dialog).
     */
    public static synchronized void setBaseUrl(@NonNull String baseUrl) {
        String normalized = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
        if (!normalized.equals(configuredBaseUrl)) {
            configuredBaseUrl = normalized;
            apiService = null;
        }
    }

    @NonNull
    public static String getBaseUrl() {
        return configuredBaseUrl;
    }

    @NonNull
    public static FamilyGridApiService getService() {
        if (apiService == null) {
            synchronized (ApiClient.class) {
                if (apiService == null) {
                    HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
                    logging.setLevel(BuildConfig.DEBUG
                            ? HttpLoggingInterceptor.Level.BASIC
                            : HttpLoggingInterceptor.Level.NONE);

                    OkHttpClient httpClient = new OkHttpClient.Builder()
                            .connectTimeout(15, TimeUnit.SECONDS)
                            .readTimeout(20, TimeUnit.SECONDS)
                            .writeTimeout(20, TimeUnit.SECONDS)
                            .addInterceptor(chain -> {
                                Request original = chain.request();
                                Request.Builder builder = original.newBuilder()
                                        .header("Accept", "application/json");
                                String token = getActiveToken();
                                if (token != null && !token.isEmpty()) {
                                    builder.header("Authorization", "Bearer " + token);
                                }
                                return chain.proceed(builder.build());
                            })
                            .addInterceptor(logging)
                            .build();

                    Retrofit retrofit = new Retrofit.Builder()
                            .baseUrl(configuredBaseUrl)
                            .client(httpClient)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();

                    apiService = retrofit.create(FamilyGridApiService.class);
                }
            }
        }
        return apiService;
    }

    @Nullable
    private static String getActiveToken() {
        return sessionManager != null ? sessionManager.getToken() : null;
    }
}
