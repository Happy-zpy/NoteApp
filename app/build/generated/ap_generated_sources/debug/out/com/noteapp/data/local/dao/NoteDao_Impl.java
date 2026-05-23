package com.noteapp.data.local.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.collection.LongSparseArray;
import androidx.lifecycle.LiveData;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.RelationUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.noteapp.data.local.entity.Category;
import com.noteapp.data.local.entity.ImageAttachment;
import com.noteapp.data.local.entity.Note;
import com.noteapp.data.model.NoteWithCategory;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class NoteDao_Impl implements NoteDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Note> __insertionAdapterOfNote;

  private final EntityDeletionOrUpdateAdapter<Note> __deletionAdapterOfNote;

  private final EntityDeletionOrUpdateAdapter<Note> __updateAdapterOfNote;

  private final SharedSQLiteStatement __preparedStmtOfDeleteNoteById;

  private final SharedSQLiteStatement __preparedStmtOfSetFavorite;

  private final SharedSQLiteStatement __preparedStmtOfArchiveNote;

  private final SharedSQLiteStatement __preparedStmtOfSetCompleted;

  private final SharedSQLiteStatement __preparedStmtOfClearReminder;

  public NoteDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfNote = new EntityInsertionAdapter<Note>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `notes` (`id`,`title`,`content`,`category_id`,`is_favorite`,`is_archived`,`created_at`,`updated_at`,`is_encrypted`,`encryption_salt`,`encryption_iv`,`reminder_time`,`has_reminder`,`folder_id`,`is_completed`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Note entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getTitle() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getTitle());
        }
        if (entity.getContent() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getContent());
        }
        if (entity.getCategoryId() == null) {
          statement.bindNull(4);
        } else {
          statement.bindLong(4, entity.getCategoryId());
        }
        final int _tmp = entity.isFavorite() ? 1 : 0;
        statement.bindLong(5, _tmp);
        final int _tmp_1 = entity.isArchived() ? 1 : 0;
        statement.bindLong(6, _tmp_1);
        statement.bindLong(7, entity.getCreatedAt());
        statement.bindLong(8, entity.getUpdatedAt());
        final int _tmp_2 = entity.isEncrypted() ? 1 : 0;
        statement.bindLong(9, _tmp_2);
        if (entity.getEncryptionSalt() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getEncryptionSalt());
        }
        if (entity.getEncryptionIv() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getEncryptionIv());
        }
        statement.bindLong(12, entity.getReminderTime());
        final int _tmp_3 = entity.hasReminder() ? 1 : 0;
        statement.bindLong(13, _tmp_3);
        if (entity.getFolderId() == null) {
          statement.bindNull(14);
        } else {
          statement.bindLong(14, entity.getFolderId());
        }
        final int _tmp_4 = entity.isCompleted() ? 1 : 0;
        statement.bindLong(15, _tmp_4);
      }
    };
    this.__deletionAdapterOfNote = new EntityDeletionOrUpdateAdapter<Note>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `notes` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Note entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfNote = new EntityDeletionOrUpdateAdapter<Note>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `notes` SET `id` = ?,`title` = ?,`content` = ?,`category_id` = ?,`is_favorite` = ?,`is_archived` = ?,`created_at` = ?,`updated_at` = ?,`is_encrypted` = ?,`encryption_salt` = ?,`encryption_iv` = ?,`reminder_time` = ?,`has_reminder` = ?,`folder_id` = ?,`is_completed` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Note entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getTitle() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getTitle());
        }
        if (entity.getContent() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getContent());
        }
        if (entity.getCategoryId() == null) {
          statement.bindNull(4);
        } else {
          statement.bindLong(4, entity.getCategoryId());
        }
        final int _tmp = entity.isFavorite() ? 1 : 0;
        statement.bindLong(5, _tmp);
        final int _tmp_1 = entity.isArchived() ? 1 : 0;
        statement.bindLong(6, _tmp_1);
        statement.bindLong(7, entity.getCreatedAt());
        statement.bindLong(8, entity.getUpdatedAt());
        final int _tmp_2 = entity.isEncrypted() ? 1 : 0;
        statement.bindLong(9, _tmp_2);
        if (entity.getEncryptionSalt() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getEncryptionSalt());
        }
        if (entity.getEncryptionIv() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getEncryptionIv());
        }
        statement.bindLong(12, entity.getReminderTime());
        final int _tmp_3 = entity.hasReminder() ? 1 : 0;
        statement.bindLong(13, _tmp_3);
        if (entity.getFolderId() == null) {
          statement.bindNull(14);
        } else {
          statement.bindLong(14, entity.getFolderId());
        }
        final int _tmp_4 = entity.isCompleted() ? 1 : 0;
        statement.bindLong(15, _tmp_4);
        statement.bindLong(16, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteNoteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM notes WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSetFavorite = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE notes SET is_favorite = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfArchiveNote = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE notes SET is_archived = 1 WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSetCompleted = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE notes SET is_completed = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfClearReminder = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE notes SET has_reminder = 0, reminder_time = 0 WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public long insertNote(final Note note) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfNote.insertAndReturnId(note);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteNote(final Note note) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfNote.handle(note);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void updateNote(final Note note) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfNote.handle(note);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteNoteById(final long id) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteNoteById.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteNoteById.release(_stmt);
    }
  }

  @Override
  public void setFavorite(final long id, final boolean isFavorite) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfSetFavorite.acquire();
    int _argIndex = 1;
    final int _tmp = isFavorite ? 1 : 0;
    _stmt.bindLong(_argIndex, _tmp);
    _argIndex = 2;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfSetFavorite.release(_stmt);
    }
  }

  @Override
  public void archiveNote(final long id) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfArchiveNote.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfArchiveNote.release(_stmt);
    }
  }

  @Override
  public void setCompleted(final long id, final boolean completed) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfSetCompleted.acquire();
    int _argIndex = 1;
    final int _tmp = completed ? 1 : 0;
    _stmt.bindLong(_argIndex, _tmp);
    _argIndex = 2;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfSetCompleted.release(_stmt);
    }
  }

  @Override
  public void clearReminder(final long id) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfClearReminder.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfClearReminder.release(_stmt);
    }
  }

  @Override
  public LiveData<List<NoteWithCategory>> getAllNotes() {
    final String _sql = "SELECT * FROM notes WHERE is_archived = 0 AND folder_id IS NULL ORDER BY updated_at DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"categories",
        "image_attachments", "notes"}, true, new Callable<List<NoteWithCategory>>() {
      @Override
      @Nullable
      public List<NoteWithCategory> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
            final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "category_id");
            final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "is_favorite");
            final int _cursorIndexOfIsArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "is_archived");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
            final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
            final int _cursorIndexOfIsEncrypted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_encrypted");
            final int _cursorIndexOfEncryptionSalt = CursorUtil.getColumnIndexOrThrow(_cursor, "encryption_salt");
            final int _cursorIndexOfEncryptionIv = CursorUtil.getColumnIndexOrThrow(_cursor, "encryption_iv");
            final int _cursorIndexOfReminderTime = CursorUtil.getColumnIndexOrThrow(_cursor, "reminder_time");
            final int _cursorIndexOfHasReminder = CursorUtil.getColumnIndexOrThrow(_cursor, "has_reminder");
            final int _cursorIndexOfFolderId = CursorUtil.getColumnIndexOrThrow(_cursor, "folder_id");
            final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_completed");
            final LongSparseArray<Category> _collectionCategory = new LongSparseArray<Category>();
            final LongSparseArray<ArrayList<ImageAttachment>> _collectionAttachments = new LongSparseArray<ArrayList<ImageAttachment>>();
            while (_cursor.moveToNext()) {
              final Long _tmpKey;
              if (_cursor.isNull(_cursorIndexOfCategoryId)) {
                _tmpKey = null;
              } else {
                _tmpKey = _cursor.getLong(_cursorIndexOfCategoryId);
              }
              if (_tmpKey != null) {
                _collectionCategory.put(_tmpKey, null);
              }
              final Long _tmpKey_1;
              if (_cursor.isNull(_cursorIndexOfId)) {
                _tmpKey_1 = null;
              } else {
                _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              }
              if (_tmpKey_1 != null) {
                if (!_collectionAttachments.containsKey(_tmpKey_1)) {
                  _collectionAttachments.put(_tmpKey_1, new ArrayList<ImageAttachment>());
                }
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipcategoriesAscomNoteappDataLocalEntityCategory(_collectionCategory);
            __fetchRelationshipimageAttachmentsAscomNoteappDataLocalEntityImageAttachment(_collectionAttachments);
            final List<NoteWithCategory> _result = new ArrayList<NoteWithCategory>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final NoteWithCategory _item;
              final Note _tmpNote;
              if (!(_cursor.isNull(_cursorIndexOfId) && _cursor.isNull(_cursorIndexOfTitle) && _cursor.isNull(_cursorIndexOfContent) && _cursor.isNull(_cursorIndexOfCategoryId) && _cursor.isNull(_cursorIndexOfIsFavorite) && _cursor.isNull(_cursorIndexOfIsArchived) && _cursor.isNull(_cursorIndexOfCreatedAt) && _cursor.isNull(_cursorIndexOfUpdatedAt) && _cursor.isNull(_cursorIndexOfIsEncrypted) && _cursor.isNull(_cursorIndexOfEncryptionSalt) && _cursor.isNull(_cursorIndexOfEncryptionIv) && _cursor.isNull(_cursorIndexOfReminderTime) && _cursor.isNull(_cursorIndexOfHasReminder) && _cursor.isNull(_cursorIndexOfFolderId) && _cursor.isNull(_cursorIndexOfIsCompleted))) {
                final String _tmpTitle;
                if (_cursor.isNull(_cursorIndexOfTitle)) {
                  _tmpTitle = null;
                } else {
                  _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
                }
                final String _tmpContent;
                if (_cursor.isNull(_cursorIndexOfContent)) {
                  _tmpContent = null;
                } else {
                  _tmpContent = _cursor.getString(_cursorIndexOfContent);
                }
                final Long _tmpCategoryId;
                if (_cursor.isNull(_cursorIndexOfCategoryId)) {
                  _tmpCategoryId = null;
                } else {
                  _tmpCategoryId = _cursor.getLong(_cursorIndexOfCategoryId);
                }
                _tmpNote = new Note(_tmpTitle,_tmpContent,_tmpCategoryId);
                final long _tmpId;
                _tmpId = _cursor.getLong(_cursorIndexOfId);
                _tmpNote.setId(_tmpId);
                final boolean _tmpIsFavorite;
                final int _tmp;
                _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
                _tmpIsFavorite = _tmp != 0;
                _tmpNote.setFavorite(_tmpIsFavorite);
                final boolean _tmpIsArchived;
                final int _tmp_1;
                _tmp_1 = _cursor.getInt(_cursorIndexOfIsArchived);
                _tmpIsArchived = _tmp_1 != 0;
                _tmpNote.setArchived(_tmpIsArchived);
                final long _tmpCreatedAt;
                _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
                _tmpNote.setCreatedAt(_tmpCreatedAt);
                final long _tmpUpdatedAt;
                _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
                _tmpNote.setUpdatedAt(_tmpUpdatedAt);
                final boolean _tmpIsEncrypted;
                final int _tmp_2;
                _tmp_2 = _cursor.getInt(_cursorIndexOfIsEncrypted);
                _tmpIsEncrypted = _tmp_2 != 0;
                _tmpNote.setEncrypted(_tmpIsEncrypted);
                final String _tmpEncryptionSalt;
                if (_cursor.isNull(_cursorIndexOfEncryptionSalt)) {
                  _tmpEncryptionSalt = null;
                } else {
                  _tmpEncryptionSalt = _cursor.getString(_cursorIndexOfEncryptionSalt);
                }
                _tmpNote.setEncryptionSalt(_tmpEncryptionSalt);
                final String _tmpEncryptionIv;
                if (_cursor.isNull(_cursorIndexOfEncryptionIv)) {
                  _tmpEncryptionIv = null;
                } else {
                  _tmpEncryptionIv = _cursor.getString(_cursorIndexOfEncryptionIv);
                }
                _tmpNote.setEncryptionIv(_tmpEncryptionIv);
                final long _tmpReminderTime;
                _tmpReminderTime = _cursor.getLong(_cursorIndexOfReminderTime);
                _tmpNote.setReminderTime(_tmpReminderTime);
                final boolean _tmpHasReminder;
                final int _tmp_3;
                _tmp_3 = _cursor.getInt(_cursorIndexOfHasReminder);
                _tmpHasReminder = _tmp_3 != 0;
                _tmpNote.setHasReminder(_tmpHasReminder);
                final Long _tmpFolderId;
                if (_cursor.isNull(_cursorIndexOfFolderId)) {
                  _tmpFolderId = null;
                } else {
                  _tmpFolderId = _cursor.getLong(_cursorIndexOfFolderId);
                }
                _tmpNote.setFolderId(_tmpFolderId);
                final boolean _tmpIsCompleted;
                final int _tmp_4;
                _tmp_4 = _cursor.getInt(_cursorIndexOfIsCompleted);
                _tmpIsCompleted = _tmp_4 != 0;
                _tmpNote.setCompleted(_tmpIsCompleted);
              } else {
                _tmpNote = null;
              }
              final Category _tmpCategory;
              final Long _tmpKey_2;
              if (_cursor.isNull(_cursorIndexOfCategoryId)) {
                _tmpKey_2 = null;
              } else {
                _tmpKey_2 = _cursor.getLong(_cursorIndexOfCategoryId);
              }
              if (_tmpKey_2 != null) {
                _tmpCategory = _collectionCategory.get(_tmpKey_2);
              } else {
                _tmpCategory = null;
              }
              final ArrayList<ImageAttachment> _tmpAttachmentsCollection;
              final Long _tmpKey_3;
              if (_cursor.isNull(_cursorIndexOfId)) {
                _tmpKey_3 = null;
              } else {
                _tmpKey_3 = _cursor.getLong(_cursorIndexOfId);
              }
              if (_tmpKey_3 != null) {
                _tmpAttachmentsCollection = _collectionAttachments.get(_tmpKey_3);
              } else {
                _tmpAttachmentsCollection = new ArrayList<ImageAttachment>();
              }
              _item = new NoteWithCategory();
              _item.note = _tmpNote;
              _item.category = _tmpCategory;
              _item.attachments = _tmpAttachmentsCollection;
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<List<NoteWithCategory>> getNotesByCategory(final long categoryId) {
    final String _sql = "SELECT * FROM notes WHERE category_id = ? AND is_archived = 0 AND folder_id IS NULL ORDER BY updated_at DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, categoryId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"categories",
        "image_attachments", "notes"}, true, new Callable<List<NoteWithCategory>>() {
      @Override
      @Nullable
      public List<NoteWithCategory> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
            final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "category_id");
            final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "is_favorite");
            final int _cursorIndexOfIsArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "is_archived");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
            final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
            final int _cursorIndexOfIsEncrypted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_encrypted");
            final int _cursorIndexOfEncryptionSalt = CursorUtil.getColumnIndexOrThrow(_cursor, "encryption_salt");
            final int _cursorIndexOfEncryptionIv = CursorUtil.getColumnIndexOrThrow(_cursor, "encryption_iv");
            final int _cursorIndexOfReminderTime = CursorUtil.getColumnIndexOrThrow(_cursor, "reminder_time");
            final int _cursorIndexOfHasReminder = CursorUtil.getColumnIndexOrThrow(_cursor, "has_reminder");
            final int _cursorIndexOfFolderId = CursorUtil.getColumnIndexOrThrow(_cursor, "folder_id");
            final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_completed");
            final LongSparseArray<Category> _collectionCategory = new LongSparseArray<Category>();
            final LongSparseArray<ArrayList<ImageAttachment>> _collectionAttachments = new LongSparseArray<ArrayList<ImageAttachment>>();
            while (_cursor.moveToNext()) {
              final Long _tmpKey;
              if (_cursor.isNull(_cursorIndexOfCategoryId)) {
                _tmpKey = null;
              } else {
                _tmpKey = _cursor.getLong(_cursorIndexOfCategoryId);
              }
              if (_tmpKey != null) {
                _collectionCategory.put(_tmpKey, null);
              }
              final Long _tmpKey_1;
              if (_cursor.isNull(_cursorIndexOfId)) {
                _tmpKey_1 = null;
              } else {
                _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              }
              if (_tmpKey_1 != null) {
                if (!_collectionAttachments.containsKey(_tmpKey_1)) {
                  _collectionAttachments.put(_tmpKey_1, new ArrayList<ImageAttachment>());
                }
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipcategoriesAscomNoteappDataLocalEntityCategory(_collectionCategory);
            __fetchRelationshipimageAttachmentsAscomNoteappDataLocalEntityImageAttachment(_collectionAttachments);
            final List<NoteWithCategory> _result = new ArrayList<NoteWithCategory>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final NoteWithCategory _item;
              final Note _tmpNote;
              if (!(_cursor.isNull(_cursorIndexOfId) && _cursor.isNull(_cursorIndexOfTitle) && _cursor.isNull(_cursorIndexOfContent) && _cursor.isNull(_cursorIndexOfCategoryId) && _cursor.isNull(_cursorIndexOfIsFavorite) && _cursor.isNull(_cursorIndexOfIsArchived) && _cursor.isNull(_cursorIndexOfCreatedAt) && _cursor.isNull(_cursorIndexOfUpdatedAt) && _cursor.isNull(_cursorIndexOfIsEncrypted) && _cursor.isNull(_cursorIndexOfEncryptionSalt) && _cursor.isNull(_cursorIndexOfEncryptionIv) && _cursor.isNull(_cursorIndexOfReminderTime) && _cursor.isNull(_cursorIndexOfHasReminder) && _cursor.isNull(_cursorIndexOfFolderId) && _cursor.isNull(_cursorIndexOfIsCompleted))) {
                final String _tmpTitle;
                if (_cursor.isNull(_cursorIndexOfTitle)) {
                  _tmpTitle = null;
                } else {
                  _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
                }
                final String _tmpContent;
                if (_cursor.isNull(_cursorIndexOfContent)) {
                  _tmpContent = null;
                } else {
                  _tmpContent = _cursor.getString(_cursorIndexOfContent);
                }
                final Long _tmpCategoryId;
                if (_cursor.isNull(_cursorIndexOfCategoryId)) {
                  _tmpCategoryId = null;
                } else {
                  _tmpCategoryId = _cursor.getLong(_cursorIndexOfCategoryId);
                }
                _tmpNote = new Note(_tmpTitle,_tmpContent,_tmpCategoryId);
                final long _tmpId;
                _tmpId = _cursor.getLong(_cursorIndexOfId);
                _tmpNote.setId(_tmpId);
                final boolean _tmpIsFavorite;
                final int _tmp;
                _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
                _tmpIsFavorite = _tmp != 0;
                _tmpNote.setFavorite(_tmpIsFavorite);
                final boolean _tmpIsArchived;
                final int _tmp_1;
                _tmp_1 = _cursor.getInt(_cursorIndexOfIsArchived);
                _tmpIsArchived = _tmp_1 != 0;
                _tmpNote.setArchived(_tmpIsArchived);
                final long _tmpCreatedAt;
                _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
                _tmpNote.setCreatedAt(_tmpCreatedAt);
                final long _tmpUpdatedAt;
                _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
                _tmpNote.setUpdatedAt(_tmpUpdatedAt);
                final boolean _tmpIsEncrypted;
                final int _tmp_2;
                _tmp_2 = _cursor.getInt(_cursorIndexOfIsEncrypted);
                _tmpIsEncrypted = _tmp_2 != 0;
                _tmpNote.setEncrypted(_tmpIsEncrypted);
                final String _tmpEncryptionSalt;
                if (_cursor.isNull(_cursorIndexOfEncryptionSalt)) {
                  _tmpEncryptionSalt = null;
                } else {
                  _tmpEncryptionSalt = _cursor.getString(_cursorIndexOfEncryptionSalt);
                }
                _tmpNote.setEncryptionSalt(_tmpEncryptionSalt);
                final String _tmpEncryptionIv;
                if (_cursor.isNull(_cursorIndexOfEncryptionIv)) {
                  _tmpEncryptionIv = null;
                } else {
                  _tmpEncryptionIv = _cursor.getString(_cursorIndexOfEncryptionIv);
                }
                _tmpNote.setEncryptionIv(_tmpEncryptionIv);
                final long _tmpReminderTime;
                _tmpReminderTime = _cursor.getLong(_cursorIndexOfReminderTime);
                _tmpNote.setReminderTime(_tmpReminderTime);
                final boolean _tmpHasReminder;
                final int _tmp_3;
                _tmp_3 = _cursor.getInt(_cursorIndexOfHasReminder);
                _tmpHasReminder = _tmp_3 != 0;
                _tmpNote.setHasReminder(_tmpHasReminder);
                final Long _tmpFolderId;
                if (_cursor.isNull(_cursorIndexOfFolderId)) {
                  _tmpFolderId = null;
                } else {
                  _tmpFolderId = _cursor.getLong(_cursorIndexOfFolderId);
                }
                _tmpNote.setFolderId(_tmpFolderId);
                final boolean _tmpIsCompleted;
                final int _tmp_4;
                _tmp_4 = _cursor.getInt(_cursorIndexOfIsCompleted);
                _tmpIsCompleted = _tmp_4 != 0;
                _tmpNote.setCompleted(_tmpIsCompleted);
              } else {
                _tmpNote = null;
              }
              final Category _tmpCategory;
              final Long _tmpKey_2;
              if (_cursor.isNull(_cursorIndexOfCategoryId)) {
                _tmpKey_2 = null;
              } else {
                _tmpKey_2 = _cursor.getLong(_cursorIndexOfCategoryId);
              }
              if (_tmpKey_2 != null) {
                _tmpCategory = _collectionCategory.get(_tmpKey_2);
              } else {
                _tmpCategory = null;
              }
              final ArrayList<ImageAttachment> _tmpAttachmentsCollection;
              final Long _tmpKey_3;
              if (_cursor.isNull(_cursorIndexOfId)) {
                _tmpKey_3 = null;
              } else {
                _tmpKey_3 = _cursor.getLong(_cursorIndexOfId);
              }
              if (_tmpKey_3 != null) {
                _tmpAttachmentsCollection = _collectionAttachments.get(_tmpKey_3);
              } else {
                _tmpAttachmentsCollection = new ArrayList<ImageAttachment>();
              }
              _item = new NoteWithCategory();
              _item.note = _tmpNote;
              _item.category = _tmpCategory;
              _item.attachments = _tmpAttachmentsCollection;
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<List<NoteWithCategory>> getUncategorizedNotes() {
    final String _sql = "SELECT * FROM notes WHERE category_id IS NULL AND is_archived = 0 AND folder_id IS NULL ORDER BY updated_at DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"categories",
        "image_attachments", "notes"}, true, new Callable<List<NoteWithCategory>>() {
      @Override
      @Nullable
      public List<NoteWithCategory> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
            final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "category_id");
            final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "is_favorite");
            final int _cursorIndexOfIsArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "is_archived");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
            final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
            final int _cursorIndexOfIsEncrypted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_encrypted");
            final int _cursorIndexOfEncryptionSalt = CursorUtil.getColumnIndexOrThrow(_cursor, "encryption_salt");
            final int _cursorIndexOfEncryptionIv = CursorUtil.getColumnIndexOrThrow(_cursor, "encryption_iv");
            final int _cursorIndexOfReminderTime = CursorUtil.getColumnIndexOrThrow(_cursor, "reminder_time");
            final int _cursorIndexOfHasReminder = CursorUtil.getColumnIndexOrThrow(_cursor, "has_reminder");
            final int _cursorIndexOfFolderId = CursorUtil.getColumnIndexOrThrow(_cursor, "folder_id");
            final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_completed");
            final LongSparseArray<Category> _collectionCategory = new LongSparseArray<Category>();
            final LongSparseArray<ArrayList<ImageAttachment>> _collectionAttachments = new LongSparseArray<ArrayList<ImageAttachment>>();
            while (_cursor.moveToNext()) {
              final Long _tmpKey;
              if (_cursor.isNull(_cursorIndexOfCategoryId)) {
                _tmpKey = null;
              } else {
                _tmpKey = _cursor.getLong(_cursorIndexOfCategoryId);
              }
              if (_tmpKey != null) {
                _collectionCategory.put(_tmpKey, null);
              }
              final Long _tmpKey_1;
              if (_cursor.isNull(_cursorIndexOfId)) {
                _tmpKey_1 = null;
              } else {
                _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              }
              if (_tmpKey_1 != null) {
                if (!_collectionAttachments.containsKey(_tmpKey_1)) {
                  _collectionAttachments.put(_tmpKey_1, new ArrayList<ImageAttachment>());
                }
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipcategoriesAscomNoteappDataLocalEntityCategory(_collectionCategory);
            __fetchRelationshipimageAttachmentsAscomNoteappDataLocalEntityImageAttachment(_collectionAttachments);
            final List<NoteWithCategory> _result = new ArrayList<NoteWithCategory>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final NoteWithCategory _item;
              final Note _tmpNote;
              if (!(_cursor.isNull(_cursorIndexOfId) && _cursor.isNull(_cursorIndexOfTitle) && _cursor.isNull(_cursorIndexOfContent) && _cursor.isNull(_cursorIndexOfCategoryId) && _cursor.isNull(_cursorIndexOfIsFavorite) && _cursor.isNull(_cursorIndexOfIsArchived) && _cursor.isNull(_cursorIndexOfCreatedAt) && _cursor.isNull(_cursorIndexOfUpdatedAt) && _cursor.isNull(_cursorIndexOfIsEncrypted) && _cursor.isNull(_cursorIndexOfEncryptionSalt) && _cursor.isNull(_cursorIndexOfEncryptionIv) && _cursor.isNull(_cursorIndexOfReminderTime) && _cursor.isNull(_cursorIndexOfHasReminder) && _cursor.isNull(_cursorIndexOfFolderId) && _cursor.isNull(_cursorIndexOfIsCompleted))) {
                final String _tmpTitle;
                if (_cursor.isNull(_cursorIndexOfTitle)) {
                  _tmpTitle = null;
                } else {
                  _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
                }
                final String _tmpContent;
                if (_cursor.isNull(_cursorIndexOfContent)) {
                  _tmpContent = null;
                } else {
                  _tmpContent = _cursor.getString(_cursorIndexOfContent);
                }
                final Long _tmpCategoryId;
                if (_cursor.isNull(_cursorIndexOfCategoryId)) {
                  _tmpCategoryId = null;
                } else {
                  _tmpCategoryId = _cursor.getLong(_cursorIndexOfCategoryId);
                }
                _tmpNote = new Note(_tmpTitle,_tmpContent,_tmpCategoryId);
                final long _tmpId;
                _tmpId = _cursor.getLong(_cursorIndexOfId);
                _tmpNote.setId(_tmpId);
                final boolean _tmpIsFavorite;
                final int _tmp;
                _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
                _tmpIsFavorite = _tmp != 0;
                _tmpNote.setFavorite(_tmpIsFavorite);
                final boolean _tmpIsArchived;
                final int _tmp_1;
                _tmp_1 = _cursor.getInt(_cursorIndexOfIsArchived);
                _tmpIsArchived = _tmp_1 != 0;
                _tmpNote.setArchived(_tmpIsArchived);
                final long _tmpCreatedAt;
                _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
                _tmpNote.setCreatedAt(_tmpCreatedAt);
                final long _tmpUpdatedAt;
                _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
                _tmpNote.setUpdatedAt(_tmpUpdatedAt);
                final boolean _tmpIsEncrypted;
                final int _tmp_2;
                _tmp_2 = _cursor.getInt(_cursorIndexOfIsEncrypted);
                _tmpIsEncrypted = _tmp_2 != 0;
                _tmpNote.setEncrypted(_tmpIsEncrypted);
                final String _tmpEncryptionSalt;
                if (_cursor.isNull(_cursorIndexOfEncryptionSalt)) {
                  _tmpEncryptionSalt = null;
                } else {
                  _tmpEncryptionSalt = _cursor.getString(_cursorIndexOfEncryptionSalt);
                }
                _tmpNote.setEncryptionSalt(_tmpEncryptionSalt);
                final String _tmpEncryptionIv;
                if (_cursor.isNull(_cursorIndexOfEncryptionIv)) {
                  _tmpEncryptionIv = null;
                } else {
                  _tmpEncryptionIv = _cursor.getString(_cursorIndexOfEncryptionIv);
                }
                _tmpNote.setEncryptionIv(_tmpEncryptionIv);
                final long _tmpReminderTime;
                _tmpReminderTime = _cursor.getLong(_cursorIndexOfReminderTime);
                _tmpNote.setReminderTime(_tmpReminderTime);
                final boolean _tmpHasReminder;
                final int _tmp_3;
                _tmp_3 = _cursor.getInt(_cursorIndexOfHasReminder);
                _tmpHasReminder = _tmp_3 != 0;
                _tmpNote.setHasReminder(_tmpHasReminder);
                final Long _tmpFolderId;
                if (_cursor.isNull(_cursorIndexOfFolderId)) {
                  _tmpFolderId = null;
                } else {
                  _tmpFolderId = _cursor.getLong(_cursorIndexOfFolderId);
                }
                _tmpNote.setFolderId(_tmpFolderId);
                final boolean _tmpIsCompleted;
                final int _tmp_4;
                _tmp_4 = _cursor.getInt(_cursorIndexOfIsCompleted);
                _tmpIsCompleted = _tmp_4 != 0;
                _tmpNote.setCompleted(_tmpIsCompleted);
              } else {
                _tmpNote = null;
              }
              final Category _tmpCategory;
              final Long _tmpKey_2;
              if (_cursor.isNull(_cursorIndexOfCategoryId)) {
                _tmpKey_2 = null;
              } else {
                _tmpKey_2 = _cursor.getLong(_cursorIndexOfCategoryId);
              }
              if (_tmpKey_2 != null) {
                _tmpCategory = _collectionCategory.get(_tmpKey_2);
              } else {
                _tmpCategory = null;
              }
              final ArrayList<ImageAttachment> _tmpAttachmentsCollection;
              final Long _tmpKey_3;
              if (_cursor.isNull(_cursorIndexOfId)) {
                _tmpKey_3 = null;
              } else {
                _tmpKey_3 = _cursor.getLong(_cursorIndexOfId);
              }
              if (_tmpKey_3 != null) {
                _tmpAttachmentsCollection = _collectionAttachments.get(_tmpKey_3);
              } else {
                _tmpAttachmentsCollection = new ArrayList<ImageAttachment>();
              }
              _item = new NoteWithCategory();
              _item.note = _tmpNote;
              _item.category = _tmpCategory;
              _item.attachments = _tmpAttachmentsCollection;
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<List<NoteWithCategory>> getNotesByFolder(final long folderId) {
    final String _sql = "SELECT * FROM notes WHERE folder_id = ? AND is_archived = 0 ORDER BY updated_at DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, folderId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"categories",
        "image_attachments", "notes"}, true, new Callable<List<NoteWithCategory>>() {
      @Override
      @Nullable
      public List<NoteWithCategory> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
            final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "category_id");
            final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "is_favorite");
            final int _cursorIndexOfIsArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "is_archived");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
            final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
            final int _cursorIndexOfIsEncrypted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_encrypted");
            final int _cursorIndexOfEncryptionSalt = CursorUtil.getColumnIndexOrThrow(_cursor, "encryption_salt");
            final int _cursorIndexOfEncryptionIv = CursorUtil.getColumnIndexOrThrow(_cursor, "encryption_iv");
            final int _cursorIndexOfReminderTime = CursorUtil.getColumnIndexOrThrow(_cursor, "reminder_time");
            final int _cursorIndexOfHasReminder = CursorUtil.getColumnIndexOrThrow(_cursor, "has_reminder");
            final int _cursorIndexOfFolderId = CursorUtil.getColumnIndexOrThrow(_cursor, "folder_id");
            final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_completed");
            final LongSparseArray<Category> _collectionCategory = new LongSparseArray<Category>();
            final LongSparseArray<ArrayList<ImageAttachment>> _collectionAttachments = new LongSparseArray<ArrayList<ImageAttachment>>();
            while (_cursor.moveToNext()) {
              final Long _tmpKey;
              if (_cursor.isNull(_cursorIndexOfCategoryId)) {
                _tmpKey = null;
              } else {
                _tmpKey = _cursor.getLong(_cursorIndexOfCategoryId);
              }
              if (_tmpKey != null) {
                _collectionCategory.put(_tmpKey, null);
              }
              final Long _tmpKey_1;
              if (_cursor.isNull(_cursorIndexOfId)) {
                _tmpKey_1 = null;
              } else {
                _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              }
              if (_tmpKey_1 != null) {
                if (!_collectionAttachments.containsKey(_tmpKey_1)) {
                  _collectionAttachments.put(_tmpKey_1, new ArrayList<ImageAttachment>());
                }
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipcategoriesAscomNoteappDataLocalEntityCategory(_collectionCategory);
            __fetchRelationshipimageAttachmentsAscomNoteappDataLocalEntityImageAttachment(_collectionAttachments);
            final List<NoteWithCategory> _result = new ArrayList<NoteWithCategory>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final NoteWithCategory _item;
              final Note _tmpNote;
              if (!(_cursor.isNull(_cursorIndexOfId) && _cursor.isNull(_cursorIndexOfTitle) && _cursor.isNull(_cursorIndexOfContent) && _cursor.isNull(_cursorIndexOfCategoryId) && _cursor.isNull(_cursorIndexOfIsFavorite) && _cursor.isNull(_cursorIndexOfIsArchived) && _cursor.isNull(_cursorIndexOfCreatedAt) && _cursor.isNull(_cursorIndexOfUpdatedAt) && _cursor.isNull(_cursorIndexOfIsEncrypted) && _cursor.isNull(_cursorIndexOfEncryptionSalt) && _cursor.isNull(_cursorIndexOfEncryptionIv) && _cursor.isNull(_cursorIndexOfReminderTime) && _cursor.isNull(_cursorIndexOfHasReminder) && _cursor.isNull(_cursorIndexOfFolderId) && _cursor.isNull(_cursorIndexOfIsCompleted))) {
                final String _tmpTitle;
                if (_cursor.isNull(_cursorIndexOfTitle)) {
                  _tmpTitle = null;
                } else {
                  _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
                }
                final String _tmpContent;
                if (_cursor.isNull(_cursorIndexOfContent)) {
                  _tmpContent = null;
                } else {
                  _tmpContent = _cursor.getString(_cursorIndexOfContent);
                }
                final Long _tmpCategoryId;
                if (_cursor.isNull(_cursorIndexOfCategoryId)) {
                  _tmpCategoryId = null;
                } else {
                  _tmpCategoryId = _cursor.getLong(_cursorIndexOfCategoryId);
                }
                _tmpNote = new Note(_tmpTitle,_tmpContent,_tmpCategoryId);
                final long _tmpId;
                _tmpId = _cursor.getLong(_cursorIndexOfId);
                _tmpNote.setId(_tmpId);
                final boolean _tmpIsFavorite;
                final int _tmp;
                _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
                _tmpIsFavorite = _tmp != 0;
                _tmpNote.setFavorite(_tmpIsFavorite);
                final boolean _tmpIsArchived;
                final int _tmp_1;
                _tmp_1 = _cursor.getInt(_cursorIndexOfIsArchived);
                _tmpIsArchived = _tmp_1 != 0;
                _tmpNote.setArchived(_tmpIsArchived);
                final long _tmpCreatedAt;
                _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
                _tmpNote.setCreatedAt(_tmpCreatedAt);
                final long _tmpUpdatedAt;
                _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
                _tmpNote.setUpdatedAt(_tmpUpdatedAt);
                final boolean _tmpIsEncrypted;
                final int _tmp_2;
                _tmp_2 = _cursor.getInt(_cursorIndexOfIsEncrypted);
                _tmpIsEncrypted = _tmp_2 != 0;
                _tmpNote.setEncrypted(_tmpIsEncrypted);
                final String _tmpEncryptionSalt;
                if (_cursor.isNull(_cursorIndexOfEncryptionSalt)) {
                  _tmpEncryptionSalt = null;
                } else {
                  _tmpEncryptionSalt = _cursor.getString(_cursorIndexOfEncryptionSalt);
                }
                _tmpNote.setEncryptionSalt(_tmpEncryptionSalt);
                final String _tmpEncryptionIv;
                if (_cursor.isNull(_cursorIndexOfEncryptionIv)) {
                  _tmpEncryptionIv = null;
                } else {
                  _tmpEncryptionIv = _cursor.getString(_cursorIndexOfEncryptionIv);
                }
                _tmpNote.setEncryptionIv(_tmpEncryptionIv);
                final long _tmpReminderTime;
                _tmpReminderTime = _cursor.getLong(_cursorIndexOfReminderTime);
                _tmpNote.setReminderTime(_tmpReminderTime);
                final boolean _tmpHasReminder;
                final int _tmp_3;
                _tmp_3 = _cursor.getInt(_cursorIndexOfHasReminder);
                _tmpHasReminder = _tmp_3 != 0;
                _tmpNote.setHasReminder(_tmpHasReminder);
                final Long _tmpFolderId;
                if (_cursor.isNull(_cursorIndexOfFolderId)) {
                  _tmpFolderId = null;
                } else {
                  _tmpFolderId = _cursor.getLong(_cursorIndexOfFolderId);
                }
                _tmpNote.setFolderId(_tmpFolderId);
                final boolean _tmpIsCompleted;
                final int _tmp_4;
                _tmp_4 = _cursor.getInt(_cursorIndexOfIsCompleted);
                _tmpIsCompleted = _tmp_4 != 0;
                _tmpNote.setCompleted(_tmpIsCompleted);
              } else {
                _tmpNote = null;
              }
              final Category _tmpCategory;
              final Long _tmpKey_2;
              if (_cursor.isNull(_cursorIndexOfCategoryId)) {
                _tmpKey_2 = null;
              } else {
                _tmpKey_2 = _cursor.getLong(_cursorIndexOfCategoryId);
              }
              if (_tmpKey_2 != null) {
                _tmpCategory = _collectionCategory.get(_tmpKey_2);
              } else {
                _tmpCategory = null;
              }
              final ArrayList<ImageAttachment> _tmpAttachmentsCollection;
              final Long _tmpKey_3;
              if (_cursor.isNull(_cursorIndexOfId)) {
                _tmpKey_3 = null;
              } else {
                _tmpKey_3 = _cursor.getLong(_cursorIndexOfId);
              }
              if (_tmpKey_3 != null) {
                _tmpAttachmentsCollection = _collectionAttachments.get(_tmpKey_3);
              } else {
                _tmpAttachmentsCollection = new ArrayList<ImageAttachment>();
              }
              _item = new NoteWithCategory();
              _item.note = _tmpNote;
              _item.category = _tmpCategory;
              _item.attachments = _tmpAttachmentsCollection;
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<List<NoteWithCategory>> searchNotes(final String query) {
    final String _sql = "SELECT * FROM notes WHERE is_archived = 0 AND (title LIKE '%' || ? || '%' OR content LIKE '%' || ? || '%') ORDER BY updated_at DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    if (query == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, query);
    }
    _argIndex = 2;
    if (query == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, query);
    }
    return __db.getInvalidationTracker().createLiveData(new String[] {"categories",
        "image_attachments", "notes"}, true, new Callable<List<NoteWithCategory>>() {
      @Override
      @Nullable
      public List<NoteWithCategory> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
            final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "category_id");
            final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "is_favorite");
            final int _cursorIndexOfIsArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "is_archived");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
            final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
            final int _cursorIndexOfIsEncrypted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_encrypted");
            final int _cursorIndexOfEncryptionSalt = CursorUtil.getColumnIndexOrThrow(_cursor, "encryption_salt");
            final int _cursorIndexOfEncryptionIv = CursorUtil.getColumnIndexOrThrow(_cursor, "encryption_iv");
            final int _cursorIndexOfReminderTime = CursorUtil.getColumnIndexOrThrow(_cursor, "reminder_time");
            final int _cursorIndexOfHasReminder = CursorUtil.getColumnIndexOrThrow(_cursor, "has_reminder");
            final int _cursorIndexOfFolderId = CursorUtil.getColumnIndexOrThrow(_cursor, "folder_id");
            final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_completed");
            final LongSparseArray<Category> _collectionCategory = new LongSparseArray<Category>();
            final LongSparseArray<ArrayList<ImageAttachment>> _collectionAttachments = new LongSparseArray<ArrayList<ImageAttachment>>();
            while (_cursor.moveToNext()) {
              final Long _tmpKey;
              if (_cursor.isNull(_cursorIndexOfCategoryId)) {
                _tmpKey = null;
              } else {
                _tmpKey = _cursor.getLong(_cursorIndexOfCategoryId);
              }
              if (_tmpKey != null) {
                _collectionCategory.put(_tmpKey, null);
              }
              final Long _tmpKey_1;
              if (_cursor.isNull(_cursorIndexOfId)) {
                _tmpKey_1 = null;
              } else {
                _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              }
              if (_tmpKey_1 != null) {
                if (!_collectionAttachments.containsKey(_tmpKey_1)) {
                  _collectionAttachments.put(_tmpKey_1, new ArrayList<ImageAttachment>());
                }
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipcategoriesAscomNoteappDataLocalEntityCategory(_collectionCategory);
            __fetchRelationshipimageAttachmentsAscomNoteappDataLocalEntityImageAttachment(_collectionAttachments);
            final List<NoteWithCategory> _result = new ArrayList<NoteWithCategory>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final NoteWithCategory _item;
              final Note _tmpNote;
              if (!(_cursor.isNull(_cursorIndexOfId) && _cursor.isNull(_cursorIndexOfTitle) && _cursor.isNull(_cursorIndexOfContent) && _cursor.isNull(_cursorIndexOfCategoryId) && _cursor.isNull(_cursorIndexOfIsFavorite) && _cursor.isNull(_cursorIndexOfIsArchived) && _cursor.isNull(_cursorIndexOfCreatedAt) && _cursor.isNull(_cursorIndexOfUpdatedAt) && _cursor.isNull(_cursorIndexOfIsEncrypted) && _cursor.isNull(_cursorIndexOfEncryptionSalt) && _cursor.isNull(_cursorIndexOfEncryptionIv) && _cursor.isNull(_cursorIndexOfReminderTime) && _cursor.isNull(_cursorIndexOfHasReminder) && _cursor.isNull(_cursorIndexOfFolderId) && _cursor.isNull(_cursorIndexOfIsCompleted))) {
                final String _tmpTitle;
                if (_cursor.isNull(_cursorIndexOfTitle)) {
                  _tmpTitle = null;
                } else {
                  _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
                }
                final String _tmpContent;
                if (_cursor.isNull(_cursorIndexOfContent)) {
                  _tmpContent = null;
                } else {
                  _tmpContent = _cursor.getString(_cursorIndexOfContent);
                }
                final Long _tmpCategoryId;
                if (_cursor.isNull(_cursorIndexOfCategoryId)) {
                  _tmpCategoryId = null;
                } else {
                  _tmpCategoryId = _cursor.getLong(_cursorIndexOfCategoryId);
                }
                _tmpNote = new Note(_tmpTitle,_tmpContent,_tmpCategoryId);
                final long _tmpId;
                _tmpId = _cursor.getLong(_cursorIndexOfId);
                _tmpNote.setId(_tmpId);
                final boolean _tmpIsFavorite;
                final int _tmp;
                _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
                _tmpIsFavorite = _tmp != 0;
                _tmpNote.setFavorite(_tmpIsFavorite);
                final boolean _tmpIsArchived;
                final int _tmp_1;
                _tmp_1 = _cursor.getInt(_cursorIndexOfIsArchived);
                _tmpIsArchived = _tmp_1 != 0;
                _tmpNote.setArchived(_tmpIsArchived);
                final long _tmpCreatedAt;
                _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
                _tmpNote.setCreatedAt(_tmpCreatedAt);
                final long _tmpUpdatedAt;
                _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
                _tmpNote.setUpdatedAt(_tmpUpdatedAt);
                final boolean _tmpIsEncrypted;
                final int _tmp_2;
                _tmp_2 = _cursor.getInt(_cursorIndexOfIsEncrypted);
                _tmpIsEncrypted = _tmp_2 != 0;
                _tmpNote.setEncrypted(_tmpIsEncrypted);
                final String _tmpEncryptionSalt;
                if (_cursor.isNull(_cursorIndexOfEncryptionSalt)) {
                  _tmpEncryptionSalt = null;
                } else {
                  _tmpEncryptionSalt = _cursor.getString(_cursorIndexOfEncryptionSalt);
                }
                _tmpNote.setEncryptionSalt(_tmpEncryptionSalt);
                final String _tmpEncryptionIv;
                if (_cursor.isNull(_cursorIndexOfEncryptionIv)) {
                  _tmpEncryptionIv = null;
                } else {
                  _tmpEncryptionIv = _cursor.getString(_cursorIndexOfEncryptionIv);
                }
                _tmpNote.setEncryptionIv(_tmpEncryptionIv);
                final long _tmpReminderTime;
                _tmpReminderTime = _cursor.getLong(_cursorIndexOfReminderTime);
                _tmpNote.setReminderTime(_tmpReminderTime);
                final boolean _tmpHasReminder;
                final int _tmp_3;
                _tmp_3 = _cursor.getInt(_cursorIndexOfHasReminder);
                _tmpHasReminder = _tmp_3 != 0;
                _tmpNote.setHasReminder(_tmpHasReminder);
                final Long _tmpFolderId;
                if (_cursor.isNull(_cursorIndexOfFolderId)) {
                  _tmpFolderId = null;
                } else {
                  _tmpFolderId = _cursor.getLong(_cursorIndexOfFolderId);
                }
                _tmpNote.setFolderId(_tmpFolderId);
                final boolean _tmpIsCompleted;
                final int _tmp_4;
                _tmp_4 = _cursor.getInt(_cursorIndexOfIsCompleted);
                _tmpIsCompleted = _tmp_4 != 0;
                _tmpNote.setCompleted(_tmpIsCompleted);
              } else {
                _tmpNote = null;
              }
              final Category _tmpCategory;
              final Long _tmpKey_2;
              if (_cursor.isNull(_cursorIndexOfCategoryId)) {
                _tmpKey_2 = null;
              } else {
                _tmpKey_2 = _cursor.getLong(_cursorIndexOfCategoryId);
              }
              if (_tmpKey_2 != null) {
                _tmpCategory = _collectionCategory.get(_tmpKey_2);
              } else {
                _tmpCategory = null;
              }
              final ArrayList<ImageAttachment> _tmpAttachmentsCollection;
              final Long _tmpKey_3;
              if (_cursor.isNull(_cursorIndexOfId)) {
                _tmpKey_3 = null;
              } else {
                _tmpKey_3 = _cursor.getLong(_cursorIndexOfId);
              }
              if (_tmpKey_3 != null) {
                _tmpAttachmentsCollection = _collectionAttachments.get(_tmpKey_3);
              } else {
                _tmpAttachmentsCollection = new ArrayList<ImageAttachment>();
              }
              _item = new NoteWithCategory();
              _item.note = _tmpNote;
              _item.category = _tmpCategory;
              _item.attachments = _tmpAttachmentsCollection;
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<NoteWithCategory> getNoteById(final long id) {
    final String _sql = "SELECT * FROM notes WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    return __db.getInvalidationTracker().createLiveData(new String[] {"categories",
        "image_attachments", "notes"}, true, new Callable<NoteWithCategory>() {
      @Override
      @Nullable
      public NoteWithCategory call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
            final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "category_id");
            final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "is_favorite");
            final int _cursorIndexOfIsArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "is_archived");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
            final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
            final int _cursorIndexOfIsEncrypted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_encrypted");
            final int _cursorIndexOfEncryptionSalt = CursorUtil.getColumnIndexOrThrow(_cursor, "encryption_salt");
            final int _cursorIndexOfEncryptionIv = CursorUtil.getColumnIndexOrThrow(_cursor, "encryption_iv");
            final int _cursorIndexOfReminderTime = CursorUtil.getColumnIndexOrThrow(_cursor, "reminder_time");
            final int _cursorIndexOfHasReminder = CursorUtil.getColumnIndexOrThrow(_cursor, "has_reminder");
            final int _cursorIndexOfFolderId = CursorUtil.getColumnIndexOrThrow(_cursor, "folder_id");
            final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_completed");
            final LongSparseArray<Category> _collectionCategory = new LongSparseArray<Category>();
            final LongSparseArray<ArrayList<ImageAttachment>> _collectionAttachments = new LongSparseArray<ArrayList<ImageAttachment>>();
            while (_cursor.moveToNext()) {
              final Long _tmpKey;
              if (_cursor.isNull(_cursorIndexOfCategoryId)) {
                _tmpKey = null;
              } else {
                _tmpKey = _cursor.getLong(_cursorIndexOfCategoryId);
              }
              if (_tmpKey != null) {
                _collectionCategory.put(_tmpKey, null);
              }
              final Long _tmpKey_1;
              if (_cursor.isNull(_cursorIndexOfId)) {
                _tmpKey_1 = null;
              } else {
                _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              }
              if (_tmpKey_1 != null) {
                if (!_collectionAttachments.containsKey(_tmpKey_1)) {
                  _collectionAttachments.put(_tmpKey_1, new ArrayList<ImageAttachment>());
                }
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipcategoriesAscomNoteappDataLocalEntityCategory(_collectionCategory);
            __fetchRelationshipimageAttachmentsAscomNoteappDataLocalEntityImageAttachment(_collectionAttachments);
            final NoteWithCategory _result;
            if (_cursor.moveToFirst()) {
              final Note _tmpNote;
              if (!(_cursor.isNull(_cursorIndexOfId) && _cursor.isNull(_cursorIndexOfTitle) && _cursor.isNull(_cursorIndexOfContent) && _cursor.isNull(_cursorIndexOfCategoryId) && _cursor.isNull(_cursorIndexOfIsFavorite) && _cursor.isNull(_cursorIndexOfIsArchived) && _cursor.isNull(_cursorIndexOfCreatedAt) && _cursor.isNull(_cursorIndexOfUpdatedAt) && _cursor.isNull(_cursorIndexOfIsEncrypted) && _cursor.isNull(_cursorIndexOfEncryptionSalt) && _cursor.isNull(_cursorIndexOfEncryptionIv) && _cursor.isNull(_cursorIndexOfReminderTime) && _cursor.isNull(_cursorIndexOfHasReminder) && _cursor.isNull(_cursorIndexOfFolderId) && _cursor.isNull(_cursorIndexOfIsCompleted))) {
                final String _tmpTitle;
                if (_cursor.isNull(_cursorIndexOfTitle)) {
                  _tmpTitle = null;
                } else {
                  _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
                }
                final String _tmpContent;
                if (_cursor.isNull(_cursorIndexOfContent)) {
                  _tmpContent = null;
                } else {
                  _tmpContent = _cursor.getString(_cursorIndexOfContent);
                }
                final Long _tmpCategoryId;
                if (_cursor.isNull(_cursorIndexOfCategoryId)) {
                  _tmpCategoryId = null;
                } else {
                  _tmpCategoryId = _cursor.getLong(_cursorIndexOfCategoryId);
                }
                _tmpNote = new Note(_tmpTitle,_tmpContent,_tmpCategoryId);
                final long _tmpId;
                _tmpId = _cursor.getLong(_cursorIndexOfId);
                _tmpNote.setId(_tmpId);
                final boolean _tmpIsFavorite;
                final int _tmp;
                _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
                _tmpIsFavorite = _tmp != 0;
                _tmpNote.setFavorite(_tmpIsFavorite);
                final boolean _tmpIsArchived;
                final int _tmp_1;
                _tmp_1 = _cursor.getInt(_cursorIndexOfIsArchived);
                _tmpIsArchived = _tmp_1 != 0;
                _tmpNote.setArchived(_tmpIsArchived);
                final long _tmpCreatedAt;
                _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
                _tmpNote.setCreatedAt(_tmpCreatedAt);
                final long _tmpUpdatedAt;
                _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
                _tmpNote.setUpdatedAt(_tmpUpdatedAt);
                final boolean _tmpIsEncrypted;
                final int _tmp_2;
                _tmp_2 = _cursor.getInt(_cursorIndexOfIsEncrypted);
                _tmpIsEncrypted = _tmp_2 != 0;
                _tmpNote.setEncrypted(_tmpIsEncrypted);
                final String _tmpEncryptionSalt;
                if (_cursor.isNull(_cursorIndexOfEncryptionSalt)) {
                  _tmpEncryptionSalt = null;
                } else {
                  _tmpEncryptionSalt = _cursor.getString(_cursorIndexOfEncryptionSalt);
                }
                _tmpNote.setEncryptionSalt(_tmpEncryptionSalt);
                final String _tmpEncryptionIv;
                if (_cursor.isNull(_cursorIndexOfEncryptionIv)) {
                  _tmpEncryptionIv = null;
                } else {
                  _tmpEncryptionIv = _cursor.getString(_cursorIndexOfEncryptionIv);
                }
                _tmpNote.setEncryptionIv(_tmpEncryptionIv);
                final long _tmpReminderTime;
                _tmpReminderTime = _cursor.getLong(_cursorIndexOfReminderTime);
                _tmpNote.setReminderTime(_tmpReminderTime);
                final boolean _tmpHasReminder;
                final int _tmp_3;
                _tmp_3 = _cursor.getInt(_cursorIndexOfHasReminder);
                _tmpHasReminder = _tmp_3 != 0;
                _tmpNote.setHasReminder(_tmpHasReminder);
                final Long _tmpFolderId;
                if (_cursor.isNull(_cursorIndexOfFolderId)) {
                  _tmpFolderId = null;
                } else {
                  _tmpFolderId = _cursor.getLong(_cursorIndexOfFolderId);
                }
                _tmpNote.setFolderId(_tmpFolderId);
                final boolean _tmpIsCompleted;
                final int _tmp_4;
                _tmp_4 = _cursor.getInt(_cursorIndexOfIsCompleted);
                _tmpIsCompleted = _tmp_4 != 0;
                _tmpNote.setCompleted(_tmpIsCompleted);
              } else {
                _tmpNote = null;
              }
              final Category _tmpCategory;
              final Long _tmpKey_2;
              if (_cursor.isNull(_cursorIndexOfCategoryId)) {
                _tmpKey_2 = null;
              } else {
                _tmpKey_2 = _cursor.getLong(_cursorIndexOfCategoryId);
              }
              if (_tmpKey_2 != null) {
                _tmpCategory = _collectionCategory.get(_tmpKey_2);
              } else {
                _tmpCategory = null;
              }
              final ArrayList<ImageAttachment> _tmpAttachmentsCollection;
              final Long _tmpKey_3;
              if (_cursor.isNull(_cursorIndexOfId)) {
                _tmpKey_3 = null;
              } else {
                _tmpKey_3 = _cursor.getLong(_cursorIndexOfId);
              }
              if (_tmpKey_3 != null) {
                _tmpAttachmentsCollection = _collectionAttachments.get(_tmpKey_3);
              } else {
                _tmpAttachmentsCollection = new ArrayList<ImageAttachment>();
              }
              _result = new NoteWithCategory();
              _result.note = _tmpNote;
              _result.category = _tmpCategory;
              _result.attachments = _tmpAttachmentsCollection;
            } else {
              _result = null;
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }

  private void __fetchRelationshipcategoriesAscomNoteappDataLocalEntityCategory(
      @NonNull final LongSparseArray<Category> _map) {
    if (_map.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchLongSparseArray(_map, false, (map) -> {
        __fetchRelationshipcategoriesAscomNoteappDataLocalEntityCategory(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `id`,`name`,`color`,`sort_order`,`created_at` FROM `categories` WHERE `id` IN (");
    final int _inputSize = _map.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _stmt = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (int i = 0; i < _map.size(); i++) {
      final long _item = _map.keyAt(i);
      _stmt.bindLong(_argIndex, _item);
      _argIndex++;
    }
    final Cursor _cursor = DBUtil.query(__db, _stmt, false, null);
    try {
      final int _itemKeyIndex = CursorUtil.getColumnIndex(_cursor, "id");
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfName = 1;
      final int _cursorIndexOfColor = 2;
      final int _cursorIndexOfSortOrder = 3;
      final int _cursorIndexOfCreatedAt = 4;
      while (_cursor.moveToNext()) {
        final long _tmpKey;
        _tmpKey = _cursor.getLong(_itemKeyIndex);
        if (_map.containsKey(_tmpKey)) {
          final Category _item_1;
          final String _tmpName;
          if (_cursor.isNull(_cursorIndexOfName)) {
            _tmpName = null;
          } else {
            _tmpName = _cursor.getString(_cursorIndexOfName);
          }
          final int _tmpColor;
          _tmpColor = _cursor.getInt(_cursorIndexOfColor);
          final int _tmpSortOrder;
          _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
          _item_1 = new Category(_tmpName,_tmpColor,_tmpSortOrder);
          final long _tmpId;
          _tmpId = _cursor.getLong(_cursorIndexOfId);
          _item_1.setId(_tmpId);
          final long _tmpCreatedAt;
          _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
          _item_1.setCreatedAt(_tmpCreatedAt);
          _map.put(_tmpKey, _item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }

  private void __fetchRelationshipimageAttachmentsAscomNoteappDataLocalEntityImageAttachment(
      @NonNull final LongSparseArray<ArrayList<ImageAttachment>> _map) {
    if (_map.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchLongSparseArray(_map, true, (map) -> {
        __fetchRelationshipimageAttachmentsAscomNoteappDataLocalEntityImageAttachment(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `id`,`note_id`,`file_path`,`display_order`,`created_at` FROM `image_attachments` WHERE `note_id` IN (");
    final int _inputSize = _map.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _stmt = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (int i = 0; i < _map.size(); i++) {
      final long _item = _map.keyAt(i);
      _stmt.bindLong(_argIndex, _item);
      _argIndex++;
    }
    final Cursor _cursor = DBUtil.query(__db, _stmt, false, null);
    try {
      final int _itemKeyIndex = CursorUtil.getColumnIndex(_cursor, "note_id");
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfNoteId = 1;
      final int _cursorIndexOfFilePath = 2;
      final int _cursorIndexOfDisplayOrder = 3;
      final int _cursorIndexOfCreatedAt = 4;
      while (_cursor.moveToNext()) {
        final long _tmpKey;
        _tmpKey = _cursor.getLong(_itemKeyIndex);
        final ArrayList<ImageAttachment> _tmpRelation = _map.get(_tmpKey);
        if (_tmpRelation != null) {
          final ImageAttachment _item_1;
          final long _tmpNoteId;
          _tmpNoteId = _cursor.getLong(_cursorIndexOfNoteId);
          final String _tmpFilePath;
          if (_cursor.isNull(_cursorIndexOfFilePath)) {
            _tmpFilePath = null;
          } else {
            _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
          }
          final int _tmpDisplayOrder;
          _tmpDisplayOrder = _cursor.getInt(_cursorIndexOfDisplayOrder);
          _item_1 = new ImageAttachment(_tmpNoteId,_tmpFilePath,_tmpDisplayOrder);
          final long _tmpId;
          _tmpId = _cursor.getLong(_cursorIndexOfId);
          _item_1.setId(_tmpId);
          final long _tmpCreatedAt;
          _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
          _item_1.setCreatedAt(_tmpCreatedAt);
          _tmpRelation.add(_item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }
}
