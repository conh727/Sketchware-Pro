package pro.sketchware.storage;

import android.content.Context;
import android.os.Build;
import android.os.Environment;

import java.io.File;

public final class StoragePaths {

    private static File sketchwareRoot;

    private StoragePaths() {
    }

    public static synchronized void init(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && Environment.isExternalStorageManager()) {
            sketchwareRoot = new File(Environment.getExternalStorageDirectory(), ".sketchware");
        } else {
            File externalFiles = context.getExternalFilesDir(null);
            if (externalFiles != null) {
                sketchwareRoot = new File(externalFiles, ".sketchware");
            } else {
                sketchwareRoot = new File(context.getFilesDir(), ".sketchware");
            }
        }
        sketchwareRoot.mkdirs();
    }

    static synchronized void initForTests(File root) {
        sketchwareRoot = root;
    }

    public static File getLegacyRoot() {
        return new File(Environment.getExternalStorageDirectory(), ".sketchware");
    }

    public static File getScopedRoot(Context context) {
        File externalFiles = context.getExternalFilesDir(null);
        if (externalFiles != null) {
            return new File(externalFiles, ".sketchware");
        }
        return new File(context.getFilesDir(), ".sketchware");
    }

    public static File getRoot() {
        if (sketchwareRoot == null) {
            throw new IllegalStateException("StoragePaths.init() must be called before storage paths are used");
        }
        return sketchwareRoot;
    }

    public static File getStorageBaseDir() {
        File parent = getRoot().getParentFile();
        return parent != null ? parent : getRoot();
    }

    public static File resolveLegacyRelativePath(String path) {
        return new File(getStorageBaseDir(), path);
    }

    public static File getLibsDir() {
        return sub("libs");
    }

    public static File getLocalLibsDir() {
        return sub("libs/local_libs");
    }

    public static File getMyscDir() {
        return sub("mysc");
    }

    public static File getMyscListDir() {
        return sub("mysc/list");
    }

    public static File getDataDir() {
        return sub("data");
    }

    public static File getDataDir(String scId) {
        return sub("data/" + scId);
    }

    public static File getBakDir() {
        return sub("bak");
    }

    public static File getBakDir(String scId) {
        return sub("bak/" + scId);
    }

    public static File getResourcesDir() {
        return sub("resources");
    }

    public static File getIconsDir() {
        return sub("resources/icons");
    }

    public static File getImagesDir() {
        return sub("resources/images");
    }

    public static File getSoundsDir() {
        return sub("resources/sounds");
    }

    public static File getFontsDir() {
        return sub("resources/fonts");
    }

    public static File getTempImagesDir() {
        return sub("temp/images");
    }

    public static File getTempSoundsDir() {
        return sub("temp/sounds");
    }

    public static File getTempFontsDir() {
        return sub("temp/fonts");
    }

    public static File getTempProjDir() {
        return sub("temp/proj");
    }

    public static File getTempDataDir() {
        return sub("temp/data");
    }

    public static File getSignedApkDir() {
        return publicSub("signed_apk");
    }

    public static File getKeystoreDir() {
        return publicSub("keystore");
    }

    public static File getDownloadApkDir() {
        return sub("download/apk");
    }

    public static File getDownloadDataDir() {
        return sub("download/data");
    }

    public static File getCollectionDir() {
        return sub("collection");
    }

    public static File getUploadDir() {
        return sub("upload");
    }

    public static File getProjectDataPath(String scId, String filename) {
        return new File(getDataDir(scId), filename);
    }

    private static File sub(String relPath) {
        File file = new File(getRoot(), relPath);
        file.mkdirs();
        return file;
    }

    private static File publicSub(String relPath) {
        File file = new File(new File(getStorageBaseDir(), "sketchware"), relPath);
        file.mkdirs();
        return file;
    }
}
