package com.familygrid.app.ui.family;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.familygrid.app.R;
import com.familygrid.app.data.local.FamilyMemberEntity;
import com.familygrid.app.data.local.MemberBrandSizeEntity;
import com.familygrid.app.data.local.MemberMeasurementEntity;
import com.familygrid.app.data.local.MemberPurchaseEntity;
import com.familygrid.app.databinding.DialogAddBrandSizeBinding;
import com.familygrid.app.databinding.DialogAddMemberBinding;
import com.familygrid.app.databinding.DialogAddMeasurementBinding;
import com.familygrid.app.databinding.DialogAddPurchaseBinding;
import com.familygrid.app.databinding.FragmentMemberProfileBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Detailed member profile displaying member info, measurements, brand sizes, and purchase history,
 * with working Edit, Add Measurement, Add Brand Size, Add Purchase, and Delete actions.
 */
public class MemberProfileFragment extends Fragment {

    public static final String ARG_MEMBER_ID = "member_id";

    private FragmentMemberProfileBinding binding;
    private MemberProfileViewModel viewModel;
    private long memberId;
    private FamilyMemberEntity currentMember;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMemberProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(MemberProfileViewModel.class);
        memberId = getArguments() != null ? getArguments().getLong(ARG_MEMBER_ID, -1L) : -1L;

        if (memberId <= 0L) {
            Navigation.findNavController(view).navigateUp();
            return;
        }

        observeProfileData();

