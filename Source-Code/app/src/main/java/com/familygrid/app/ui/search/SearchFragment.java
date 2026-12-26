package com.familygrid.app.ui.search;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.familygrid.app.data.local.BrandEntity;
import com.familygrid.app.data.local.FamilyMemberEntity;
import com.familygrid.app.data.local.MemberBrandSizeEntity;
import com.familygrid.app.data.local.MemberMeasurementEntity;
import com.familygrid.app.data.local.MemberPurchaseEntity;
import com.familygrid.app.databinding.FragmentSearchBinding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Unified Search & Filter system across Members, Brands, Clothing Types,
 * Sizes, Measurements, and Purchases with Member, Brand, Clothing Type, and Size filters.
 */
public class SearchFragment extends Fragment {

    private static final String ALL_LABEL = "All";

    private FragmentSearchBinding binding;
    private SearchViewModel viewModel;
    private SearchResultAdapter adapter;

    private final List<FamilyMemberEntity> members = new ArrayList<>();
    private final List<BrandEntity> brands = new ArrayList<>();
    private final List<MemberBrandSizeEntity> sizes = new ArrayList<>();
    private final List<MemberMeasurementEntity> measurements = new ArrayList<>();
    private final List<MemberPurchaseEntity> purchases = new ArrayList<>();
    private final List<SearchResultItem> allItems = new ArrayList<>();
    private final Map<Long, String> memberNames = new HashMap<>();

    private String query = "";
    private String selectedMember = ALL_LABEL;
    private String selectedBrand = ALL_LABEL;
    private String selectedType = ALL_LABEL;
    private String selectedSize = ALL_LABEL;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSearchBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(SearchViewModel.class);

        adapter = new SearchResultAdapter();
        binding.rvSearchResults.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSearchResults.setAdapter(adapter);

        binding.etGlobalSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s == null ? "" : s.toString().trim().toLowerCase(Locale.getDefault());
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.btnClearFilters.setOnClickListener(v -> clearFilters());

