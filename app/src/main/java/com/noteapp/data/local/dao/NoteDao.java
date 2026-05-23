package com.noteapp.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.noteapp.data.local.entity.Note;
import com.noteapp.data.model.NoteWithCategory;

import java.util.List;

@Dao
public interface NoteDao {

    @Transaction
    @Query("SELECT * FROM notes WHERE is_archived = 0 AND folder_id IS NULL ORDER BY updated_at DESC")
    LiveData<List<NoteWithCategory>> getAllNotes();

    @Transaction
    @Query("SELECT * FROM notes WHERE category_id = :categoryId AND is_archived = 0 AND folder_id IS NULL ORDER BY updated_at DESC")
    LiveData<List<NoteWithCategory>> getNotesByCategory(long categoryId);

    @Transaction
    @Query("SELECT * FROM notes WHERE category_id IS NULL AND is_archived = 0 AND folder_id IS NULL ORDER BY updated_at DESC")
    LiveData<List<NoteWithCategory>> getUncategorizedNotes();

    @Transaction
    @Query("SELECT * FROM notes WHERE folder_id = :folderId AND is_archived = 0 ORDER BY updated_at DESC")
    LiveData<List<NoteWithCategory>> getNotesByFolder(long folderId);

    @Transaction
    @Query("SELECT * FROM notes WHERE is_archived = 0 AND (title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%') ORDER BY updated_at DESC")
    LiveData<List<NoteWithCategory>> searchNotes(String query);

    @Transaction
    @Query("SELECT * FROM notes WHERE id = :id")
    LiveData<NoteWithCategory> getNoteById(long id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertNote(Note note);

    @Update
    void updateNote(Note note);

    @Delete
    void deleteNote(Note note);

    @Query("DELETE FROM notes WHERE id = :id")
    void deleteNoteById(long id);

    @Query("UPDATE notes SET is_favorite = :isFavorite WHERE id = :id")
    void setFavorite(long id, boolean isFavorite);

    @Query("UPDATE notes SET is_archived = 1 WHERE id = :id")
    void archiveNote(long id);

    @Query("UPDATE notes SET is_completed = :completed WHERE id = :id")
    void setCompleted(long id, boolean completed);

    @Query("UPDATE notes SET has_reminder = 0, reminder_time = 0 WHERE id = :id")
    void clearReminder(long id);
}
