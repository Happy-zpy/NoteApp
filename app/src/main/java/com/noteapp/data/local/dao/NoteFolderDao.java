package com.noteapp.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.noteapp.data.local.entity.NoteFolder;

import java.util.List;

@Dao
public interface NoteFolderDao {

    @Query("SELECT * FROM note_folders ORDER BY created_at DESC")
    LiveData<List<NoteFolder>> getAllFolders();

    @Query("SELECT * FROM note_folders WHERE id = :id")
    LiveData<NoteFolder> getFolderById(long id);

    @Query("SELECT * FROM note_folders WHERE category_id = :categoryId ORDER BY created_at DESC")
    LiveData<List<NoteFolder>> getFoldersByCategory(long categoryId);

    @Query("SELECT * FROM note_folders WHERE category_id IS NULL ORDER BY created_at DESC")
    LiveData<List<NoteFolder>> getUncategorizedFolders();

    @Insert
    long insertFolder(NoteFolder folder);

    @Update
    void updateFolder(NoteFolder folder);

    @Delete
    void deleteFolder(NoteFolder folder);

    @Query("DELETE FROM note_folders WHERE id = :id")
    void deleteFolderById(long id);
}
