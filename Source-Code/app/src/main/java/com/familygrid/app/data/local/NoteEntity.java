package com.familygrid.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Room entity for Notes linked to Members, Measurements, Brands, Sizes, or Purchases.
 */
@Entity(tableName = "notes")
public class NoteEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    @ColumnInfo(name = "entity_type")
    private String entityType; // Member, Measurement, Brand, Size, Purchase

    @NonNull
    @ColumnInfo(name = "entity_label")
    private String entityLabel; // Human-readable reference name

    @NonNull
    @ColumnInfo(name = "title")
    private String title;

    @NonNull
    @ColumnInfo(name = "content")
    private String content;

    @ColumnInfo(name = "updated_at")
    private String updatedAt;

    public NoteEntity(@NonNull String entityType,
                      @NonNull String entityLabel,
                      @NonNull String title,
                      @NonNull String content,
                      String updatedAt) {
        this.entityType = entityType;
        this.entityLabel = entityLabel;
        this.title = title;
        this.content = content;
        this.updatedAt = updatedAt == null ? "" : updatedAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    @NonNull public String getEntityType() { return entityType; }
    public void setEntityType(@NonNull String entityType) { this.entityType = entityType; }

    @NonNull public String getEntityLabel() { return entityLabel; }
    public void setEntityLabel(@NonNull String entityLabel) { this.entityLabel = entityLabel; }

    @NonNull public String getTitle() { return title; }
    public void setTitle(@NonNull String title) { this.title = title; }

    @NonNull public String getContent() { return content; }
    public void setContent(@NonNull String content) { this.content = content; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
