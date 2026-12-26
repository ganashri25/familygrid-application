package com.familygrid.app.data.local;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "member_measurements",
        foreignKeys = @ForeignKey(
                entity = FamilyMemberEntity.class,
                parentColumns = "id",
                childColumns = "member_id",
                onDelete = ForeignKey.CASCADE
        ),
        indices = @Index("member_id")
)
public class MemberMeasurementEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "member_id")
    private long memberId;

    @ColumnInfo(name = "unit")
    private String unit;

    @ColumnInfo(name = "height_cm")
    private String heightCm;

    @ColumnInfo(name = "weight_kg")
    private String weightKg;

    @ColumnInfo(name = "chest_cm")
    private String chestCm;

    @ColumnInfo(name = "waist_cm")
    private String waistCm;

    @ColumnInfo(name = "hip_cm")
    private String hipCm;

    @ColumnInfo(name = "shoulder_cm")
    private String shoulderCm;

    @ColumnInfo(name = "sleeve_cm")
    private String sleeveCm;

    @ColumnInfo(name = "inseam_cm")
    private String inseamCm;

    @ColumnInfo(name = "neck_cm")
    private String neckCm;

    @ColumnInfo(name = "foot_length_cm")
    private String footLengthCm;

    @ColumnInfo(name = "custom_label")
    private String customLabel;

    @ColumnInfo(name = "custom_value")
    private String customValue;

    @ColumnInfo(name = "measured_at")
    private String measuredAt;

    @ColumnInfo(name = "notes")
    private String notes;

    public MemberMeasurementEntity(long memberId,
                                   String unit,
                                   String heightCm,
                                   String weightKg,
                                   String chestCm,
                                   String waistCm,
                                   String hipCm,
                                   String shoulderCm,
                                   String sleeveCm,
                                   String inseamCm,
                                   String neckCm,
                                   String footLengthCm,
                                   String customLabel,
                                   String customValue,
                                   String measuredAt) {
        this.memberId = memberId;
        this.unit = (unit == null || unit.isEmpty()) ? "cm" : unit;
        this.heightCm = heightCm;
        this.weightKg = weightKg;
        this.chestCm = chestCm;
        this.waistCm = waistCm;
        this.hipCm = hipCm;
        this.shoulderCm = shoulderCm;
        this.sleeveCm = sleeveCm;
        this.inseamCm = inseamCm;
        this.neckCm = neckCm;
        this.footLengthCm = footLengthCm;
        this.customLabel = customLabel;
        this.customValue = customValue;
        this.measuredAt = measuredAt;
        this.notes = "";
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getMemberId() { return memberId; }
    public void setMemberId(long memberId) { this.memberId = memberId; }
    public String getUnit() { return unit == null || unit.isEmpty() ? "cm" : unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getHeightCm() { return heightCm; }
    public void setHeightCm(String heightCm) { this.heightCm = heightCm; }
    public String getWeightKg() { return weightKg; }
    public void setWeightKg(String weightKg) { this.weightKg = weightKg; }
    public String getChestCm() { return chestCm; }
    public void setChestCm(String chestCm) { this.chestCm = chestCm; }
    public String getWaistCm() { return waistCm; }
    public void setWaistCm(String waistCm) { this.waistCm = waistCm; }
    public String getHipCm() { return hipCm; }
    public void setHipCm(String hipCm) { this.hipCm = hipCm; }
    public String getShoulderCm() { return shoulderCm; }
    public void setShoulderCm(String shoulderCm) { this.shoulderCm = shoulderCm; }
    public String getSleeveCm() { return sleeveCm; }
    public void setSleeveCm(String sleeveCm) { this.sleeveCm = sleeveCm; }
    public String getInseamCm() { return inseamCm; }
    public void setInseamCm(String inseamCm) { this.inseamCm = inseamCm; }
    public String getNeckCm() { return neckCm; }
    public void setNeckCm(String neckCm) { this.neckCm = neckCm; }
    public String getFootLengthCm() { return footLengthCm; }
    public void setFootLengthCm(String footLengthCm) { this.footLengthCm = footLengthCm; }
    public String getCustomLabel() { return customLabel; }
    public void setCustomLabel(String customLabel) { this.customLabel = customLabel; }
    public String getCustomValue() { return customValue; }
    public void setCustomValue(String customValue) { this.customValue = customValue; }
    public String getMeasuredAt() { return measuredAt; }
    public void setMeasuredAt(String measuredAt) { this.measuredAt = measuredAt; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
