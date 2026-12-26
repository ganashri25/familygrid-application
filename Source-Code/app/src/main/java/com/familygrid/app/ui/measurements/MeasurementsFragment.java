package com.familygrid.app.ui.measurements;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.familygrid.app.R;
import com.familygrid.app.data.local.FamilyMemberEntity;
import com.familygrid.app.data.local.MemberMeasurementEntity;
import com.familygrid.app.databinding.DialogAddMeasurementBinding;
import com.familygrid.app.databinding.FragmentMeasurementsBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Full Measurements page per family member supporting Chest, Waist, Hip, Shoulder,
 * Sleeve, Inseam, Neck, Height, Weight, Foot Length, and Custom measurements with cm/inch units.
 */
public class MeasurementsFragment extends Fragment {

    private FragmentMeasurementsBinding binding;
    private MeasurementsViewModel viewModel;
    private MeasurementAdapter adapter;
    private final List<FamilyMemberEntity> members = new ArrayList<>();
    private long selectedMemberId = -1L;
    private LiveData<List<MemberMeasurementEntity>> currentMeasurementsLiveData;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMeasurementsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(MeasurementsViewModel.class);

        adapter = new MeasurementAdapter(new MeasurementAdapter.Listener() {
            @Override
            public void onEdit(@NonNull MemberMeasurementEntity measurement) {
                Bundle args = new Bundle();
                args.putLong(AddEditMeasurementFragment.ARG_MEMBER_ID, measurement.getMemberId());
                args.putLong(AddEditMeasurementFragment.ARG_MEASUREMENT_ID, measurement.getId());
                if (getView() != null) {
                    androidx.navigation.Navigation.findNavController(getView())
                            .navigate(R.id.addEditMeasurementFragment, args);
                }
            }

            @Override
            public void onDelete(@NonNull MemberMeasurementEntity measurement) {
                showDeleteConfirmation(measurement);
            }
        });

        binding.rvMeasurements.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvMeasurements.setAdapter(adapter);

        viewModel.getMembers().observe(getViewLifecycleOwner(), list -> {
            members.clear();
            if (list != null) {
                members.addAll(list);
            }
            setupMemberDropdown();
        });

        binding.fabAddMeasurement.setOnClickListener(v -> {
            if (selectedMemberId <= 0L) {
                toast("Please add/select a family member first.");
                return;
            }
            Bundle args = new Bundle();
            args.putLong(AddEditMeasurementFragment.ARG_MEMBER_ID, selectedMemberId);
            androidx.navigation.Navigation.findNavController(v)
                    .navigate(R.id.addEditMeasurementFragment, args);
        });
    }

    private void setupMemberDropdown() {
        if (binding == null) {
            return;
        }
        List<String> names = new ArrayList<>();
        for (FamilyMemberEntity m : members) {
            names.add(m.getFullName() + " (" + m.getRole() + ")");
        }

        ArrayAdapter<String> dropdownAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                names
        );
        binding.actvMember.setAdapter(dropdownAdapter);

        binding.actvMember.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < members.size()) {
                selectMember(members.get(position).getId());
            }
        });

        if (members.isEmpty()) {
            selectedMemberId = -1L;
            adapter.submitList(new ArrayList<>());
            binding.tvEmptyState.setText("Add a family member first to record measurements.");
            binding.tvEmptyState.setVisibility(View.VISIBLE);
        } else if (selectedMemberId <= 0L) {
            binding.actvMember.setText(names.get(0), false);
            selectMember(members.get(0).getId());
        }
    }

    private void selectMember(long memberId) {
        selectedMemberId = memberId;
        if (currentMeasurementsLiveData != null) {
            currentMeasurementsLiveData.removeObservers(getViewLifecycleOwner());
        }
        currentMeasurementsLiveData = viewModel.getMeasurementsForMember(memberId);
        currentMeasurementsLiveData.observe(getViewLifecycleOwner(), list -> {
            if (binding == null) {
                return;
            }
            List<MemberMeasurementEntity> safeList = list == null ? new ArrayList<>() : list;
            adapter.submitList(safeList);
            binding.tvEmptyState.setText("No measurements for this member yet. Tap + to add one.");
            binding.tvEmptyState.setVisibility(safeList.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void showMeasurementDialog(@Nullable MemberMeasurementEntity existing) {
        DialogAddMeasurementBinding d = DialogAddMeasurementBinding.inflate(getLayoutInflater());
        boolean isEdit = existing != null;

        if (isEdit) {
            if ("inch".equalsIgnoreCase(existing.getUnit())) {
                d.rbInch.setChecked(true);
            } else {
                d.rbCm.setChecked(true);
            }
            d.etChest.setText(existing.getChestCm());
            d.etWaist.setText(existing.getWaistCm());
            d.etHip.setText(existing.getHipCm());
            d.etShoulder.setText(existing.getShoulderCm());
            d.etSleeve.setText(existing.getSleeveCm());
            d.etInseam.setText(existing.getInseamCm());
            d.etNeck.setText(existing.getNeckCm());
            d.etHeight.setText(existing.getHeightCm());
            d.etWeight.setText(existing.getWeightKg());
            d.etFootLength.setText(existing.getFootLengthCm());
            d.etCustomLabel.setText(existing.getCustomLabel());
            d.etCustomValue.setText(existing.getCustomValue());
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(isEdit ? "Edit Measurement" : getString(R.string.action_add_measurement))
                .setView(d.getRoot())
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String unit = d.rbInch.isChecked() ? "inch" : "cm";
                    String today = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());

                    if (isEdit) {
                        existing.setUnit(unit);
                        existing.setChestCm(textOf(d.etChest));
                        existing.setWaistCm(textOf(d.etWaist));
                        existing.setHipCm(textOf(d.etHip));
                        existing.setShoulderCm(textOf(d.etShoulder));
                        existing.setSleeveCm(textOf(d.etSleeve));
                        existing.setInseamCm(textOf(d.etInseam));
                        existing.setNeckCm(textOf(d.etNeck));
                        existing.setHeightCm(textOf(d.etHeight));
                        existing.setWeightKg(textOf(d.etWeight));
                        existing.setFootLengthCm(textOf(d.etFootLength));
                        existing.setCustomLabel(textOf(d.etCustomLabel));
                        existing.setCustomValue(textOf(d.etCustomValue));
                        viewModel.updateMeasurement(existing);
                        toast("Measurement updated.");
                    } else {
                        viewModel.addMeasurement(new MemberMeasurementEntity(
                                selectedMemberId,
                                unit,
                                textOf(d.etHeight),
                                textOf(d.etWeight),
                                textOf(d.etChest),
                                textOf(d.etWaist),
                                textOf(d.etHip),
                                textOf(d.etShoulder),
                                textOf(d.etSleeve),
                                textOf(d.etInseam),
                                textOf(d.etNeck),
                                textOf(d.etFootLength),
                                textOf(d.etCustomLabel),
                                textOf(d.etCustomValue),
                                today
                        ));
                        toast("Measurement added.");
                    }
                })
                .show();
    }

    private void showDeleteConfirmation(@NonNull MemberMeasurementEntity measurement) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Measurement")
                .setMessage("Are you sure you want to delete this measurement record?")
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    viewModel.deleteMeasurement(measurement);
                    toast("Measurement deleted.");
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
