package com.familygrid.app.ui.search;

import androidx.annotation.NonNull;

/**
 * Unified row model for the global Search & Filter screen across Members, Brands,
 * Clothing Types, Sizes, Measurements, and Purchases.
 */
public class SearchResultItem {

    private final String category;
    private final String title;
    private final String subtitle;
    private final String memberName;
    private final String brandName;
    private final String clothingType;
    private final String sizeLabel;
    private final String searchText;

    public SearchResultItem(@NonNull String category,
                            @NonNull String title,
                            @NonNull String subtitle,
                            String memberName,
                            String brandName,
                            String clothingType,
                            String sizeLabel,
                            @NonNull String searchText) {
        this.category = category;
        this.title = title;
        this.subtitle = subtitle;
        this.memberName = memberName == null ? "" : memberName;
        this.brandName = brandName == null ? "" : brandName;
        this.clothingType = clothingType == null ? "" : clothingType;
        this.sizeLabel = sizeLabel == null ? "" : sizeLabel;
        this.searchText = searchText.toLowerCase();
    }

    public String getCategory() { return category; }
    public String getTitle() { return title; }
    public String getSubtitle() { return subtitle; }
    public String getMemberName() { return memberName; }
    public String getBrandName() { return brandName; }
    public String getClothingType() { return clothingType; }
    public String getSizeLabel() { return sizeLabel; }
    public String getSearchText() { return searchText; }
}
