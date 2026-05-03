package pro.sketchware.utility;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.text.TextUtils;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

public final class ImageImportFileResolver {

    private ImageImportFileResolver() {
    }

    @Nullable
    public static String copyToCache(Context context, Uri uri) {
        String filename = queryDisplayName(context, uri);
        String extension = extensionFromName(filename);
        if (TextUtils.isEmpty(extension)) {
            extension = extensionFromMimeType(context, uri);
        }
        if (TextUtils.isEmpty(extension)) {
            extension = ".png";
        }

        File imageImportDir = new File(context.getCacheDir(), "image_import");
        if (!imageImportDir.exists() && !imageImportDir.mkdirs()) {
            return null;
        }

        File output;
        try {
            output = File.createTempFile("image_", extension, imageImportDir);
        } catch (IOException ignored) {
            return null;
        }

        try (InputStream input = context.getContentResolver().openInputStream(uri);
             FileOutputStream outputStream = new FileOutputStream(output)) {
            if (input == null) {
                return null;
            }
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = input.read(buffer)) != -1) {
                outputStream.write(buffer, 0, read);
            }
            return output.getAbsolutePath();
        } catch (IOException ignored) {
            return null;
        }
    }

    @Nullable
    private static String queryDisplayName(Context context, Uri uri) {
        try (Cursor cursor = context.getContentResolver().query(uri,
                new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (nameIndex >= 0) {
                    return cursor.getString(nameIndex);
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static String extensionFromName(@Nullable String filename) {
        if (TextUtils.isEmpty(filename)) {
            return "";
        }
        if (filename.toLowerCase(Locale.ROOT).endsWith(".9.png")) {
            return ".9.png";
        }
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == filename.length() - 1) {
            return "";
        }
        String extension = filename.substring(dotIndex).toLowerCase(Locale.ROOT);
        return switch (extension) {
            case ".png", ".jpg", ".jpeg", ".webp" -> extension;
            default -> "";
        };
    }

    private static String extensionFromMimeType(Context context, Uri uri) {
        String mimeType = context.getContentResolver().getType(uri);
        if ("image/jpeg".equals(mimeType)) {
            return ".jpg";
        }
        if ("image/webp".equals(mimeType)) {
            return ".webp";
        }
        return ".png";
    }
}
