package com.familygrid.app.ui.splash;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import androidx.appcompat.app.AppCompatActivity;

import com.familygrid.app.databinding.ActivitySplashBinding;
import com.familygrid.app.ui.auth.LoginActivity;

/**
 * Animated FamilyGrid launch screen that automatically navigates to LoginActivity.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DURATION_MS = 2200L;

    private ActivitySplashBinding binding;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable navigateToLogin = this::openLoginScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        runIntroAnimations();
        handler.postDelayed(navigateToLogin, SPLASH_DURATION_MS);
    }

    private void runIntroAnimations() {
        // Logo: gentle scale + fade-in
        binding.ivSplashLogo.setAlpha(0f);
        binding.ivSplashLogo.setScaleX(0.7f);
        binding.ivSplashLogo.setScaleY(0.7f);
        binding.ivSplashLogo.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(700L)
                .setInterpolator(new OvershootInterpolator(1.2f))
                .start();

        // App name: slide up + fade-in
        binding.tvSplashTitle.setAlpha(0f);
        binding.tvSplashTitle.setTranslationY(32f);
        binding.tvSplashTitle.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(250L)
                .setDuration(600L)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // Coral divider: horizontal expand
        binding.tvSplashDivider.setScaleX(0f);
        binding.tvSplashDivider.animate()
                .scaleX(1f)
                .setStartDelay(500L)
                .setDuration(450L)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // Tagline: slide up + fade-in
        binding.tvSplashTagline.setAlpha(0f);
        binding.tvSplashTagline.setTranslationY(24f);
        binding.tvSplashTagline.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(650L)
                .setDuration(600L)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void openLoginScreen() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(navigateToLogin);
        super.onDestroy();
        binding = null;
    }
}
