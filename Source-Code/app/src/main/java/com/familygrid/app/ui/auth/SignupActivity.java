package com.familygrid.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.familygrid.app.R;
import com.familygrid.app.data.remote.ApiClient;
import com.familygrid.app.data.remote.ApiErrorUtils;
import com.familygrid.app.data.remote.dto.ApiResponse;
import com.familygrid.app.data.remote.dto.AuthData;
import com.familygrid.app.data.remote.dto.SignupRequest;
import com.familygrid.app.databinding.ActivitySignupBinding;
import com.familygrid.app.util.NetworkUtils;
import com.google.android.material.snackbar.Snackbar;

import java.util.regex.Pattern;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * FamilyGrid Signup screen connected to the Python backend (/api/v1/auth/signup).
 * Collects Name, Email, Mobile, Password, and Confirm Password, validates all fields,
 * and returns to LoginActivity so the user can login normally after signup.
 */
public class SignupActivity extends AppCompatActivity {

    public static final String EXTRA_REGISTERED_EMAIL = "extra_registered_email";
    private static final Pattern MOBILE_PATTERN = Pattern.compile("^\\+?[0-9]{10,15}$");

    private ActivitySignupBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnCreateAccount.setOnClickListener(v -> attemptSignup());
        binding.tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void attemptSignup() {
        String fullName = textOf(binding.etFullName);
        String email = textOf(binding.etEmail);
        String rawMobile = textOf(binding.etMobile);
        String mobile = rawMobile.replaceAll("[\\s\\-()]", "");
        String password = binding.etPassword.getText() == null ? "" : binding.etPassword.getText().toString();
        String confirm = binding.etConfirmPassword.getText() == null ? "" : binding.etConfirmPassword.getText().toString();

        binding.tilFullName.setError(null);
        binding.tilEmail.setError(null);
        binding.tilMobile.setError(null);
        binding.tilPassword.setError(null);
        binding.tilConfirmPassword.setError(null);

        boolean valid = true;
        if (fullName.length() < 2) {
            binding.tilFullName.setError(getString(R.string.error_invalid_name));
            valid = false;
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError(getString(R.string.error_invalid_email));
            valid = false;
        }
        if (!MOBILE_PATTERN.matcher(mobile).matches()) {
            binding.tilMobile.setError(getString(R.string.error_invalid_mobile));
            valid = false;
        }
        if (password.length() < 6) {
            binding.tilPassword.setError(getString(R.string.error_invalid_password));
            valid = false;
        }
        if (!confirm.equals(password)) {
            binding.tilConfirmPassword.setError(getString(R.string.error_password_mismatch));
            valid = false;
        }
        if (!valid) {
            return;
        }
        if (!NetworkUtils.isNetworkAvailable(this)) {
            showError(getString(R.string.error_no_internet));
            return;
        }

        setLoading(true, getString(R.string.msg_creating_account));
        ApiClient.getService()
                .signup(new SignupRequest(fullName, email, mobile, password))
                .enqueue(new Callback<ApiResponse<AuthData>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<AuthData>> call,
                                           @NonNull Response<ApiResponse<AuthData>> response) {
                        if (isFinishing() || isDestroyed() || binding == null) {
                            return;
                        }
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            setLoading(false, null);
                            String msg = response.body().getMessage();
                            showSuccess(msg != null && !msg.isEmpty()
                                    ? msg
                                    : "Account created successfully. Please login to continue.");
                            binding.getRoot().postDelayed(() -> {
                                Intent resultIntent = new Intent();
                                resultIntent.putExtra(EXTRA_REGISTERED_EMAIL, email);
                                setResult(RESULT_OK, resultIntent);
                                finish();
                            }, 700L);
                        } else {
                            setLoading(false, null);
                            showError(ApiErrorUtils.parseErrorMessage(response, "Signup failed"));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<AuthData>> call,
                                          @NonNull Throwable throwable) {
                        if (isFinishing() || isDestroyed() || binding == null) {
                            return;
                        }
                        setLoading(false, null);
                        showError(getString(R.string.error_network_unreachable));
                    }
                });
    }

    private String textOf(android.widget.EditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private void setLoading(boolean loading, String message) {
        binding.progressSignup.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnCreateAccount.setEnabled(!loading);
        binding.tvBackToLogin.setEnabled(!loading);
        binding.etFullName.setEnabled(!loading);
        binding.etEmail.setEnabled(!loading);
        binding.etMobile.setEnabled(!loading);
        binding.etPassword.setEnabled(!loading);
        binding.etConfirmPassword.setEnabled(!loading);

        if (message != null) {
            binding.tvStatusMessage.setText(message);
            binding.tvStatusMessage.setTextColor(ContextCompat.getColor(this, R.color.fg_navy));
            binding.tvStatusMessage.setVisibility(View.VISIBLE);
        }
    }

    private void showSuccess(@NonNull String message) {
        binding.tvStatusMessage.setText(message);
        binding.tvStatusMessage.setTextColor(ContextCompat.getColor(this, R.color.fg_teal));
        binding.tvStatusMessage.setVisibility(View.VISIBLE);
        Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG)
                .setBackgroundTint(ContextCompat.getColor(this, R.color.fg_teal))
                .setTextColor(ContextCompat.getColor(this, R.color.fg_white))
                .show();
    }

    private void showError(@NonNull String message) {
        binding.tvStatusMessage.setText(message);
        binding.tvStatusMessage.setTextColor(ContextCompat.getColor(this, R.color.fg_error));
        binding.tvStatusMessage.setVisibility(View.VISIBLE);
        Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG)
                .setBackgroundTint(ContextCompat.getColor(this, R.color.fg_coral))
                .setTextColor(ContextCompat.getColor(this, R.color.fg_white))
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
