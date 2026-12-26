package com.familygrid.app.data.sync;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkRequest;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.familygrid.app.data.remote.ApiClient;
import com.familygrid.app.data.remote.ApiErrorUtils;
import com.familygrid.app.data.remote.dto.ApiResponse;
import com.familygrid.app.data.remote.dto.DashboardSummaryDto;
import com.familygrid.app.util.NetworkUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Coordinates offline-first Room storage with the FamilyGrid FastAPI backend.
 * - Prevents duplicate concurrent sync runs via AtomicBoolean.
 * - Persists last successful sync timestamp in SharedPreferences.
 * - Listens for network restoration to automatically re-sync when internet returns.
 */
public final class SyncManager {

    public interface SyncListener {
        void onSyncStarted();
        void onSyncSuccess(@NonNull String message, @Nullable DashboardSummaryDto summary);
        void onSyncError(@NonNull String errorMessage, boolean unauthorized);
    }

    private static final String PREFS_NAME = "familygrid_sync";
    private static final String KEY_LAST_SYNC = "last_sync_time";

    private final Context appContext;
    private final SharedPreferences prefs;
    private final AtomicBoolean isSyncing = new AtomicBoolean(false);
    private ConnectivityManager.NetworkCallback networkCallback;

    public SyncManager(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
        this.prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    @NonNull
    public String getLastSyncLabel() {
        return prefs.getString(KEY_LAST_SYNC, "Not synced yet");
    }

    /**
     * Generates a deterministic idempotency key to prevent duplicate records on retry.
     */
    @NonNull
    public static String buildDedupKey(@NonNull String entityType, long localId, @NonNull String label) {
        return entityType.toLowerCase(Locale.ROOT) + ":" + localId + ":" + label.trim().toLowerCase(Locale.ROOT);
    }

    public void syncNow(@NonNull SyncListener listener) {
        if (!NetworkUtils.isNetworkAvailable(appContext)) {
            listener.onSyncError("Offline mode — changes are safely stored locally. Will sync when online.", false);
            return;
        }
        // Prevent duplicate overlapping sync requests
        if (!isSyncing.compareAndSet(false, true)) {
            return;
        }

        listener.onSyncStarted();
        ApiClient.getService().getDashboardSummary()
                .enqueue(new Callback<ApiResponse<DashboardSummaryDto>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<DashboardSummaryDto>> call,
                                           @NonNull Response<ApiResponse<DashboardSummaryDto>> response) {
                        isSyncing.set(false);
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            String stamp = new SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(new Date());
                            prefs.edit().putString(KEY_LAST_SYNC, stamp).apply();
                            listener.onSyncSuccess("Synced with backend at " + stamp + ".", response.body().getData());
                        } else if (response.code() == 401) {
                            listener.onSyncError("Session expired (HTTP 401). Please login again to sync.", true);
                        } else {
                            String err = ApiErrorUtils.parseErrorMessage(response, "Sync failed");
                            listener.onSyncError(err, false);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<DashboardSummaryDto>> call,
                                          @NonNull Throwable throwable) {
                        isSyncing.set(false);
                        listener.onSyncError("Sync error: backend unreachable. Local data remains safe offline.", false);
                    }
                });
    }

    /**
     * Registers a network listener that automatically runs sync when internet connectivity returns.
     */
    public void registerAutoSync(@NonNull SyncListener listener) {
        if (networkCallback != null) {
            return;
        }
        ConnectivityManager cm = (ConnectivityManager) appContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) {
            return;
        }
        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(@NonNull Network network) {
                syncNow(listener);
            }
        };
        try {
            cm.registerNetworkCallback(new NetworkRequest.Builder().build(), networkCallback);
        } catch (Exception ignored) {
            networkCallback = null;
        }
    }

    public void unregisterAutoSync() {
        if (networkCallback == null) {
            return;
        }
        ConnectivityManager cm = (ConnectivityManager) appContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null) {
            try {
                cm.unregisterNetworkCallback(networkCallback);
            } catch (Exception ignored) {
            }
        }
        networkCallback = null;
    }
}
