package com.familygrid.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "member_purchases",
        foreignKeys = @ForeignKey(
                entity = FamilyMemberEntity.class,
                parentColumns = "id",
                childColumns = "member_id",
                onDelete = ForeignKey.CASCADE
        ),
        indices = @Index("member_id")
)
public class MemberPurchaseEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "member_id")
    private long memberId;

    @NonNull
    @ColumnInfo(name = "brand_name")
    private String brandName;

    @NonNull
    @ColumnInfo(name = "item_name")
    private String itemName;

    @NonNull
    @ColumnInfo(name = "size_label")
    private String sizeLabel;

    @ColumnInfo(name = "price")
    private String price;

    @ColumnInfo(name = "purchased_at")
    private String purchasedAt;

    @ColumnInfo(name = "notes")
    private String notes;

    public MemberPurchaseEntity(long memberId,
                                @NonNull String brandName,
                                @NonNull String itemName,
                                @NonNull String sizeLabel,
                                String price,
                                String purchasedAt) {
        this.memberId = memberId;
        this.brandName = brandName;
        this.itemName = itemName;
        this.sizeLabel = sizeLabel;
        this.price = price == null ? "" : price;
        this.purchasedAt = purchasedAt == null ? "" : purchasedAt;
        this.notes = "";
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getMemberId() { return memberId; }
    public void setMemberId(long memberId) { this.memberId = memberId; }
    @NonNull public String getBrandName() { return brandName; }
    public void setBrandName(@NonNull String brandName) { this.brandName = brandName; }
    @NonNull public String getItemName() { return itemName; }
    public void setItemName(@NonNull String itemName) { this.itemName = itemName; }
    @NonNull public String getSizeLabel() { return sizeLabel; }
    public void setSizeLabel(@NonNull String sizeLabel) { this.sizeLabel = sizeLabel; }
    public String getPrice() { return price; }
    public void setPrice(String price) { this.price = price; }
    public String getPurchasedAt() { return purchasedAt; }
    public void setPurchasedAt(String purchasedAt) { this.purchasedAt = purchasedAt; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
