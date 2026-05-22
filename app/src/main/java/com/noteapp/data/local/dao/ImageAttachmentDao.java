package com.noteapp.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.noteapp.data.local.entity.ImageAttachment;

import java.util.List;

@Dao
public interface ImageAttachmentDao {

    @Query("SELECT * FROM image_attachments WHERE note_id = :noteId ORDER BY display_order ASC")
    LiveData<List<ImageAttachment>> getAttachmentsForNote(long noteId);

    @Query("SELECT * FROM image_attachments WHERE note_id = :noteId ORDER BY display_order ASC")
    List<ImageAttachment> getAttachmentsForNoteSync(long noteId);

    @Insert
    long insertAttachment(ImageAttachment attachment);

    @Update
    void updateAttachment(ImageAttachment attachment);

    @Delete
    void deleteAttachment(ImageAttachment attachment);

    @Query("DELETE FROM image_attachments WHERE note_id = :noteId")
    void deleteAttachmentsForNote(long noteId);

    @Query("DELETE FROM image_attachments WHERE id = :id")
    void deleteAttachmentById(long id);

    @Query("SELECT COUNT(*) FROM image_attachments WHERE note_id = :noteId")
    LiveData<Integer> getAttachmentCountForNote(long noteId);
}
