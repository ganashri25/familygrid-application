package com.familygrid.app.ui.measurements;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.familygrid.app.R;
import com.familygrid.app.data.local.FamilyMemberEntity;
import com.familygrid.app.data.local.MemberMeasurementEntity;
import com.familygrid.app.databinding.FragmentAddEditMeasurementBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Reusable Add and Edit Measurement page with Member, Measurement Name, Value, Unit, Date, and Notes.
 * Supports Save (Add mode), Update (Edit mode), Cancel, and Delete (with confirmation).
 */
public class AddEditMeasurementFragment extends Fragment {

    public static final String ARG_MEMBER_ID = "member_id";
    public static final String ARG_MEASUREMENT_ID = "measurement_id";

    private static final List<String> PRESET_NAMES = Arrays.asList(
            "Chest", "Waist", "Hip", "Shoulder", "Sleeve", "Inseam", "Neck", "Height", "Weight", "Foot Length"
    );
    private static final List<String> UNIT_OPTIONS = Arrays.asList("cm", "inch", "kg", "lb");

    private FragmentAddEditMeasurementBinding binding;
    private MeasurementsViewModel viewModel;
    private final List<FamilyMemberEntity> members = new ArrayList<>();

    private long selectedMemberId = -1L;
    private long measurementId = -1L;
    private MemberMeasurementEntity existingMeasurement;
    private boolean isEditMode = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAddEditMeasurementBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(MeasurementsViewModel.class);

        if (getArguments() != null) {
            selectedMemberId = getArguments().getLong(ARG_MEMBER_ID, -1L);
            measurementId = getArguments().getLong(ARG_MEASUREMENT_ID, -1L);
        }
        isEditMode = measurementId > 0L;

        setupDropdowns();
        configureModeUI();

        NavController navController = Navigation.findNavController(view);
        binding.btnCancel.setOnClickListener(v -> navController.navigateUp());
        binding.btnSaveOrUpdate.setOnClickListener(v -> saveOrUpdate(navController));
        binding.btnDelete.setOnClickListener(v -> showDeleteConfirmation(navController));

        viewModel.getMembers().observe(getViewLifecycleOwner(), list -> {
            members.clear();
            if (list != null) {
                members.addAll(list);
            }
            populateMemberDropdown();
        });

