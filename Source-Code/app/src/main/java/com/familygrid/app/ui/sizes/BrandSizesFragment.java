package com.familygrid.app.ui.sizes;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.familygrid.app.R;
import com.familygrid.app.data.local.BrandEntity;
import com.familygrid.app.data.local.FamilyMemberEntity;
import com.familygrid.app.data.local.MemberBrandSizeEntity;
import com.familygrid.app.databinding.DialogAddBrandSizeBinding;
import com.familygrid.app.databinding.FragmentBrandSizesBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Main Brand-wise Clothing Size page supporting Member, Brand, Clothing Type,
 * standard sizes (XS, S, M, L, XL, XXL) + Custom Size, Measurement, Date, and Notes.
 */
public class BrandSizesFragment extends Fragment {

    private static final List<String> CLOTHING_TYPES = Arrays.asList(
            "T-Shirt", "Shirt", "Jeans", "Trousers", "Dress", "Kurta", "Jacket", "Hoodie", "Shoes"
    );
    private static final List<String> STANDARD_SIZES = Arrays.asList(
            "XS", "S", "M", "L", "XL", "XXL", "Custom Size"
    );

    private FragmentBrandSizesBinding binding;
    private BrandSizesViewModel viewModel;
    private BrandSizeAdapter adapter;

    private final List<FamilyMemberEntity> members = new ArrayList<>();
    private final List<BrandEntity> brands = new ArrayList<>();
    private final List<MemberBrandSizeEntity> allSizes = new ArrayList<>();
    private final Map<Long, String> memberNames = new HashMap<>();
    private String currentQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBrandSizesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(BrandSizesViewModel.class);

        adapter = new BrandSizeAdapter(new BrandSizeAdapter.Listener() {
            @Override
            public void onEdit(@NonNull MemberBrandSizeEntity entity) {
                showBrandSizeDialog(entity);
            }

            @Override
            public void onDelete(@NonNull MemberBrandSizeEntity entity) {
                showDeleteConfirmation(entity);
            }
        });

        binding.rvBrandSizes.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvBrandSizes.setAdapter(adapter);

        binding.etSearchSize.addTextChangedListener(new TextWatcher() {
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

        viewModel.getMembers().observe(getViewLifecycleOwner(), list -> {
            members.clear();
            memberNames.clear();
            if (list != null) {
                members.addAll(list);
                for (FamilyMemberEntity m : list) {
                    memberNames.put(m.getId(), m.getFullName());
                }
            }
            adapter.setMemberNames(memberNames);
            applyFilter();
        });

        viewModel.getBrands().observe(getViewLifecycleOwner(), list -> {
            brands.clear();
            if (list != null) {
                brands.addAll(list);
            }
        });

        viewModel.getAllBrandSizes().observe(getViewLifecycleOwner(), list -> {
            allSizes.clear();
            if (list != null) {
                allSizes.addAll(list);
            }
            applyFilter();
        });

        View.OnClickListener openAddDialog = v -> {
            if (members.isEmpty()) {
                toast("Add a family member first to save brand sizes.");
                return;
            }
            showBrandSizeDialog(null);
        };
        binding.fabAddBrandSize.setOnClickListener(openAddDialog);
        binding.btnAddNewSize.setOnClickListener(openAddDialog);
    }

    private void applyFilter() {
        if (binding == null) {
            return;
        }
        List<MemberBrandSizeEntity> filtered = new ArrayList<>();
        for (MemberBrandSizeEntity s : allSizes) {
            String memberName = memberNames.get(s.getMemberId());
            if (memberName == null) {
                memberName = "";
            }
            if (currentQuery.isEmpty()
                    || s.getBrandName().toLowerCase(Locale.getDefault()).contains(currentQuery)
                    || s.getItemType().toLowerCase(Locale.getDefault()).contains(currentQuery)
                    || s.getSizeLabel().toLowerCase(Locale.getDefault()).contains(currentQuery)
                    || memberName.toLowerCase(Locale.getDefault()).contains(currentQuery)) {
                filtered.add(s);
            }
        }
        adapter.submitList(filtered);
        if (filtered.isEmpty()) {
            binding.tvEmptyState.setText(allSizes.isEmpty()
                    ? "No brand sizes saved yet. Tap + to add clothing sizes by brand."
                    : "No sizes match \"" + currentQuery + "\".");
            binding.tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            binding.tvEmptyState.setVisibility(View.GONE);
        }
    }

    private void showBrandSizeDialog(@Nullable MemberBrandSizeEntity existing) {
        DialogAddBrandSizeBinding d = DialogAddBrandSizeBinding.inflate(getLayoutInflater());
        boolean isEdit = existing != null;

        // Member dropdown
        List<String> memberLabels = new ArrayList<>();
        int selectedMemberIndex = 0;
        for (int i = 0; i < members.size(); i++) {
            FamilyMemberEntity m = members.get(i);
            memberLabels.add(m.getFullName() + " (" + m.getRole() + ")");
            if (isEdit && m.getId() == existing.getMemberId()) {
                selectedMemberIndex = i;
            }
        }
        final long[] chosenMemberId = {members.isEmpty() ? -1L : members.get(selectedMemberIndex).getId()};
        d.actvSizeMember.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, memberLabels
        ));
        if (!memberLabels.isEmpty()) {
            d.actvSizeMember.setText(memberLabels.get(selectedMemberIndex), false);
        }
        d.actvSizeMember.setOnItemClickListener((parent, view, pos, id) -> {
            if (pos >= 0 && pos < members.size()) {
                chosenMemberId[0] = members.get(pos).getId();
            }
        });

