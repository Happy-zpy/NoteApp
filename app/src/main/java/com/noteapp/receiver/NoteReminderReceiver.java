package com.noteapp.receiver;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.noteapp.data.local.AppDatabase;
import com.noteapp.ui.editor.EditorActivity;

public class NoteReminderReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "note_reminder_channel";
    private static final String ACTION_STOP = "com.noteapp.STOP";

    private static Ringtone currentRingtone;

    public static void stopRingtone() {
        if (currentRingtone != null) {
            if (currentRingtone.isPlaying()) currentRingtone.stop();
            currentRingtone = null;
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        int noteId = intent.getIntExtra("noteId", -1);

        if (ACTION_STOP.equals(intent.getAction())) {
            stopRingtone();
            clearReminder(context, noteId);
            cancelNotification(context, noteId);
            return;
        }

        // Normal trigger
        long lNoteId = intent.getLongExtra("noteId", -1);
        String title = intent.getStringExtra("noteTitle");
        if (title == null) title = "提醒";

        createChannel(context);

        // Open note
        Intent openIntent = new Intent(context, EditorActivity.class);
        openIntent.putExtra("noteId", lNoteId);
        openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent openPending = PendingIntent.getActivity(
                context, (int) lNoteId, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Stop button
        Intent stopIntent = new Intent(context, NoteReminderReceiver.class);
        stopIntent.setAction(ACTION_STOP);
        stopIntent.putExtra("noteId", (int) lNoteId);
        PendingIntent stopPending = PendingIntent.getBroadcast(
                context, (int) lNoteId, stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("📝 " + title)
                .setContentText("笔记提醒时间到了")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(openPending)
                .setDeleteIntent(stopPending)
                .setVibrate(new long[]{0, 500, 200, 500})
                .addAction(android.R.drawable.ic_menu_close_clear_cancel, "关闭", stopPending);

        NotificationManager manager = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify((int) lNoteId, builder.build());
        }

        playRingtone(context);
    }

    private static void clearReminder(Context context, long noteId) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(context.getApplicationContext());
            db.noteDao().clearReminder(noteId);
        });
    }

    private static void playRingtone(Context context) {
        stopRingtone();
        Uri sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        if (sound == null) sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        if (sound != null) {
            currentRingtone = RingtoneManager.getRingtone(context, sound);
            if (currentRingtone != null) currentRingtone.play();
        }
    }

    private static void cancelNotification(Context context, int noteId) {
        NotificationManager manager = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) manager.cancel(noteId);
    }

    private static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "笔记提醒", NotificationManager.IMPORTANCE_HIGH);
            channel.enableVibration(true);
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }
}
