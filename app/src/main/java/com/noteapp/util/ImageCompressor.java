package com.noteapp.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class ImageCompressor {

    private static final int MAX_DIMENSION = 1920;
    private static final int JPEG_QUALITY = 80;

    public static String copyAndCompress(Context context, Uri sourceUri, File destDir) {
        try {
            if (!destDir.exists()) destDir.mkdirs();

            String filename = System.currentTimeMillis() + ".jpg";
            File destFile = new File(destDir, filename);

            // First, copy to temp to get input stream
            File tempFile = new File(context.getCacheDir(), "temp_image");
            try (InputStream inputStream = context.getContentResolver().openInputStream(sourceUri);
                 FileOutputStream tempOut = new FileOutputStream(tempFile)) {
                if (inputStream == null) return null;
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    tempOut.write(buffer, 0, bytesRead);
                }
            }

            // Decode bitmap with sampling
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(tempFile.getAbsolutePath(), options);

            int sampleSize = 1;
            while (options.outWidth / sampleSize > MAX_DIMENSION ||
                   options.outHeight / sampleSize > MAX_DIMENSION) {
                sampleSize *= 2;
            }

            options.inJustDecodeBounds = false;
            options.inSampleSize = sampleSize;
            Bitmap bitmap = BitmapFactory.decodeFile(tempFile.getAbsolutePath(), options);

            if (bitmap == null) {
                tempFile.delete();
                return null;
            }

            // Compress and save
            try (FileOutputStream out = new FileOutputStream(destFile)) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out);
            }

            bitmap.recycle();
            tempFile.delete();

            return destFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
