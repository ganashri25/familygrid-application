package com.familygrid.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.familygrid.app.R;
import com.familygrid.app.data.local.SessionManager;
import com.familygrid.app.data.remote.ApiClient;
import com.familygrid.app.data.remote.ApiErrorUtils;
import com.familygrid.app.data.remote.dto.ApiResponse;
import com.familygrid.app.data.remote.dto.AuthData;
import com.familygrid.app.data.remote.dto.ForgotPasswordRequest;
import com.familygrid.app.data.remote.dto.LoginRequest;
import com.familygrid.app.databinding.ActivityLoginBinding;
import com.familygrid.app.databinding.DialogForgotPasswordBinding;
import com.familygrid.app.ui.MainActivity;
import com.familygrid.app.util.NetworkUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * FamilyGrid Login screen connected to the Python backend (/api/v1/auth/*).
 * Supports Email, Password, Show Password toggle, Login, Forgot Password, and Signup.
 */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private SessionManager sessionManager;

    private final ActivityResultLauncher<Intent> signupLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null && binding != null) {
                    String registeredEmail = result.getData().getStringExtra(SignupActivity.EXTRA_REGISTERED_EMAIL);
                    if (registeredEmail != null && !registeredEmail.isEmpty()) {
                        binding.etEmail.setText(registeredEmail);
                        binding.etPassword.setText("");
                        binding.etPassword.requestFocus();
                    }
                    showSuccess("Account created! Enter your password to login.");
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);

        binding.btnSignIn.setOnClickListener(v -> attemptLogin());
        binding.tvForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());
        binding.tvSignup.setOnClickListener(v ->
                signupLauncher.launch(new Intent(LoginActivity.this, SignupActivity.class))
        );
    }

    private void attemptLogin() {
        String email = binding.etEmail.getText() == null
                ? ""
                : binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText() == null
                ? ""
                : binding.etPassword.getText().toString();

        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);

        boolean valid = true;
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError(getString(R.string.error_invalid_email));
            valid = false;
        }
        if (password.length() < 6) {
            binding.tilPassword.setError(getString(R.string.error_invalid_password));
            valid = false;
        }
        if (!valid) {
            return;
        }
        if (!NetworkUtils.isNetworkAvailable(this)) {
            showError(getString(R.string.error_no_internet));
            return;
        }

        setLoading(true, getString(R.string.msg_logging_in));
        ApiClient.getService()
                .login(new LoginRequest(email, password))
                .enqueue(new Callback<ApiResponse<AuthData>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<AuthData>> call,
                                           @NonNull Response<ApiResponse<AuthData>> response) {
                        if (isFinishing() || isDestroyed() || binding == null) {
                            return;
                        }
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            AuthData data = response.body().getData();
                            if (data != null) {
                                sessionManager.saveSession(data.getToken(), data.getFullName(), data.getEmail());
                            }
                            setLoading(false, null);
                            String msg = response.body().getMessage();
                            showSuccess(msg != null && !msg.isEmpty() ? msg : "Login successful.");
                            binding.getRoot().postDelayed(() -> {
                                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                                finish();
                            }, 450L);
                        } else {
                            setLoading(false, null);
                            String err = ApiErrorUtils.parseErrorMessage(response, "Login failed");
                            showError(err);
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

    private void showForgotPasswordDialog() {
        DialogForgotPasswordBinding dialogBinding = DialogForgotPasswordBinding.inflate(getLayoutInflater());
        if (binding.etEmail.getText() != null) {
            dialogBinding.etResetEmail.setText(binding.etEmail.getText().toString().trim());
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.forgot_password_title)
                .setView(dialogBinding.getRoot())
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_send_reset, (dialog, which) -> {
                    String resetEmail = dialogBinding.etResetEmail.getText() == null
                            ? ""
                            : dialogBinding.etResetEmail.getText().toString().trim();
                    if (resetEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(resetEmail).matches()) {
                        showError(getString(R.string.error_invalid_email));
                        return;
                    }
                    sendForgotPasswordRequest(resetEmail);
                })
                .show();
    }

    private void sendForgotPasswordRequest(@NonNull String email) {
        setLoading(true, getString(R.string.msg_sending_reset));
        ApiClient.getService()
                .forgotPassword(new ForgotPasswordRequest(email))
                .enqueue(new Callback<ApiResponse<Void>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<Void>> call,
                                           @NonNull Response<ApiResponse<Void>> response) {
                        if (isFinishing() || isDestroyed() || binding == null) {
                            return;
                        }
                        setLoading(false, null);
                        if (response.isSuccessful() && response.body() != null) {
                            showSuccess(response.body().getMessage());
                        } else {
                            showError(ApiErrorUtils.parseErrorMessage(response, "Could not send reset email"));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<Void>> call,
                                          @NonNull Throwable throwable) {
                        if (isFinishing() || isDestroyed() || binding == null) {
                            return;
                        }
                        setLoading(false, null);
                        showError(getString(R.string.error_network_unreachable));
                    }
                });
    }

    private void setLoading(boolean loading, String message) {
        binding.progressLogin.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnSignIn.setEnabled(!loading);
        binding.tvForgotPassword.setEnabled(!loading);
        binding.tvSignup.setEnabled(!loading);
        binding.etEmail.setEnabled(!loading);
        binding.etPassword.setEnabled(!loading);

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
