package pro.sketchware.utility;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public final class SafeImageUtils {
    private static final int MAX_SAVE_DIMENSION = 4096;

    private SafeImageUtils() {
    }

    @Nullable
    public static Bitmap decodeTransformedPreview(String path, int exifRotation, int rotationDegrees,
                                                  int scaleX, int scaleY, int maxDimension) {
        Bitmap source = decodeSampledBitmap(path, maxDimension, maxDimension, Bitmap.Config.RGB_565);
        if (source == null) {
            return null;
        }
        try {
            return transform(source, normalizeRotation(exifRotation + rotationDegrees), scaleX, scaleY);
        } catch (OutOfMemoryError ignored) {
            source.recycle();
            return null;
        }
    }

    public static void writeTransformedPng(String sourcePath, String destPath, int rotationDegrees,
                                           int scaleX, int scaleY) throws IOException {
        Bitmap source = decodeSampledBitmap(sourcePath, MAX_SAVE_DIMENSION, MAX_SAVE_DIMENSION, Bitmap.Config.ARGB_8888);
        if (source == null) {
            throw new IOException("Unable to decode image: " + sourcePath);
        }

        Bitmap output;
        try {
            output = transform(source, normalizeRotation(rotationDegrees), scaleX, scaleY);
        } catch (OutOfMemoryError error) {
            source.recycle();
            throw new IOException("Image is too large: " + sourcePath, error);
        }
        File destination = new File(destPath);
        File parent = destination.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Unable to create image directory: " + parent);
        }

        try (FileOutputStream stream = new FileOutputStream(destination)) {
            output.compress(Bitmap.CompressFormat.PNG, 100, stream);
        } finally {
            if (output != source) {
                output.recycle();
            }
            source.recycle();
        }
    }

    public static int readExifRotation(String path) {
        try {
            ExifInterface exif = new ExifInterface(path);
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            return switch (orientation) {
                case ExifInterface.ORIENTATION_ROTATE_90 -> 90;
                case ExifInterface.ORIENTATION_ROTATE_180 -> 180;
                case ExifInterface.ORIENTATION_ROTATE_270 -> 270;
                default -> 0;
            };
        } catch (IOException ignored) {
            return 0;
        }
    }

    public static int normalizeRotation(int rotation) {
        int normalized = rotation % 360;
        return normalized < 0 ? normalized + 360 : normalized;
    }

    @Nullable
    private static Bitmap decodeSampledBitmap(String path, int reqWidth, int reqHeight, Bitmap.Config config) {
        if (path == null || path.isEmpty()) {
            return null;
        }
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null;
        }

        int sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, reqWidth, reqHeight);
        while (sampleSize <= 64) {
            try {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = sampleSize;
                options.inPreferredConfig = config;
                return BitmapFactory.decodeFile(path, options);
            } catch (OutOfMemoryError ignored) {
                sampleSize *= 2;
            }
        }
        return null;
    }

    private static int calculateInSampleSize(int width, int height, int reqWidth, int reqHeight) {
        int inSampleSize = 1;
        while ((height / inSampleSize) > reqHeight || (width / inSampleSize) > reqWidth) {
            inSampleSize *= 2;
        }
        return Math.max(1, inSampleSize);
    }

    private static Bitmap transform(Bitmap source, int rotationDegrees, int scaleX, int scaleY) {
        int safeScaleX = scaleX == 0 ? 1 : scaleX;
        int safeScaleY = scaleY == 0 ? 1 : scaleY;
        if (rotationDegrees == 0 && safeScaleX == 1 && safeScaleY == 1) {
            return source;
        }

        Matrix matrix = new Matrix();
        if (rotationDegrees != 0) {
            matrix.postRotate(rotationDegrees);
        }
        if (safeScaleX != 1 || safeScaleY != 1) {
            matrix.postScale(safeScaleX, safeScaleY);
        }
        return Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(), matrix, true);
    }
}
