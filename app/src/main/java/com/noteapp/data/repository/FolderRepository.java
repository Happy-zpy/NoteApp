package com.noteapp.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.noteapp.data.local.AppDatabase;
import com.noteapp.data.local.dao.NoteDao;
import com.noteapp.data.local.dao.NoteFolderDao;
import com.noteapp.data.local.entity.NoteFolder;

import java.util.List;

public class FolderRepository {
    private final NoteFolderDao folderDao;
    private final NoteDao noteDao;

    public FolderRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        this.folderDao = db.noteFolderDao();
        this.noteDao = db.noteDao();
    }

    public LiveData<List<NoteFolder>> getAllFolders() {
        return folderDao.getAllFolders();
    }

    public LiveData<List<NoteFolder>> getFoldersByCategory(long categoryId) {
        return folderDao.getFoldersByCategory(categoryId);
    }

    public LiveData<List<NoteFolder>> getUncategorizedFolders() {
        return folderDao.getUncategorizedFolders();
    }

    public LiveData<NoteFolder> getFolderById(long id) {
        return folderDao.getFolderById(id);
    }

    public void insertFolder(NoteFolder folder) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            folderDao.insertFolder(folder);
        });
    }

    public void updateFolder(NoteFolder folder) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            folderDao.updateFolder(folder);
        });
    }

    public void deleteFolder(NoteFolder folder) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            folderDao.deleteFolder(folder);
        });
    }
}
