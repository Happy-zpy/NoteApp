package com.noteapp.ui.editor;

import android.app.Application;
import android.net.Uri;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.noteapp.data.local.AppDatabase;
import com.noteapp.data.local.entity.ImageAttachment;
import com.noteapp.data.local.entity.Note;
import com.noteapp.data.model.NoteWithCategory;
import com.noteapp.data.repository.NoteRepository;
import com.noteapp.util.NoteEncryption;
import com.noteapp.util.ReminderHelper;

import java.util.ArrayList;
import java.util.List;

public class EditorViewModel extends AndroidViewModel {
    private final NoteRepository noteRepo;
    private final MutableLiveData<NoteWithCategory> currentNote = new MutableLiveData<>();
    private final MutableLiveData<List<ImageAttachment>> attachments = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> toastMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> saveSuccess = new MutableLiveData<>();
    private final MutableLiveData<String> requestPassword = new MutableLiveData<>();
    private final MutableLiveData<String> decryptedContent = new MutableLiveData<>();

    private long noteId = -1;
    private long categoryId = -1;
    private Long folderId = null;
    private boolean isDirty = false;
    private final List<Uri> pendingImages = new ArrayList<>();
    private final List<Long> deletedImageIds = new ArrayList<>();

    private boolean encryptMode = false;
    private String encryptPassword = null;

    public EditorViewModel(Application application) {
        super(application);
        noteRepo = new NoteRepository(application);
    }

    public void setNoteId(long id) {
        this.noteId = id;
        if (id >= 0) {
            noteRepo.getNoteById(id).observeForever(note -> {
                currentNote.setValue(note);
                if (note != null) {
                    if (note.getAttachments() != null) {
                        attachments.setValue(note.getAttachments());
                    }
                    if (note.getNote().isEncrypted()) {
                        requestPassword.setValue("decrypt");
                    } else {
                        decryptedContent.setValue(note.getNote().getContent());
                    }
                }
            });
        }
    }

    public void setCategoryId(long categoryId) {
        this.categoryId = categoryId;
    }

    public void setFolderId(Long folderId) {
        this.folderId = folderId;
    }

    public LiveData<NoteWithCategory> getCurrentNote() { return currentNote; }
    public LiveData<List<ImageAttachment>> getAttachments() { return attachments; }
    public LiveData<String> getToastMessage() { return toastMessage; }
    public LiveData<Boolean> getSaveSuccess() { return saveSuccess; }
    public LiveData<String> getRequestPassword() { return requestPassword; }
    public LiveData<String> getDecryptedContent() { return decryptedContent; }

    public long getNoteId() { return noteId; }
    public long getCategoryId() { return categoryId; }
    public List<Uri> getPendingImages() { return pendingImages; }
    public List<Long> getDeletedImageIds() { return deletedImageIds; }
    public boolean isEncryptMode() { return encryptMode; }

    public void setDirty() { this.isDirty = true; }
    public boolean isDirty() { return isDirty; }

    public void setEncryptMode(boolean encrypt, String password) {
        this.encryptMode = encrypt;
        this.encryptPassword = password;
    }

    public void tryDecrypt(String password) {
        NoteWithCategory noteWithCat = currentNote.getValue();
        if (noteWithCat == null) return;

        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                Note note = noteWithCat.getNote();
                String plain = NoteEncryption.decrypt(
                        note.getContent(),
                        password,
                        note.getEncryptionSalt(),
                        note.getEncryptionIv()
                );
                encryptPassword = password;
                decryptedContent.postValue(plain);
            } catch (Exception e) {
                toastMessage.postValue("密码错误，请重试");
                requestPassword.postValue("decrypt");
            }
        });
    }

    public void saveNote(String title, String content, Long categoryId, long reminderTime) {
        if (title.isEmpty() && content.isEmpty()) {
            toastMessage.postValue("标题和内容不能都为空");
            return;
        }
        if (title.isEmpty()) {
            title = content.length() > 80 ? content.substring(0, 80) : content;
        }

        final String finalTitle = title;
        final String finalContent = content;

        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                if (noteId >= 0) {
                    NoteWithCategory existing = currentNote.getValue();
                    if (existing != null) {
                        Note note = existing.getNote();
                        note.setTitle(finalTitle);
                        if (encryptPassword != null) {
                            NoteEncryption.EncryptedData ed = NoteEncryption.encrypt(finalContent, encryptPassword);
                            note.setContent(ed.ciphertext);
                            note.setEncryptionSalt(ed.salt);
                            note.setEncryptionIv(ed.iv);
                            note.setEncrypted(true);
                        } else {
                            note.setContent(finalContent);
                            note.setEncrypted(false);
                            note.setEncryptionSalt(null);
                            note.setEncryptionIv(null);
                        }
                        note.setCategoryId(categoryId);
                        note.setFolderId(folderId);
                        note.setReminderTime(reminderTime);
                        note.setHasReminder(reminderTime > 0);
                        noteRepo.updateNote(note);
                    }
                } else {
                    Note note = new Note(finalTitle, "", categoryId);
                    note.setFolderId(folderId);
                    if (encryptPassword != null) {
                        NoteEncryption.EncryptedData ed = NoteEncryption.encrypt(finalContent, encryptPassword);
                        note.setContent(ed.ciphertext);
                        note.setEncryptionSalt(ed.salt);
                        note.setEncryptionIv(ed.iv);
                        note.setEncrypted(true);
                    } else {
                        note.setContent(finalContent);
                    }
                    note.setReminderTime(reminderTime);
                    note.setHasReminder(reminderTime > 0);
                    noteId = noteRepo.insertNote(note);
                }

                saveSuccess.postValue(true);
                toastMessage.postValue("笔记已保存");

                // Schedule reminder outside the try-catch so it doesn't block save
                if (reminderTime > 0 && noteId > 0) {
                    try {
                        ReminderHelper.scheduleReminder(
                                getApplication(), noteId, finalTitle, reminderTime);
                    } catch (Exception ignored) {}
                }
            } catch (Exception e) {
                toastMessage.postValue("保存失败：" + e.getMessage());
            }
        });
    }

    public void addPendingImage(Uri uri) {
        pendingImages.add(uri);
    }

    public void removePendingImage(int index) {
        if (index < pendingImages.size()) {
            pendingImages.remove(index);
        }
    }

    public void markAttachmentDeleted(long attachmentId) {
        deletedImageIds.add(attachmentId);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
    }
}
