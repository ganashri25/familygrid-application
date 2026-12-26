package com.familygrid.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Room entity representing a shared household task / chore.
 */
@Entity(tableName = "family_tasks")
public class FamilyTaskEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    @ColumnInfo(name = "title")
    private String title;

    @ColumnInfo(name = "assigned_to")
    private String assignedTo;

    @ColumnInfo(name = "due_label")
    private String dueLabel;

    @ColumnInfo(name = "completed")
    private boolean completed;

    @ColumnInfo(name = "synced")
    private boolean synced;

    public FamilyTaskEntity(
            @NonNull String title,
            String assignedTo,
            String dueLabel,
            boolean completed,
            boolean synced
    ) {
        this.title = title;
        this.assignedTo = assignedTo;
        this.dueLabel = dueLabel;
        this.completed = completed;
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

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public String getDueLabel() {
        return dueLabel;
    }

    public void setDueLabel(String dueLabel) {
        this.dueLabel = dueLabel;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public boolean isSynced() {
        return synced;
    }

    public void setSynced(boolean synced) {
        this.synced = synced;
    }
}