        observeAllData();
    }

    private void observeAllData() {
        viewModel.getMembers().observe(getViewLifecycleOwner(), list -> {
            members.clear();
            memberNames.clear();
            if (list != null) {
                members.addAll(list);
                for (FamilyMemberEntity m : list) {
                    memberNames.put(m.getId(), m.getFullName());
                }
            }
            rebuildIndexAndFilters();
        });

        viewModel.getBrands().observe(getViewLifecycleOwner(), list -> {
            brands.clear();
            if (list != null) brands.addAll(list);
            rebuildIndexAndFilters();
        });

        viewModel.getBrandSizes().observe(getViewLifecycleOwner(), list -> {
            sizes.clear();
            if (list != null) sizes.addAll(list);
            rebuildIndexAndFilters();
        });

        viewModel.getMeasurements().observe(getViewLifecycleOwner(), list -> {
            measurements.clear();
            if (list != null) measurements.addAll(list);
            rebuildIndexAndFilters();
        });

        viewModel.getPurchases().observe(getViewLifecycleOwner(), list -> {
            purchases.clear();
            if (list != null) purchases.addAll(list);
            rebuildIndexAndFilters();
        });
    }

    private void rebuildIndexAndFilters() {
        if (binding == null) {
            return;
        }
        allItems.clear();

        Set<String> memberOpts = new LinkedHashSet<>();
        Set<String> brandOpts = new LinkedHashSet<>();
        Set<String> typeOpts = new LinkedHashSet<>();
        Set<String> sizeOpts = new LinkedHashSet<>();
        memberOpts.add(ALL_LABEL);
        brandOpts.add(ALL_LABEL);
        typeOpts.add(ALL_LABEL);
        sizeOpts.add(ALL_LABEL);

        for (FamilyMemberEntity m : members) {
            memberOpts.add(m.getFullName());
            allItems.add(new SearchResultItem(
                    "Member",
                    m.getFullName(),
                    m.getRole() + (isBlank(m.getAgeOrDob()) ? "" : " • " + m.getAgeOrDob()),
                    m.getFullName(), "", "", "",
                    m.getFullName() + " " + m.getRole() + " " + safe(m.getNotes())
            ));
        }

        for (BrandEntity b : brands) {
            brandOpts.add(b.getName());
            if (!isBlank(b.getCategory())) typeOpts.add(b.getCategory());
            allItems.add(new SearchResultItem(
                    "Brand",
                    b.getName(),
                    safe(b.getCategory()) + (isBlank(b.getNotes()) ? "" : " • " + b.getNotes()),
                    "", b.getName(), safe(b.getCategory()), "",
                    b.getName() + " " + safe(b.getCategory()) + " " + safe(b.getNotes())
            ));
        }

        for (MemberBrandSizeEntity s : sizes) {
            String member = safe(memberNames.get(s.getMemberId()));
            if (!member.isEmpty()) memberOpts.add(member);
            brandOpts.add(s.getBrandName());
            typeOpts.add(s.getItemType());
            sizeOpts.add(s.getSizeLabel());
            allItems.add(new SearchResultItem(
                    "Size",
                    member + " → " + s.getBrandName() + " → " + s.getItemType() + " → " + s.getSizeLabel(),
                    (isBlank(s.getMeasurement()) ? "" : s.getMeasurement() + " • ") + safe(s.getFitNote()),
                    member, s.getBrandName(), s.getItemType(), s.getSizeLabel(),
                    member + " " + s.getBrandName() + " " + s.getItemType() + " " + s.getSizeLabel() + " " + safe(s.getFitNote())
            ));
        }

        for (MemberMeasurementEntity m : measurements) {
            String member = safe(memberNames.get(m.getMemberId()));
            if (!member.isEmpty()) memberOpts.add(member);
            String title = isBlank(m.getCustomLabel())
                    ? (member + " — Body Measurements (" + m.getUnit() + ")")
                    : (member + " — " + m.getCustomLabel() + ": " + safe(m.getCustomValue()) + " " + m.getUnit());
            allItems.add(new SearchResultItem(
                    "Measurement",
                    title,
                    safe(m.getMeasuredAt()) + (isBlank(m.getNotes()) ? "" : " • " + m.getNotes()),
                    member, "", "", "",
                    member + " " + safe(m.getCustomLabel()) + " " + safe(m.getCustomValue()) + " " + safe(m.getNotes())
                            + " " + safe(m.getChestCm()) + " " + safe(m.getWaistCm()) + " " + safe(m.getHipCm())
            ));
        }

        for (MemberPurchaseEntity p : purchases) {
            String member = safe(memberNames.get(p.getMemberId()));
            if (!member.isEmpty()) memberOpts.add(member);
            brandOpts.add(p.getBrandName());
            sizeOpts.add(p.getSizeLabel());
            allItems.add(new SearchResultItem(
                    "Purchase",
                    p.getBrandName() + " — " + p.getItemName() + " (Size " + p.getSizeLabel() + ")",
                    member + (isBlank(p.getPrice()) ? "" : " • ₹" + p.getPrice())
                            + (isBlank(p.getPurchasedAt()) ? "" : " • " + p.getPurchasedAt()),
                    member, p.getBrandName(), p.getItemName(), p.getSizeLabel(),
                    member + " " + p.getBrandName() + " " + p.getItemName() + " " + p.getSizeLabel() + " " + safe(p.getNotes())
            ));
        }

        bindDropdown(binding.actvFilterMember, new ArrayList<>(memberOpts), selectedMember, val -> {
            selectedMember = val;
            applyFilters();
        });
        bindDropdown(binding.actvFilterBrand, new ArrayList<>(brandOpts), selectedBrand, val -> {
            selectedBrand = val;
            applyFilters();
        });
        bindDropdown(binding.actvFilterType, new ArrayList<>(typeOpts), selectedType, val -> {
            selectedType = val;
            applyFilters();
        });
        bindDropdown(binding.actvFilterSize, new ArrayList<>(sizeOpts), selectedSize, val -> {
            selectedSize = val;
            applyFilters();
        });

        applyFilters();
    }

    private interface OnPick {
        void onSelected(String value);
    }

    private void bindDropdown(android.widget.AutoCompleteTextView view,
                              List<String> options,
                              String current,
                              OnPick listener) {
        view.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, options));
        view.setText(options.contains(current) ? current : ALL_LABEL, false);
        view.setOnItemClickListener((parent, v, pos, id) -> listener.onSelected(options.get(pos)));
    }

    private void clearFilters() {
        query = "";
        selectedMember = ALL_LABEL;
        selectedBrand = ALL_LABEL;
        selectedType = ALL_LABEL;
        selectedSize = ALL_LABEL;
        binding.etGlobalSearch.setText("");
        binding.actvFilterMember.setText(ALL_LABEL, false);
        binding.actvFilterBrand.setText(ALL_LABEL, false);
        binding.actvFilterType.setText(ALL_LABEL, false);
        binding.actvFilterSize.setText(ALL_LABEL, false);
        applyFilters();
    }

    private void applyFilters() {
        if (binding == null) {
            return;
        }
        List<SearchResultItem> filtered = new ArrayList<>();
        for (SearchResultItem item : allItems) {
            if (!query.isEmpty() && !item.getSearchText().contains(query)) continue;
            if (!ALL_LABEL.equals(selectedMember) && !selectedMember.equalsIgnoreCase(item.getMemberName())) continue;
            if (!ALL_LABEL.equals(selectedBrand) && !selectedBrand.equalsIgnoreCase(item.getBrandName())) continue;
            if (!ALL_LABEL.equals(selectedType) && !selectedType.equalsIgnoreCase(item.getClothingType())) continue;
            if (!ALL_LABEL.equals(selectedSize) && !selectedSize.equalsIgnoreCase(item.getSizeLabel())) continue;
            filtered.add(item);
        }
        adapter.submitList(filtered);
        binding.tvResultCount.setText(filtered.size() + (filtered.size() == 1 ? " result" : " results"));
        binding.tvEmptySearch.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private String safe(String s) {
        return s == null ? "" : s.trim();
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
