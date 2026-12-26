package com.familygrid.app.ui.brands;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.familygrid.app.R;
import com.familygrid.app.data.local.BrandEntity;
import com.familygrid.app.databinding.DialogAddBrandBinding;
import com.familygrid.app.databinding.FragmentBrandsBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Private user-managed Brands page with Add, View, Edit, live Search, and Delete (with confirmation).
 * No sample brands are forced or pre-seeded.
 */
public class BrandsFragment extends Fragment {

    private FragmentBrandsBinding binding;
    private BrandsViewModel viewModel;
    private BrandAdapter adapter;
    private final List<BrandEntity> allBrands = new ArrayList<>();
    private String currentQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBrandsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(BrandsViewModel.class);

        adapter = new BrandAdapter(new BrandAdapter.Listener() {
            @Override
            public void onView(@NonNull BrandEntity brand) {
                showViewBrandDialog(brand);
            }

            @Override
            public void onEdit(@NonNull BrandEntity brand) {
                showBrandFormDialog(brand);
            }

            @Override
            public void onDelete(@NonNull BrandEntity brand) {
                showDeleteConfirmation(brand);
            }
        });

        binding.rvBrands.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvBrands.setAdapter(adapter);

        binding.etSearchBrand.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s == null ? "" : s.toString().trim().toLowerCase(Locale.getDefault());
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        viewModel.getBrands().observe(getViewLifecycleOwner(), brands -> {
            allBrands.clear();
            if (brands != null) {
                allBrands.addAll(brands);
            }
            applyFilter();
        });

        binding.fabAddBrand.setOnClickListener(v -> showBrandFormDialog(null));
    }

    private void applyFilter() {
        if (binding == null) {
            return;
        }
        List<BrandEntity> filtered = new ArrayList<>();
        for (BrandEntity b : allBrands) {
            if (currentQuery.isEmpty()
                    || b.getName().toLowerCase(Locale.getDefault()).contains(currentQuery)
                    || (b.getCategory() != null && b.getCategory().toLowerCase(Locale.getDefault()).contains(currentQuery))) {
                filtered.add(b);
            }
        }
        adapter.submitList(filtered);
        if (filtered.isEmpty()) {
            binding.tvEmptyState.setText(allBrands.isEmpty()
                    ? "No brands added yet. Tap + to add your own clothing brands."
                    : "No brands match \"" + currentQuery + "\".");
            binding.tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            binding.tvEmptyState.setVisibility(View.GONE);
        }
    }

    private void showViewBrandDialog(@NonNull BrandEntity brand) {
        StringBuilder details = new StringBuilder();
        details.append("Category: ").append(
                isBlank(brand.getCategory()) ? "Not specified" : brand.getCategory()
        ).append("\n");
        details.append("Notes: ").append(
                isBlank(brand.getNotes()) ? "None" : brand.getNotes()
        );

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(brand.getName())
                .setMessage(details.toString())
                .setNeutralButton(R.string.action_delete, (d, w) -> showDeleteConfirmation(brand))
                .setNegativeButton(R.string.action_edit, (d, w) -> showBrandFormDialog(brand))
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private void showBrandFormDialog(@Nullable BrandEntity existing) {
        DialogAddBrandBinding d = DialogAddBrandBinding.inflate(getLayoutInflater());
        boolean isEdit = existing != null;
        if (isEdit) {
            d.etBrandName.setText(existing.getName());
            d.etBrandCategory.setText(existing.getCategory());
            d.etBrandNotes.setText(existing.getNotes());
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(isEdit ? "Edit Brand" : getString(R.string.action_add_brand))
                .setView(d.getRoot())
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String name = textOf(d.etBrandName);
                    String category = textOf(d.etBrandCategory);
                    String notes = textOf(d.etBrandNotes);
                    if (TextUtils.isEmpty(name)) {
                        toast("Please enter a brand name.");
                        return;
                    }
                    if (isEdit) {
                        viewModel.updateBrand(existing, name, category, notes);
                        toast("Brand updated.");
                    } else {
                        viewModel.addBrand(name, category, notes);
                        toast("Brand added.");
                    }
                })
                .show();
    }

    private void showDeleteConfirmation(@NonNull BrandEntity brand) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Brand")
                .setMessage("Are you sure you want to delete \"" + brand.getName() + "\"?")
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    viewModel.deleteBrand(brand);
                    toast(brand.getName() + " deleted.");
                })
                .show();
    }

    private String textOf(EditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private void toast(String msg) {
        if (binding != null) {
            Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