        // Brand autocomplete from user-entered brands
        List<String> brandNames = new ArrayList<>();
        for (BrandEntity b : brands) {
            brandNames.add(b.getName());
        }
        d.etBrandName.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, brandNames
        ));

        // Clothing type dropdown
        d.etItemType.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, CLOTHING_TYPES
        ));

        // Size dropdown: XS, S, M, L, XL, XXL, Custom Size
        d.etSizeLabel.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, STANDARD_SIZES
        ));
        d.etSizeLabel.setOnItemClickListener((parent, view, pos, id) -> {
            String picked = STANDARD_SIZES.get(pos);
            boolean isCustom = "Custom Size".equals(picked);
            d.tilCustomSize.setVisibility(isCustom ? View.VISIBLE : View.GONE);
            if (isCustom) {
                d.etCustomSize.requestFocus();
            }
        });

        String today = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
        d.etRecordedDate.setText(today);

        if (isEdit) {
            d.etBrandName.setText(existing.getBrandName(), false);
            d.etItemType.setText(existing.getItemType(), false);
            if (STANDARD_SIZES.contains(existing.getSizeLabel()) && !"Custom Size".equals(existing.getSizeLabel())) {
                d.etSizeLabel.setText(existing.getSizeLabel(), false);
                d.tilCustomSize.setVisibility(View.GONE);
            } else {
                d.etSizeLabel.setText("Custom Size", false);
                d.tilCustomSize.setVisibility(View.VISIBLE);
                d.etCustomSize.setText(existing.getSizeLabel());
            }
            d.etMeasurement.setText(existing.getMeasurement() == null ? "" : existing.getMeasurement());
            d.etRecordedDate.setText(TextUtils.isEmpty(existing.getRecordedDate()) ? today : existing.getRecordedDate());
            d.etFitNote.setText(existing.getFitNote() == null ? "" : existing.getFitNote());
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(isEdit ? "Edit Brand Size" : getString(R.string.action_add_size))
                .setView(d.getRoot())
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String brand = d.etBrandName.getText() == null ? "" : d.etBrandName.getText().toString().trim();
                    String type = d.etItemType.getText() == null ? "" : d.etItemType.getText().toString().trim();
                    String sizeChoice = d.etSizeLabel.getText() == null ? "" : d.etSizeLabel.getText().toString().trim();
                    String customSize = textOf(d.etCustomSize);
                    String finalSize = "Custom Size".equalsIgnoreCase(sizeChoice) ? customSize : sizeChoice;
                    String measurement = textOf(d.etMeasurement);
                    String date = textOf(d.etRecordedDate);
                    String notes = textOf(d.etFitNote);

                    if (chosenMemberId[0] <= 0L || brand.isEmpty() || finalSize.isEmpty()) {
                        toast("Member, Brand, and Size are required.");
                        return;
                    }
                    String normalizedType = type.isEmpty() ? "Apparel" : type;

                    if (isEdit) {
                        existing.setMemberId(chosenMemberId[0]);
                        existing.setBrandName(brand);
                        existing.setItemType(normalizedType);
                        existing.setSizeLabel(finalSize);
                        existing.setMeasurement(measurement);
                        existing.setRecordedDate(date);
                        existing.setFitNote(notes);
                        viewModel.updateBrandSize(existing);
                        toast("Brand size updated.");
                    } else {
                        MemberBrandSizeEntity entity = new MemberBrandSizeEntity(
                                chosenMemberId[0], brand, normalizedType, finalSize, notes
                        );
                        entity.setMeasurement(measurement);
                        entity.setRecordedDate(date);
                        viewModel.addBrandSize(entity);
                        toast("Brand size saved.");
                    }
                })
                .show();
    }

    private void showDeleteConfirmation(@NonNull MemberBrandSizeEntity entity) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Brand Size")
                .setMessage("Delete " + entity.getBrandName() + " (" + entity.getSizeLabel() + ")?")
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    viewModel.deleteBrandSize(entity);
                    toast("Brand size deleted.");
                })
                .show();
    }

    private String textOf(EditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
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
