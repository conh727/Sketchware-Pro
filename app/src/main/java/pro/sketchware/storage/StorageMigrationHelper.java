package pro.sketchware.storage;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class StorageMigrationHelper {

    private static final String TAG = "StorageMigration";
    private static final String PREFS_NAME = "storage_migration";
    private static final String PREF_DONE = "storage_migration_v1_done";
    private static final String PREF_PENDING_ACCESS = "storage_migration_v1_pending_access";
    private static final String PREF_LAST_ERROR = "storage_migration_v1_last_error";
    private static final String[] MIGRATION_DIRS = {
            "data",
            "mysc",
            "resources",
            "libs",
            "collection",
            "bak",
            "download",
            "upload"
    };

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static boolean migrationRunning;

    private StorageMigrationHelper() {
    }

    public static void migrateIfNeeded(Context context, Callback callback) {
        Context appContext = context.getApplicationContext();
        SharedPreferences prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        File legacyRoot = StoragePaths.getLegacyRoot();
        File scopedRoot = StoragePaths.getScopedRoot(appContext);

        if (prefs.getBoolean(PREF_DONE, false)) {
            deliver(callback, Result.alreadyDone(legacyRoot, scopedRoot));
            return;
        }

        if (sameFile(legacyRoot, scopedRoot)) {
            prefs.edit()
                    .putBoolean(PREF_DONE, true)
                    .putBoolean(PREF_PENDING_ACCESS, false)
                    .remove(PREF_LAST_ERROR)
                    .apply();
            deliver(callback, Result.noLegacyData(legacyRoot, scopedRoot));
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) {
            prefs.edit()
                    .putBoolean(PREF_PENDING_ACCESS, true)
                    .putString(PREF_LAST_ERROR, "All files access is needed to check legacy .sketchware data")
                    .apply();
            deliver(callback, Result.needsStorageAccess(legacyRoot, scopedRoot));
            return;
        }

        if (!legacyRoot.exists()) {
            prefs.edit()
                    .putBoolean(PREF_DONE, true)
                    .putBoolean(PREF_PENDING_ACCESS, false)
                    .remove(PREF_LAST_ERROR)
                    .apply();
            deliver(callback, Result.noLegacyData(legacyRoot, scopedRoot));
            return;
        }

        if (!canReadLegacyRoot(legacyRoot)) {
            prefs.edit()
                    .putBoolean(PREF_PENDING_ACCESS, true)
                    .putString(PREF_LAST_ERROR, "Legacy .sketchware directory is not readable")
                    .apply();
            deliver(callback, Result.needsStorageAccess(legacyRoot, scopedRoot));
            return;
        }

        synchronized (StorageMigrationHelper.class) {
            if (migrationRunning) {
                deliver(callback, Result.running(legacyRoot, scopedRoot));
                return;
            }
            migrationRunning = true;
        }

        EXECUTOR.execute(() -> {
            Result result;
            try {
                scopedRoot.mkdirs();
                MigrationStats stats = new MigrationStats();
                SharedPreferences.Editor editor = prefs.edit()
                        .putBoolean(PREF_PENDING_ACCESS, false)
                        .remove(PREF_LAST_ERROR);

                boolean allDone = true;
                for (String dirName : MIGRATION_DIRS) {
                    String dirPref = dirPreferenceKey(dirName);
                    if (prefs.getBoolean(dirPref, false)) {
                        continue;
                    }

                    File source = new File(legacyRoot, dirName);
                    File target = new File(scopedRoot, dirName);
                    if (!source.exists()) {
                        editor.putBoolean(dirPref, true);
                        continue;
                    }

                    MigrationStats dirStats = new MigrationStats();
                    copyMissingOnly(source, target, dirStats);
                    stats.add(dirStats);
                    if (dirStats.failedFiles == 0) {
                        editor.putBoolean(dirPref, true);
                    } else {
                        allDone = false;
                    }
                }

                if (allDone) {
                    editor.putBoolean(PREF_DONE, true);
                }
                editor.apply();

                result = allDone
                        ? Result.migrated(legacyRoot, scopedRoot, stats)
                        : Result.failed(legacyRoot, scopedRoot, stats, "Some files could not be copied");
            } catch (Exception e) {
                prefs.edit().putString(PREF_LAST_ERROR, e.getMessage()).apply();
                Log.e(TAG, "Failed to migrate legacy storage", e);
                result = Result.failed(legacyRoot, scopedRoot, new MigrationStats(), e.getMessage());
            } finally {
                synchronized (StorageMigrationHelper.class) {
                    migrationRunning = false;
                }
            }
            deliver(callback, result);
        });
    }

    private static boolean canReadLegacyRoot(File legacyRoot) {
        if (!legacyRoot.exists() || !legacyRoot.canRead()) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Environment.isExternalStorageManager();
        }
        return true;
    }

    private static void copyMissingOnly(File source, File target, MigrationStats stats) {
        if (source.isDirectory()) {
            if (!target.exists() && !target.mkdirs()) {
                stats.failedFiles++;
                Log.w(TAG, "Cannot create migration target directory: " + target.getAbsolutePath());
                return;
            }

            File[] children = source.listFiles();
            if (children == null) {
                return;
            }

            for (File child : children) {
                copyMissingOnly(child, new File(target, child.getName()), stats);
            }
            return;
        }

        if (target.exists()) {
            stats.skippedFiles++;
            return;
        }

        File parent = target.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            stats.failedFiles++;
            Log.w(TAG, "Cannot create migration target parent: " + parent.getAbsolutePath());
            return;
        }

        File temp = new File(parent == null ? new File(".") : parent,
                "." + target.getName() + "." + System.nanoTime() + ".tmp");
        try {
            copyFile(source, temp);
            if (!temp.renameTo(target)) {
                throw new IOException("Cannot move temp file to " + target.getAbsolutePath());
            }
            stats.copiedFiles++;
            stats.copiedBytes += source.length();
        } catch (IOException e) {
            stats.failedFiles++;
            Log.e(TAG, "Failed to migrate " + source.getAbsolutePath(), e);
        } finally {
            if (temp.exists() && !temp.delete()) {
                Log.w(TAG, "Failed to delete migration temp file: " + temp.getAbsolutePath());
            }
        }
    }

    private static void copyFile(File source, File target) throws IOException {
        try (FileInputStream input = new FileInputStream(source);
             FileOutputStream output = new FileOutputStream(target)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            output.flush();
            output.getFD().sync();
        }
    }

    private static boolean sameFile(File first, File second) {
        try {
            return first.getCanonicalFile().equals(second.getCanonicalFile());
        } catch (IOException e) {
            return first.getAbsolutePath().equals(second.getAbsolutePath());
        }
    }

    private static String dirPreferenceKey(String dirName) {
        return "storage_migration_v1_dir_" + dirName;
    }

    private static void deliver(Callback callback, Result result) {
        if (callback == null) {
            return;
        }
        MAIN_HANDLER.post(() -> callback.onComplete(result));
    }

    public interface Callback {
        void onComplete(Result result);
    }

    public enum Status {
        ALREADY_DONE,
        NO_LEGACY_DATA,
        NEEDS_STORAGE_ACCESS,
        RUNNING,
        MIGRATED,
        FAILED
    }

    private static final class MigrationStats {
        private int copiedFiles;
        private int skippedFiles;
        private int failedFiles;
        private long copiedBytes;

        private void add(MigrationStats other) {
            copiedFiles += other.copiedFiles;
            skippedFiles += other.skippedFiles;
            failedFiles += other.failedFiles;
            copiedBytes += other.copiedBytes;
        }
    }

    public static final class Result {
        public final Status status;
        public final File legacyRoot;
        public final File scopedRoot;
        public final int copiedFiles;
        public final int skippedFiles;
        public final int failedFiles;
        public final long copiedBytes;
        public final String message;

        private Result(Status status, File legacyRoot, File scopedRoot, MigrationStats stats, String message) {
            this.status = status;
            this.legacyRoot = legacyRoot;
            this.scopedRoot = scopedRoot;
            this.copiedFiles = stats.copiedFiles;
            this.skippedFiles = stats.skippedFiles;
            this.failedFiles = stats.failedFiles;
            this.copiedBytes = stats.copiedBytes;
            this.message = message;
        }

        private static Result alreadyDone(File legacyRoot, File scopedRoot) {
            return new Result(Status.ALREADY_DONE, legacyRoot, scopedRoot, new MigrationStats(), null);
        }

        private static Result noLegacyData(File legacyRoot, File scopedRoot) {
            return new Result(Status.NO_LEGACY_DATA, legacyRoot, scopedRoot, new MigrationStats(), null);
        }

        private static Result needsStorageAccess(File legacyRoot, File scopedRoot) {
            return new Result(Status.NEEDS_STORAGE_ACCESS, legacyRoot, scopedRoot, new MigrationStats(), null);
        }

        private static Result running(File legacyRoot, File scopedRoot) {
            return new Result(Status.RUNNING, legacyRoot, scopedRoot, new MigrationStats(), null);
        }

        private static Result migrated(File legacyRoot, File scopedRoot, MigrationStats stats) {
            return new Result(Status.MIGRATED, legacyRoot, scopedRoot, stats, null);
        }

        private static Result failed(File legacyRoot, File scopedRoot, MigrationStats stats, String message) {
            return new Result(Status.FAILED, legacyRoot, scopedRoot, stats, message);
        }
    }
}
