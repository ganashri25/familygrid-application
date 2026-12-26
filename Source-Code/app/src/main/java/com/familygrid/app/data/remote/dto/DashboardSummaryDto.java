package com.familygrid.app.data.remote.dto;

import com.google.gson.annotations.SerializedName;

/**
 * Matches GET /api/v1/dashboard/summary response data from the FastAPI backend.
 */
public class DashboardSummaryDto {

    @SerializedName("family_members")
    private int familyMembers;

    @SerializedName("brands")
    private int brands;

    @SerializedName("measurements")
    private int measurements;

    @SerializedName("brand_sizes")
    private int brandSizes;

    @SerializedName("purchases")
    private int purchases;

    @SerializedName("notes")
    private int notes;

    public int getFamilyMembers() {
        return familyMembers;
    }

    public int getBrands() {
        return brands;
    }

    public int getMeasurements() {
        return measurements;
    }

    public int getBrandSizes() {
        return brandSizes;
    }

    public int getPurchases() {
        return purchases;
    }

    public int getNotes() {
        return notes;
    }
}
