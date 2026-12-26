package com.familygrid.app.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.familygrid.app.R;
import com.familygrid.app.data.local.SessionManager;
import com.familygrid.app.data.remote.ApiClient;
import com.familygrid.app.data.remote.dto.ApiResponse;
import com.familygrid.app.data.remote.dto.DashboardSummaryDto;
import com.familygrid.app.data.sync.SyncManager;
import com.familygrid.app.databinding.FragmentDashboardBinding;
import com.familygrid.app.ui.auth.LoginActivity;
import com.google.android.material.snackbar.Snackbar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private DashboardViewModel viewModel;
    private SessionManager sessionManager;
    private SyncManager syncManager;

    private final SyncManager.SyncListener syncListener = new SyncManager.SyncListener() {
        @Override
        public void onSyncStarted() {
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> setSyncLoading(true, "Syncing with FamilyGrid backend…"));
            }
        }

        @Override
        public void onSyncSuccess(@NonNull String message, @Nullable DashboardSummaryDto s) {
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                if (!isAdded() || binding == null) return;
                setSyncLoading(false, null);
                if (s != null) {
                    binding.tvMemberCount.setText(String.valueOf(s.getFamilyMembers()));
                    binding.tvBrandCount.setText(String.valueOf(s.getBrands()));
                    binding.tvMeasurementCount.setText(String.valueOf(s.getMeasurements()));
                    binding.tvPurchaseCount.setText(String.valueOf(s.getPurchases()));
                }
                showStatus(message, R.color.fg_teal);
            });
        }

        @Override
        public void onSyncError(@NonNull String errorMessage, boolean unauthorized) {
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                if (!isAdded() || binding == null) return;
                setSyncLoading(false, null);
                showStatus(errorMessage, R.color.fg_coral);
                if (unauthorized) {
                    clearSessionAndOpenLogin();
                }
            });
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);
        sessionManager = new SessionManager(requireContext());
        syncManager = new SyncManager(requireContext());
        binding.tvSyncStatus.setText("Offline-first Room ready • Last sync: " + syncManager.getLastSyncLabel());
        syncManager.registerAutoSync(syncListener);

        // Personalized welcome message
        String userName = sessionManager.getFullName();
        if (userName != null && !userName.trim().isEmpty()) {
            binding.tvWelcomeTitle.setText("Welcome back, " + userName.trim() + "!");
        } else {
            binding.tvWelcomeTitle.setText(R.string.dashboard_title);
        }

        // Offline-first counts from Room
        viewModel.getMemberCount().observe(getViewLifecycleOwner(), count ->
                binding.tvMemberCount.setText(String.valueOf(count == null ? 0 : count)));
        viewModel.getBrandCount().observe(getViewLifecycleOwner(), count ->
                binding.tvBrandCount.setText(String.valueOf(count == null ? 0 : count)));
        viewModel.getPurchaseCount().observe(getViewLifecycleOwner(), count -> {
            int c = count == null ? 0 : count;
            binding.tvPurchaseCount.setText(String.valueOf(c));
            binding.tvRecentPurchasesInfo.setText(
                    c == 0
                            ? getString(R.string.recent_purchases_empty)
                            : c + " purchase(s) saved. Tap here to view Purchase History."
            );
        });

        // Quick Action buttons — each opens its dedicated page
        NavController navController = Navigation.findNavController(view);
        binding.btnQuickAddMember.setOnClickListener(v -> navController.navigate(R.id.addMemberFragment));
        binding.btnQuickAddMeasurement.setOnClickListener(v -> navController.navigate(R.id.measurementsFragment));
        binding.btnQuickAddBrand.setOnClickListener(v -> navController.navigate(R.id.brandsFragment));
        binding.btnQuickAddSize.setOnClickListener(v -> navController.navigate(R.id.brandSizesFragment));
        binding.tvRecentPurchasesInfo.setOnClickListener(v -> navController.navigate(R.id.purchasesFragment));
        binding.btnOpenNotes.setOnClickListener(v -> navController.navigate(R.id.notesFragment));
        binding.btnOpenSettings.setOnClickListener(v -> navController.navigate(R.id.settingsFragment));

        // Sync & Logout buttons
        binding.btnSyncNow.setOnClickListener(v -> fetchBackendSummary());
        binding.btnLogout.setOnClickListener(v -> performLogout());
    }

    private void fetchBackendSummary() {
        syncManager.syncNow(syncListener);
    }

    private void performLogout() {
        setSyncLoading(true, "Signing out…");
        ApiClient.getService().logout().enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Void>> call,
                                   @NonNull Response<ApiResponse<Void>> response) {
                clearSessionAndOpenLogin();
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Void>> call,
                                  @NonNull Throwable throwable) {
                clearSessionAndOpenLogin();
            }
        });
    }

    private void clearSessionAndOpenLogin() {
        if (!isAdded()) {
            return;
        }
        sessionManager.clear();
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void setSyncLoading(boolean loading, @Nullable String message) {
        if (binding == null) {
            return;
        }
        binding.progressSync.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnSyncNow.setEnabled(!loading);
        binding.btnLogout.setEnabled(!loading);
        if (message != null) {
            binding.tvSyncStatus.setText(message);
            binding.tvSyncStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.fg_navy));
        }
    }

    private void showStatus(@NonNull String message, int colorRes) {
        if (binding == null || !isAdded()) {
            return;
        }
        int color = ContextCompat.getColor(requireContext(), colorRes);
        binding.tvSyncStatus.setText(message);
        binding.tvSyncStatus.setTextColor(color);
        Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG)
                .setBackgroundTint(color)
                .setTextColor(ContextCompat.getColor(requireContext(), R.color.fg_white))
                .show();
    }

    @Override
    public void onDestroyView() {
        if (syncManager != null) {
            syncManager.unregisterAutoSync();
        }
        super.onDestroyView();
        binding = null;
    }
}
