package com.familygrid.app.data.remote;

import androidx.annotation.NonNull;

import org.json.JSONObject;

import okhttp3.ResponseBody;
import retrofit2.Response;

/**
 * Extracts user-friendly error messages from backend JSON error bodies.
 */
public final class ApiErrorUtils {

    private ApiErrorUtils() {
    }

    @NonNull
    public static String parseErrorMessage(@NonNull Response<?> response, @NonNull String fallback) {
        try {
            ResponseBody errorBody = response.errorBody();
            if (errorBody != null) {
                String raw = errorBody.string();
                JSONObject json = new JSONObject(raw);
                String msg = json.optString("message", "");
                if (!msg.isEmpty()) {
                    return msg;
                }
            }
        } catch (Exception ignored) {
            // Fall through to generic message
        }
        return fallback + " (HTTP " + response.code() + ")";
    }
}
