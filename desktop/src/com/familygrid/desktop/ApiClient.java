package com.familygrid.desktop;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure Java HTTP client connecting FamilyGrid Desktop to the FastAPI backend.
 * Zero external dependencies. API URL is configurable via FAMILYGRID_API_URL env var.
 */
public final class ApiClient {

    public static final class ApiResult {
        public final int statusCode;
        public final boolean success;
        public final String message;
        public final String rawBody;

        public ApiResult(int statusCode, boolean success, String message, String rawBody) {
            this.statusCode = statusCode;
            this.success = success;
            this.message = message;
            this.rawBody = rawBody;
        }
    }

    private final HttpClient httpClient;
    private String baseUrl;
    private String authToken;
    private String userName = "";
    private String userEmail = "";
    private String userMobile = "";

    public ApiClient() {
        String envUrl = System.getenv("FAMILYGRID_API_URL");
        this.baseUrl = (envUrl != null && !envUrl.isBlank())
                ? envUrl.trim()
                : "http://127.0.0.1:5000/api/v1/";
        if (!this.baseUrl.endsWith("/")) {
            this.baseUrl += "/";
        }
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String url) {
        String normalized = url.trim();
        this.baseUrl = normalized.endsWith("/") ? normalized : normalized + "/";
    }

    public String getAuthToken() { return authToken; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName == null ? "" : userName; }
    public String getUserEmail() { return userEmail; }
    public String getUserMobile() { return userMobile; }
    public void setUserMobile(String userMobile) { this.userMobile = userMobile == null ? "" : userMobile; }

    public void clearSession() {
        this.authToken = null;
        this.userName = "";
        this.userEmail = "";
        this.userMobile = "";
    }

    public ApiResult signup(String fullName, String email, String mobile, String password) {
        String json = "{\"full_name\":" + q(fullName)
                + ",\"email\":" + q(email)
                + ",\"mobile\":" + q(mobile)
                + ",\"password\":" + q(password) + "}";
        return send("POST", "auth/signup", json, false);
    }

    public ApiResult login(String email, String password) {
        String json = "{\"email\":" + q(email)
                + ",\"password\":" + q(password) + "}";
        ApiResult res = send("POST", "auth/login", json, false);
        if (res.success) {
            this.authToken = extractString(res.rawBody, "token");
            this.userName = extractString(res.rawBody, "full_name");
            this.userEmail = extractString(res.rawBody, "email");
            this.userMobile = extractString(res.rawBody, "mobile");
        }
        return res;
    }

    public ApiResult forgotPassword(String email) {
        return send("POST", "auth/forgot-password", "{\"email\":" + q(email) + "}", false);
    }

    public ApiResult logout() {
        ApiResult res = send("POST", "auth/logout", "{}", true);
        clearSession();
        return res;
    }

    public ApiResult getProfile() {
        return send("GET", "users/me", null, true);
    }

    public ApiResult updateProfile(String fullName, String mobile) {
        String json = "{\"full_name\":" + q(fullName) + ",\"mobile\":" + q(mobile) + "}";
        ApiResult res = send("PUT", "users/me", json, true);
        if (res.success) {
            this.userName = fullName;
            this.userMobile = mobile;
        }
        return res;
    }

    public ApiResult getDashboardSummary() {
        return send("GET", "dashboard/summary", null, true);
    }

    public ApiResult deleteAccount() {
        ApiResult res = send("DELETE", "users/me", null, true);
        clearSession();
        return res;
    }

    private ApiResult send(String method, String path, String jsonBody, boolean useAuth) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + path))
                    .timeout(Duration.ofSeconds(15))
                    .header("Accept", "application/json");
            if (useAuth && authToken != null && !authToken.isEmpty()) {
                builder.header("Authorization", "Bearer " + authToken);
            }
            if (jsonBody != null) {
                builder.header("Content-Type", "application/json");
            }
            switch (method) {
                case "POST" -> builder.POST(HttpRequest.BodyPublishers.ofString(jsonBody == null ? "" : jsonBody));
                case "PUT" -> builder.PUT(HttpRequest.BodyPublishers.ofString(jsonBody == null ? "" : jsonBody));
                case "DELETE" -> builder.DELETE();
                default -> builder.GET();
            }

            HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            String body = response.body() == null ? "" : response.body();
            boolean success = response.statusCode() >= 200 && response.statusCode() < 300
                    && body.contains("\"success\":true") || (response.statusCode() >= 200 && response.statusCode() < 300 && body.contains("\"success\": true"));
            String msg = extractString(body, "message");
            if (msg.isEmpty()) {
                msg = success ? "Success" : "Request failed (HTTP " + response.statusCode() + ")";
            }
            return new ApiResult(response.statusCode(), success, msg, body);
        } catch (IOException | InterruptedException e) {
            return new ApiResult(0, false,
                    "Cannot reach Python backend at " + baseUrl + ". Make sure uvicorn is running on port 5000.",
                    "");
        }
    }

    public static String extractString(String json, String key) {
        if (json == null || json.isEmpty()) {
            return "";
        }
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:\\\\.|[^\"])*)\"");
        Matcher m = p.matcher(json);
        if (m.find()) {
            return m.group(1).replace("\\\"", "\"").replace("\\\\", "\\");
        }
        return "";
    }

    public static int extractInt(String json, String key) {
        if (json == null || json.isEmpty()) {
            return 0;
        }
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(\\d+)");
        Matcher m = p.matcher(json);
        if (m.find()) {
            try {
                return Integer.parseInt(m.group(1));
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return 0;
    }

    private static String q(String value) {
        String s = value == null ? "" : value;
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"";
    }
}
