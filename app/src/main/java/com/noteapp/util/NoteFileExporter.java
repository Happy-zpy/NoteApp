package com.noteapp.util;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.webkit.MimeTypeMap;

import androidx.core.content.FileProvider;

import com.noteapp.data.model.NoteWithCategory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NoteFileExporter {

    public static void shareNote(Context context, NoteWithCategory note) {
        try {
            String content = buildMarkdownContent(note);
            String filename = sanitizeFilename(note.getNote().getTitle()) + ".md";

            File exportDir = new File(context.getCacheDir(), "exports");
            if (!exportDir.exists()) exportDir.mkdirs();

            File file = new File(exportDir, filename);
            int counter = 1;
            while (file.exists()) {
                String name = sanitizeFilename(note.getNote().getTitle()) + "(" + counter + ").md";
                file = new File(exportDir, name);
                counter++;
            }

            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(content.getBytes(StandardCharsets.UTF_8));
            }

            Uri fileUri = FileProvider.getUriForFile(
                    context, context.getPackageName() + ".fileprovider", file
            );

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/markdown");
            shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, note.getNote().getTitle());
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            context.startActivity(Intent.createChooser(shareIntent, "分享笔记"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String buildMarkdownContent(NoteWithCategory note) {
        StringBuilder sb = new StringBuilder();
        sb.append("# ").append(note.getNote().getTitle() != null ? note.getNote().getTitle() : "").append("\n\n");
        if (note.getCategory() != null) {
            sb.append("**分类：** ").append(note.getCategory().getName()).append("\n\n");
        }
        sb.append(note.getNote().getContent() != null ? note.getNote().getContent() : "").append("\n\n");
        sb.append("---\n");
        sb.append("_创建于：").append(formatDate(note.getNote().getCreatedAt()));
        sb.append(" | 修改于：").append(formatDate(note.getNote().getUpdatedAt())).append("_\n");
        return sb.toString();
    }

    private static String sanitizeFilename(String title) {
        if (title == null || title.isEmpty()) return "untitled";
        String sanitized = title.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
        if (sanitized.length() > 60) sanitized = sanitized.substring(0, 60);
        return sanitized.isEmpty() ? "untitled" : sanitized;
    }

    private static String formatDate(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }
}