        if (isEditMode) {
            viewModel.getMeasurementById(measurementId).observe(getViewLifecycleOwner(), entity -> {
                if (entity == null || binding == null) {
                    return;
                }
                existingMeasurement = entity;
                selectedMemberId = entity.getMemberId();
                populateFormFromExisting(entity);
                populateMemberDropdown();
            });
        }
    }

    private void setupDropdowns() {
        binding.actvMeasurementName.setAdapter(new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                PRESET_NAMES
        ));

        binding.actvUnit.setAdapter(new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                UNIT_OPTIONS
        ));
        binding.actvUnit.setText("cm", false);

        String today = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
        binding.etDate.setText(today);
    }

    private void configureModeUI() {
        if (isEditMode) {
            binding.tvFormTitle.setText("Edit Measurement");
            binding.btnSaveOrUpdate.setText("Update");
            binding.btnDelete.setVisibility(View.VISIBLE);
        } else {
            binding.tvFormTitle.setText(R.string.action_add_measurement);
            binding.btnSaveOrUpdate.setText(R.string.action_save);
            binding.btnDelete.setVisibility(View.GONE);
        }
    }

    private void populateMemberDropdown() {
        if (binding == null) {
            return;
        }
        List<String> labels = new ArrayList<>();
        int selectedIndex = -1;
        for (int i = 0; i < members.size(); i++) {
            FamilyMemberEntity m = members.get(i);
            labels.add(m.getFullName() + " (" + m.getRole() + ")");
            if (m.getId() == selectedMemberId) {
                selectedIndex = i;
            }
        }
        binding.actvFormMember.setAdapter(new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                labels
        ));
        binding.actvFormMember.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < members.size()) {
                selectedMemberId = members.get(position).getId();
                binding.tilMember.setError(null);
            }
        });

        if (selectedIndex >= 0) {
            binding.actvFormMember.setText(labels.get(selectedIndex), false);
        } else if (!members.isEmpty() && !isEditMode) {
            selectedMemberId = members.get(0).getId();
            binding.actvFormMember.setText(labels.get(0), false);
        }
    }

    private void populateFormFromExisting(@NonNull MemberMeasurementEntity m) {
        String name = m.getCustomLabel() != null ? m.getCustomLabel() : "";
        String value = m.getCustomValue() != null ? m.getCustomValue() : "";

        // Fallback if this record came from the multi-field dialog
        if (TextUtils.isEmpty(name)) {
            if (!isBlank(m.getChestCm())) { name = "Chest"; value = m.getChestCm(); }
            else if (!isBlank(m.getWaistCm())) { name = "Waist"; value = m.getWaistCm(); }
            else if (!isBlank(m.getHipCm())) { name = "Hip"; value = m.getHipCm(); }
            else if (!isBlank(m.getShoulderCm())) { name = "Shoulder"; value = m.getShoulderCm(); }
            else if (!isBlank(m.getSleeveCm())) { name = "Sleeve"; value = m.getSleeveCm(); }
            else if (!isBlank(m.getInseamCm())) { name = "Inseam"; value = m.getInseamCm(); }
            else if (!isBlank(m.getNeckCm())) { name = "Neck"; value = m.getNeckCm(); }
            else if (!isBlank(m.getHeightCm())) { name = "Height"; value = m.getHeightCm(); }
            else if (!isBlank(m.getWeightKg())) { name = "Weight"; value = m.getWeightKg(); }
            else if (!isBlank(m.getFootLengthCm())) { name = "Foot Length"; value = m.getFootLengthCm(); }
        }

        binding.actvMeasurementName.setText(name, false);
        binding.etValue.setText(value);
        binding.actvUnit.setText(m.getUnit(), false);
        binding.etDate.setText(m.getMeasuredAt());
        binding.etNotes.setText(m.getNotes() == null ? "" : m.getNotes());
    }

    private void saveOrUpdate(@NonNull NavController navController) {
        String name = binding.actvMeasurementName.getText() == null
                ? ""
                : binding.actvMeasurementName.getText().toString().trim();
        String value = textOf(binding.etValue);
        String unit = binding.actvUnit.getText() == null
                ? "cm"
                : binding.actvUnit.getText().toString().trim();
        String date = textOf(binding.etDate);
        String notes = textOf(binding.etNotes);

        binding.tilMember.setError(null);
        binding.tilMeasurementName.setError(null);
        binding.tilValue.setError(null);

        boolean valid = true;
        if (selectedMemberId <= 0L) {
            binding.tilMember.setError("Please select a family member.");
            valid = false;
        }
        if (TextUtils.isEmpty(name)) {
            binding.tilMeasurementName.setError("Please enter measurement name.");
            valid = false;
        }
        if (TextUtils.isEmpty(value)) {
            binding.tilValue.setError("Please enter a value.");
            valid = false;
        }
        if (!valid) {
            return;
        }

        if (isBlank(unit)) {
            unit = "cm";
        }

        if (isEditMode && existingMeasurement != null) {
            existingMeasurement.setMemberId(selectedMemberId);
            existingMeasurement.setCustomLabel(name);
            existingMeasurement.setCustomValue(value);
            existingMeasurement.setUnit(unit);
            existingMeasurement.setMeasuredAt(date);
            existingMeasurement.setNotes(notes);
            viewModel.updateMeasurement(existingMeasurement);
            toast("Measurement updated.");
        } else {
            MemberMeasurementEntity entity = new MemberMeasurementEntity(
                    selectedMemberId,
                    unit,
                    "", "", "", "", "", "", "", "", "", "",
                    name,
                    value,
                    date
            );
            entity.setNotes(notes);
            viewModel.addMeasurement(entity);
            toast("Measurement saved.");
        }

        navController.navigateUp();
    }

    private void showDeleteConfirmation(@NonNull NavController navController) {
        if (existingMeasurement == null) {
            return;
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Measurement")
                .setMessage("Are you sure you want to delete this measurement record?")
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    viewModel.deleteMeasurement(existingMeasurement);
                    toast("Measurement deleted.");
                    navController.navigateUp();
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
