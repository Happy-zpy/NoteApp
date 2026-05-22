package com.noteapp;

import android.app.Application;

import com.noteapp.data.local.AppDatabase;
import com.noteapp.data.local.entity.Category;
import com.noteapp.receiver.NoteReminderReceiver;

public class NoteApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        NoteReminderReceiver.createNotificationChannel(this);
        seedCategories();
    }

    private void seedCategories() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            if (db.categoryDao().getCategoryCountSync() == 0) {
                long now = System.currentTimeMillis();
                db.categoryDao().insertCategory(new Category("Personal", 0xFF2196F3, 1));
                db.categoryDao().insertCategory(new Category("Work", 0xFF4CAF50, 2));
                db.categoryDao().insertCategory(new Category("Passwords", 0xFFFF9800, 3));
                db.categoryDao().insertCategory(new Category("Others", 0xFF9E9E9E, 4));
            }
        });
    }
}
