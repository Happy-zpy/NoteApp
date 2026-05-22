package com.noteapp.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "image_attachments",
    foreignKeys = @ForeignKey(
        entity = Note.class,
        parentColumns = "id",
        childColumns = "note_id",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("note_id")}
)
public class ImageAttachment {
    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "note_id")
    private long noteId;

    @ColumnInfo(name = "file_path")
    private String filePath;

    @ColumnInfo(name = "display_order")
    private int displayOrder;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    public ImageAttachment(long noteId, String filePath, int displayOrder) {
        this.noteId = noteId;
        this.filePath = filePath;
        this.displayOrder = displayOrder;
        this.createdAt = System.currentTimeMillis();
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getNoteId() { return noteId; }
    public void setNoteId(long noteId) { this.noteId = noteId; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public int getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(int displayOrder) { this.displayOrder = displayOrder; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
