package com.familygrid.app.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

/**
 * Persists authenticated user session details locally.
 */
public class SessionManager {

    private static final String PREFS_NAME = "familygrid_session";
    private static final String KEY_TOKEN = "auth_token";
    private static final String KEY_FULL_NAME = "user_full_name";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_MOBILE = "user_mobile";
    private static final String KEY_DEFAULT_UNIT = "default_unit";
    private static final String KEY_NOTIFICATIONS = "notifications_enabled";

    private final SharedPreferences prefs;

    public SessionManager(@NonNull Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(String token, String fullName, String email) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_FULL_NAME, fullName)
                .putString(KEY_EMAIL, email)
                .apply();
    }

    public void updateProfile(String fullName, String mobile) {
        prefs.edit()
                .putString(KEY_FULL_NAME, fullName)
                .putString(KEY_MOBILE, mobile)
                .apply();
    }

    public String getMobile() {
        return prefs.getString(KEY_MOBILE, "");
    }

    public String getDefaultUnit() {
        return prefs.getString(KEY_DEFAULT_UNIT, "cm");
    }

    public void setDefaultUnit(String unit) {
        prefs.edit().putString(KEY_DEFAULT_UNIT, unit).apply();
    }

    public boolean isNotificationsEnabled() {
        return prefs.getBoolean(KEY_NOTIFICATIONS, true);
    }

    public void setNotificationsEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public String getFullName() {
        return prefs.getString(KEY_FULL_NAME, "");
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public boolean isLoggedIn() {
        String token = getToken();
        return token != null && !token.isEmpty();
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
