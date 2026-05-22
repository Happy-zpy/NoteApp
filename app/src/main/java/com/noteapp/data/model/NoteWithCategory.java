package com.noteapp.data.model;

import androidx.room.Embedded;
import androidx.room.Relation;

import com.noteapp.data.local.entity.Category;
import com.noteapp.data.local.entity.ImageAttachment;
import com.noteapp.data.local.entity.Note;

import java.util.List;

public class NoteWithCategory {
    @Embedded
    public Note note;

    @Relation(parentColumn = "category_id", entityColumn = "id")
    public Category category;

    @Relation(parentColumn = "id", entityColumn = "note_id")
    public List<ImageAttachment> attachments;

    public Note getNote() { return note; }
    public void setNote(Note note) { this.note = note; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public List<ImageAttachment> getAttachments() { return attachments; }
    public void setAttachments(List<ImageAttachment> attachments) { this.attachments = attachments; }

    public boolean hasImages() {
        return attachments != null && !attachments.isEmpty();
    }

    public String getCategoryName() {
        return category != null ? category.getName() : null;
    }

    public int getCategoryColor() {
        return category != null ? category.getColor() : 0xFF9E9E9E;
    }
}
