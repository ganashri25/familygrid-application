package com.familygrid.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "member_brand_sizes",
        foreignKeys = @ForeignKey(
                entity = FamilyMemberEntity.class,
                parentColumns = "id",
                childColumns = "member_id",
                onDelete = ForeignKey.CASCADE
        ),
        indices = @Index("member_id")
)
public class MemberBrandSizeEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "member_id")
    private long memberId;

    @NonNull
    @ColumnInfo(name = "brand_name")
    private String brandName;

    @NonNull
    @ColumnInfo(name = "item_type")
    private String itemType;

    @NonNull
    @ColumnInfo(name = "size_label")
    private String sizeLabel;

    @ColumnInfo(name = "measurement")
    private String measurement;

    @ColumnInfo(name = "recorded_date")
    private String recordedDate;

    @ColumnInfo(name = "fit_note")
    private String fitNote;

    public MemberBrandSizeEntity(long memberId,
                                 @NonNull String brandName,
                                 @NonNull String itemType,
                                 @NonNull String sizeLabel,
                                 String fitNote) {
        this.memberId = memberId;
        this.brandName = brandName;
        this.itemType = itemType;
        this.sizeLabel = sizeLabel;
        this.measurement = "";
        this.recordedDate = "";
        this.fitNote = fitNote == null ? "" : fitNote;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getMemberId() { return memberId; }
    public void setMemberId(long memberId) { this.memberId = memberId; }

    @NonNull
    public String getBrandName() { return brandName; }
    public void setBrandName(@NonNull String brandName) { this.brandName = brandName; }

    @NonNull
    public String getItemType() { return itemType; }
    public void setItemType(@NonNull String itemType) { this.itemType = itemType; }

    @NonNull
    public String getSizeLabel() { return sizeLabel; }
    public void setSizeLabel(@NonNull String sizeLabel) { this.sizeLabel = sizeLabel; }

    public String getMeasurement() { return measurement; }
    public void setMeasurement(String measurement) { this.measurement = measurement; }

    public String getRecordedDate() { return recordedDate; }
    public void setRecordedDate(String recordedDate) { this.recordedDate = recordedDate; }

    public String getFitNote() { return fitNote; }
    public void setFitNote(String fitNote) { this.fitNote = fitNote; }
}