        binding.btnProfileEdit.setOnClickListener(v -> showEditMemberDialog());
        binding.btnProfileDelete.setOnClickListener(v -> showDeleteConfirmation());
        binding.btnAddMeasurement.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putLong(com.familygrid.app.ui.measurements.AddEditMeasurementFragment.ARG_MEMBER_ID, memberId);
            Navigation.findNavController(v).navigate(R.id.addEditMeasurementFragment, args);
        });
        binding.btnAddBrandSize.setOnClickListener(v -> showAddBrandSizeDialog());
        binding.btnAddPurchase.setOnClickListener(v -> showAddPurchaseDialog());
    }

    private void observeProfileData() {
        viewModel.getMember(memberId).observe(getViewLifecycleOwner(), member -> {
            if (member == null || binding == null) {
                return;
            }
            currentMember = member;
            binding.tvProfileName.setText(member.getFullName());
            binding.tvProfileRole.setText(member.getRole());

            StringBuilder meta = new StringBuilder();
            if (!isBlank(member.getAgeOrDob())) {
                meta.append("Age / DOB: ").append(member.getAgeOrDob()).append("\n");
            }
            if (!isBlank(member.getPhone())) {
                meta.append("Phone: ").append(member.getPhone()).append("\n");
            }
            if (!isBlank(member.getEmail())) {
                meta.append("Email: ").append(member.getEmail()).append("\n");
            }
            if (!isBlank(member.getNotes())) {
                meta.append("Notes: ").append(member.getNotes());
            }
            String text = meta.toString().trim();
            binding.tvProfileMeta.setText(text.isEmpty() ? "Tap Edit to add contact info, age/DOB, or notes." : text);
        });

        viewModel.getMeasurements(memberId).observe(getViewLifecycleOwner(), list -> {
            if (binding == null) {
                return;
            }
            if (list == null || list.isEmpty()) {
                binding.tvMeasurementsList.setText("No measurements recorded yet.");
                return;
            }
            StringBuilder sb = new StringBuilder();
            for (MemberMeasurementEntity m : list) {
                String u = m.getUnit();
                sb.append("• ").append(isBlank(m.getMeasuredAt()) ? "Saved" : m.getMeasuredAt())
                        .append(" (").append(u).append("): ");
                if (!isBlank(m.getChestCm())) sb.append("Chest ").append(m.getChestCm()).append(" ").append(u).append(", ");
                if (!isBlank(m.getWaistCm())) sb.append("Waist ").append(m.getWaistCm()).append(" ").append(u).append(", ");
                if (!isBlank(m.getHipCm())) sb.append("Hip ").append(m.getHipCm()).append(" ").append(u).append(", ");
                if (!isBlank(m.getShoulderCm())) sb.append("Shoulder ").append(m.getShoulderCm()).append(" ").append(u).append(", ");
                if (!isBlank(m.getSleeveCm())) sb.append("Sleeve ").append(m.getSleeveCm()).append(" ").append(u).append(", ");
                if (!isBlank(m.getInseamCm())) sb.append("Inseam ").append(m.getInseamCm()).append(" ").append(u).append(", ");
                if (!isBlank(m.getNeckCm())) sb.append("Neck ").append(m.getNeckCm()).append(" ").append(u).append(", ");
                if (!isBlank(m.getHeightCm())) sb.append("Height ").append(m.getHeightCm()).append(" ").append(u).append(", ");
                if (!isBlank(m.getWeightKg())) sb.append("Weight ").append(m.getWeightKg()).append(" kg, ");
                if (!isBlank(m.getFootLengthCm())) sb.append("Foot ").append(m.getFootLengthCm()).append(" ").append(u).append(", ");
                if (!isBlank(m.getCustomValue())) {
                    String label = isBlank(m.getCustomLabel()) ? "Custom" : m.getCustomLabel();
                    sb.append(label).append(" ").append(m.getCustomValue()).append(" ").append(u);
                }
                String line = sb.toString().replaceAll(",\\s*$", "");
                sb.setLength(0);
                sb.append(line).append("\n");
            }
            binding.tvMeasurementsList.setText(sb.toString().trim());
        });

        viewModel.getBrandSizes(memberId).observe(getViewLifecycleOwner(), list -> {
            if (binding == null) {
                return;
            }
            if (list == null || list.isEmpty()) {
                binding.tvBrandSizesList.setText("No brand sizes saved yet.");
                return;
            }
            StringBuilder sb = new StringBuilder();
            for (MemberBrandSizeEntity b : list) {
                sb.append("• ").append(b.getBrandName())
                        .append(" — ").append(b.getItemType())
                        .append(": Size ").append(b.getSizeLabel());
                if (!isBlank(b.getFitNote())) {
                    sb.append(" (").append(b.getFitNote()).append(")");
                }
                sb.append("\n");
            }
            binding.tvBrandSizesList.setText(sb.toString().trim());
        });

        viewModel.getPurchases(memberId).observe(getViewLifecycleOwner(), list -> {
            if (binding == null) {
                return;
            }
            if (list == null || list.isEmpty()) {
                binding.tvPurchasesList.setText("No purchases recorded yet.");
                return;
            }
            StringBuilder sb = new StringBuilder();
            for (MemberPurchaseEntity p : list) {
                sb.append("• ").append(p.getBrandName()).append(" ").append(p.getItemName())
                        .append(" (Size ").append(p.getSizeLabel()).append(")");
                if (!isBlank(p.getPrice())) {
                    sb.append(" — ₹").append(p.getPrice());
                }
                if (!isBlank(p.getPurchasedAt())) {
                    sb.append(" • ").append(p.getPurchasedAt());
                }
                sb.append("\n");
            }
            binding.tvPurchasesList.setText(sb.toString().trim());
        });
    }

    private void showEditMemberDialog() {
        if (currentMember == null) {
            return;
        }
        DialogAddMemberBinding d = DialogAddMemberBinding.inflate(getLayoutInflater());
        d.etName.setText(currentMember.getFullName());
        d.etRole.setText(currentMember.getRole());
        d.etPhone.setText(currentMember.getPhone());
        d.etEmail.setText(currentMember.getEmail());

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.edit_member)
                .setView(d.getRoot())
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String name = textOf(d.etName);
                    if (TextUtils.isEmpty(name)) {
                        toast("Name is required.");
                        return;
                    }
                    String role = textOf(d.etRole);
                    currentMember.setFullName(name);
                    currentMember.setRole(TextUtils.isEmpty(role) ? "Member" : role);
                    currentMember.setPhone(textOf(d.etPhone));
                    currentMember.setEmail(textOf(d.etEmail));
                    viewModel.updateMember(currentMember);
                    toast("Member updated.");
                })
                .show();
    }

    private void showAddMeasurementDialog() {
        DialogAddMeasurementBinding d = DialogAddMeasurementBinding.inflate(getLayoutInflater());
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.action_add_measurement)
                .setView(d.getRoot())
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String unit = d.rbInch.isChecked() ? "inch" : "cm";
                    String today = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
                    viewModel.addMeasurement(new MemberMeasurementEntity(
                            memberId,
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
                    toast("Measurement saved.");
                })
                .show();
    }

    private void showAddBrandSizeDialog() {
        DialogAddBrandSizeBinding d = DialogAddBrandSizeBinding.inflate(getLayoutInflater());
        d.tilSizeMember.setVisibility(View.GONE);
        String today = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
        d.etRecordedDate.setText(today);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Add Brand Size")
                .setView(d.getRoot())
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String brand = textOf(d.etBrandName);
                    String itemType = textOf(d.etItemType);
                    String size = textOf(d.etSizeLabel);
                    if ("Custom Size".equalsIgnoreCase(size)) {
                        size = textOf(d.etCustomSize);
                    }
                    if (brand.isEmpty() || size.isEmpty()) {
                        toast("Brand and size are required.");
                        return;
                    }
                    MemberBrandSizeEntity entity = new MemberBrandSizeEntity(
                            memberId,
                            brand,
                            itemType.isEmpty() ? "Apparel" : itemType,
                            size,
                            textOf(d.etFitNote)
                    );
                    entity.setMeasurement(textOf(d.etMeasurement));
                    entity.setRecordedDate(textOf(d.etRecordedDate));
                    viewModel.addBrandSize(entity);
                    toast("Brand size saved.");
                })
                .show();
    }

    private void showAddPurchaseDialog() {
        DialogAddPurchaseBinding d = DialogAddPurchaseBinding.inflate(getLayoutInflater());
        d.tilPurchaseMember.setVisibility(View.GONE);
        String today = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
        d.etPurchasedAt.setText(today);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Add Purchase")
                .setView(d.getRoot())
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String brand = textOf(d.etBrandName);
                    String item = textOf(d.etItemName);
                    String size = textOf(d.etSizeLabel);
                    if (brand.isEmpty() || item.isEmpty() || size.isEmpty()) {
                        toast("Brand, item, and size are required.");
                        return;
                    }
                    MemberPurchaseEntity entity = new MemberPurchaseEntity(
                            memberId,
                            brand,
                            item,
                            size,
                            textOf(d.etPrice),
                            textOf(d.etPurchasedAt)
                    );
                    entity.setNotes(textOf(d.etPurchaseNotes));
                    viewModel.addPurchase(entity);
                    toast("Purchase recorded.");
                })
                .show();
    }

    private void showDeleteConfirmation() {
        if (currentMember == null) {
            return;
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.confirm_delete_title)
                .setMessage("Delete \"" + currentMember.getFullName() + "\" and all saved sizes, measurements, and purchases?")
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    viewModel.deleteMember(currentMember);
                    if (getView() != null) {
                        Navigation.findNavController(getView()).navigateUp();
                    }
                })
                .show();
    }

    private String textOf(EditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private String val(String s) {
        return isBlank(s) ? "-" : s;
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
