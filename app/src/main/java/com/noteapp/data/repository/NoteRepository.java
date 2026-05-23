package com.noteapp.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.noteapp.data.local.AppDatabase;
import com.noteapp.data.local.dao.ImageAttachmentDao;
import com.noteapp.data.local.dao.NoteDao;
import com.noteapp.data.local.entity.ImageAttachment;
import com.noteapp.data.local.entity.Note;
import com.noteapp.data.model.NoteWithCategory;

import java.io.File;
import java.util.List;

public class NoteRepository {
    private final NoteDao noteDao;
    private final ImageAttachmentDao imageDao;
    private final AppDatabase database;

    public NoteRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        this.noteDao = db.noteDao();
        this.imageDao = db.imageAttachmentDao();
        this.database = db;
    }

    public LiveData<List<NoteWithCategory>> getAllNotes() {
        return noteDao.getAllNotes();
    }

    public LiveData<List<NoteWithCategory>> getNotesByCategory(long categoryId) {
        return noteDao.getNotesByCategory(categoryId);
    }

    public LiveData<List<NoteWithCategory>> getUncategorizedNotes() {
        return noteDao.getUncategorizedNotes();
    }

    public LiveData<List<NoteWithCategory>> getNotesByFolder(long folderId) {
        return noteDao.getNotesByFolder(folderId);
    }

    public LiveData<NoteWithCategory> getNoteById(long id) {
        return noteDao.getNoteById(id);
    }

    public LiveData<List<NoteWithCategory>> searchNotes(String query) {
        return noteDao.searchNotes(query);
    }

    public long insertNote(Note note) {
        return noteDao.insertNote(note);
    }

    public void updateNote(Note note) {
        note.setUpdatedAt(System.currentTimeMillis());
        noteDao.updateNote(note);
    }

    public void deleteNote(NoteWithCategory noteWithCat) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<ImageAttachment> attachments = noteWithCat.getAttachments();
            if (attachments != null) {
                for (ImageAttachment att : attachments) {
                    new File(att.getFilePath()).delete();
                }
            }
            noteDao.deleteNote(noteWithCat.getNote());
        });
    }

    public void deleteNoteById(long id) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            noteDao.deleteNoteById(id);
        });
    }

    public void restoreNote(Note note) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            noteDao.insertNote(note);
        });
    }

    public LiveData<List<ImageAttachment>> getAttachmentsForNote(long noteId) {
        return imageDao.getAttachmentsForNote(noteId);
    }

    public List<ImageAttachment> getAttachmentsForNoteSync(long noteId) {
        return imageDao.getAttachmentsForNoteSync(noteId);
    }

    public long insertAttachment(ImageAttachment attachment) {
        return imageDao.insertAttachment(attachment);
    }

    public void deleteAttachmentById(long id) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            imageDao.deleteAttachmentById(id);
        });
    }

    public void toggleCompleted(Note note) {
        note.setCompleted(!note.isCompleted());
        AppDatabase.databaseWriteExecutor.execute(() -> {
            noteDao.setCompleted(note.getId(), note.isCompleted());
        });
    }

    public void cancelReminder(Note note) {
        note.setHasReminder(false);
        note.setReminderTime(0);
        AppDatabase.databaseWriteExecutor.execute(() -> {
            noteDao.updateNote(note);
        });
    }
}
