package com.familygrid.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Room entity representing a shared family calendar event.
 */
@Entity(tableName = "family_events")
public class FamilyEventEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    @ColumnInfo(name = "title")
    private String title;

    @NonNull
    @ColumnInfo(name = "date_label")
    private String dateLabel;

    @ColumnInfo(name = "location")
    private String location;

    @ColumnInfo(name = "notes")
    private String notes;

    @ColumnInfo(name = "synced")
    private boolean synced;

    public FamilyEventEntity(
            @NonNull String title,
            @NonNull String dateLabel,
            String location,
            String notes,
            boolean synced
    ) {
        this.title = title;
        this.dateLabel = dateLabel;
        this.location = location;
        this.notes = notes;
        this.synced = synced;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    public void setTitle(@NonNull String title) {
        this.title = title;
    }

    @NonNull
    public String getDateLabel() {
        return dateLabel;
    }

    public void setDateLabel(@NonNull String dateLabel) {
        this.dateLabel = dateLabel;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public boolean isSynced() {
        return synced;
    }

    public void setSynced(boolean synced) {
        this.synced = synced;
    }
}
