package com.familygrid.app.ui.purchases;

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
import com.familygrid.app.data.local.MemberPurchaseEntity;
import com.familygrid.app.databinding.DialogAddPurchaseBinding;
import com.familygrid.app.databinding.FragmentPurchasesBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Purchase History page supporting Member, Brand, Clothing Item, Size, Date, Price, and Notes,
 * with working Add, View, Edit, Search, and Delete (with confirmation) actions.
 */
public class PurchasesFragment extends Fragment {

    private FragmentPurchasesBinding binding;
    private PurchasesViewModel viewModel;
    private PurchaseAdapter adapter;

    private final List<FamilyMemberEntity> members = new ArrayList<>();
    private final List<BrandEntity> brands = new ArrayList<>();
    private final List<MemberPurchaseEntity> allPurchases = new ArrayList<>();
    private final Map<Long, String> memberNames = new HashMap<>();
    private String currentQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPurchasesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(PurchasesViewModel.class);

        adapter = new PurchaseAdapter(new PurchaseAdapter.Listener() {
            @Override
            public void onView(@NonNull MemberPurchaseEntity purchase) {
                showViewDialog(purchase);
            }

            @Override
            public void onEdit(@NonNull MemberPurchaseEntity purchase) {
                showPurchaseFormDialog(purchase);
            }

            @Override
            public void onDelete(@NonNull MemberPurchaseEntity purchase) {
                showDeleteConfirmation(purchase);
            }
        });

        binding.rvPurchases.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPurchases.setAdapter(adapter);

        binding.etSearchPurchase.addTextChangedListener(new TextWatcher() {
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

        viewModel.getAllPurchases().observe(getViewLifecycleOwner(), list -> {
            allPurchases.clear();
            if (list != null) {
                allPurchases.addAll(list);
            }
            applyFilter();
        });

        binding.fabAddPurchase.setOnClickListener(v -> {
            if (members.isEmpty()) {
                toast("Add a family member first to record purchases.");
                return;
            }
            showPurchaseFormDialog(null);
        });
    }

    private void applyFilter() {
        if (binding == null) {
            return;
        }
        List<MemberPurchaseEntity> filtered = new ArrayList<>();
        for (MemberPurchaseEntity p : allPurchases) {
            String member = memberNames.get(p.getMemberId());
            if (member == null) member = "";
            if (currentQuery.isEmpty()
                    || p.getBrandName().toLowerCase(Locale.getDefault()).contains(currentQuery)
                    || p.getItemName().toLowerCase(Locale.getDefault()).contains(currentQuery)
                    || p.getSizeLabel().toLowerCase(Locale.getDefault()).contains(currentQuery)
                    || member.toLowerCase(Locale.getDefault()).contains(currentQuery)) {
                filtered.add(p);
            }
        }
        adapter.submitList(filtered);
        if (filtered.isEmpty()) {
            binding.tvEmptyState.setText(allPurchases.isEmpty()
                    ? "No purchases recorded yet. Tap + to add a purchase."
                    : "No purchases match \"" + currentQuery + "\".");
            binding.tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            binding.tvEmptyState.setVisibility(View.GONE);
        }
    }

    private void showViewDialog(@NonNull MemberPurchaseEntity p) {
        String member = memberNames.get(p.getMemberId());
        if (member == null) member = "Member #" + p.getMemberId();
        StringBuilder details = new StringBuilder();
        details.append("Member: ").append(member).append("\n");
        details.append("Brand: ").append(p.getBrandName()).append("\n");
        details.append("Item: ").append(p.getItemName()).append("\n");
        details.append("Size: ").append(p.getSizeLabel()).append("\n");
        if (!isBlank(p.getPrice())) details.append("Price: ₹").append(p.getPrice()).append("\n");
        if (!isBlank(p.getPurchasedAt())) details.append("Date: ").append(p.getPurchasedAt()).append("\n");
        if (!isBlank(p.getNotes())) details.append("Notes: ").append(p.getNotes());

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(p.getBrandName() + " — " + p.getItemName())
                .setMessage(details.toString().trim())
                .setNeutralButton(R.string.action_delete, (d, w) -> showDeleteConfirmation(p))
                .setNegativeButton(R.string.action_edit, (d, w) -> showPurchaseFormDialog(p))
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private void showPurchaseFormDialog(@Nullable MemberPurchaseEntity existing) {
        DialogAddPurchaseBinding d = DialogAddPurchaseBinding.inflate(getLayoutInflater());
        boolean isEdit = existing != null;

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
        d.actvPurchaseMember.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, memberLabels
        ));
        if (!memberLabels.isEmpty()) {
            d.actvPurchaseMember.setText(memberLabels.get(selectedMemberIndex), false);
        }
        d.actvPurchaseMember.setOnItemClickListener((parent, view, pos, id) -> {
            if (pos >= 0 && pos < members.size()) {
                chosenMemberId[0] = members.get(pos).getId();
            }
        });

        List<String> brandNames = new ArrayList<>();
        for (BrandEntity b : brands) {
            brandNames.add(b.getName());
        }
        d.etBrandName.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, brandNames
        ));

        String today = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
        d.etPurchasedAt.setText(today);

        if (isEdit) {
            d.etBrandName.setText(existing.getBrandName(), false);
            d.etItemName.setText(existing.getItemName());
            d.etSizeLabel.setText(existing.getSizeLabel());
            d.etPrice.setText(existing.getPrice() == null ? "" : existing.getPrice());
            d.etPurchasedAt.setText(TextUtils.isEmpty(existing.getPurchasedAt()) ? today : existing.getPurchasedAt());
            d.etPurchaseNotes.setText(existing.getNotes() == null ? "" : existing.getNotes());
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(isEdit ? "Edit Purchase" : "Add Purchase")
                .setView(d.getRoot())
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String brand = d.etBrandName.getText() == null ? "" : d.etBrandName.getText().toString().trim();
                    String item = textOf(d.etItemName);
                    String size = textOf(d.etSizeLabel);
                    String price = textOf(d.etPrice);
                    String date = textOf(d.etPurchasedAt);
                    String notes = textOf(d.etPurchaseNotes);

                    if (chosenMemberId[0] <= 0L || brand.isEmpty() || item.isEmpty() || size.isEmpty()) {
                        toast("Member, Brand, Item, and Size are required.");
                        return;
                    }

                    if (isEdit) {
                        existing.setMemberId(chosenMemberId[0]);
                        existing.setBrandName(brand);
                        existing.setItemName(item);
                        existing.setSizeLabel(size);
                        existing.setPrice(price);
                        existing.setPurchasedAt(date);
                        existing.setNotes(notes);
                        viewModel.updatePurchase(existing);
                        toast("Purchase updated.");
                    } else {
                        MemberPurchaseEntity entity = new MemberPurchaseEntity(
                                chosenMemberId[0], brand, item, size, price, date
                        );
                        entity.setNotes(notes);
                        viewModel.addPurchase(entity);
                        toast("Purchase added.");
                    }
                })
                .show();
    }

    private void showDeleteConfirmation(@NonNull MemberPurchaseEntity p) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Purchase")
                .setMessage("Delete \"" + p.getBrandName() + " — " + p.getItemName() + "\"?")
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    viewModel.deletePurchase(p);
                    toast("Purchase deleted.");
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
