package com.noteapp.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.noteapp.data.local.dao.CategoryDao;
import com.noteapp.data.local.dao.ImageAttachmentDao;
import com.noteapp.data.local.dao.NoteDao;
import com.noteapp.data.local.dao.NoteFolderDao;
import com.noteapp.data.local.entity.Category;
import com.noteapp.data.local.entity.ImageAttachment;
import com.noteapp.data.local.entity.Note;
import com.noteapp.data.local.entity.NoteFolder;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
    entities = {Note.class, Category.class, ImageAttachment.class, NoteFolder.class},
    version = 5,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract NoteDao noteDao();
    public abstract CategoryDao categoryDao();
    public abstract ImageAttachmentDao imageAttachmentDao();
    public abstract NoteFolderDao noteFolderDao();

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        AppDatabase.class,
                        "note_app_db"
                    )
                    .fallbackToDestructiveMigration()
                    .build();
                }
            }
        }
        return INSTANCE;
    }
}
