package com.example.cuisine.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Environment;
import androidx.core.content.FileProvider;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public final class CameraHelper {
    private CameraHelper() {}

    /** Crée un fichier image vide dans le dossier privé de l'application. */
    public static File createImageFile(Context context) throws IOException {
        File dir = new File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "dishes");
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, "dish_" + System.currentTimeMillis() + ".jpg");
    }

    public static Uri toUri(Context context, File file) {
        return FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", file);
    }

    /** Redimensionne (côté max 1024 px) et compresse en JPEG qualité 80. À appeler hors du thread principal. */
    public static File compress(File source) throws IOException {
        Bitmap bmp = BitmapFactory.decodeFile(source.getAbsolutePath());
        if (bmp == null) return source;
        int max = 1024;
        float ratio = Math.min(1f, (float) max / Math.max(bmp.getWidth(), bmp.getHeight()));
        Bitmap scaled = Bitmap.createScaledBitmap(bmp, Math.round(bmp.getWidth() * ratio),
                Math.round(bmp.getHeight() * ratio), true);
        try (FileOutputStream out = new FileOutputStream(source)) {
            scaled.compress(Bitmap.CompressFormat.JPEG, 80, out);
        }
        return source;
    }
}
