package pro.sketchware.utility;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import a.a.a.wq;
import mod.jbk.util.LogUtil;

public final class SafeProjectSave {
    private static final String TAG = "SafeProjectSave";
    private static final long MAX_SNAPSHOT_BYTES = 25L * 1024L * 1024L;
    private static final long MAX_FILE_BYTES = 4L * 1024L * 1024L;

    private SafeProjectSave() {
    }

    public static void snapshot(String scId) {
        if (scId == null || scId.isEmpty()) {
            return;
        }

        File backupRoot = new File(wq.a(scId), "safe-save");
        File next = new File(backupRoot, "next");
        File latest = new File(backupRoot, "latest");
        File previous = new File(backupRoot, "previous");

        try {
            FileUtil.deleteFile(next.getAbsolutePath());
            if (!next.mkdirs() && !next.isDirectory()) {
                throw new IOException("Cannot create " + next.getAbsolutePath());
            }

            CopyBudget budget = new CopyBudget();
            copyIfPossible(new File(wq.c(scId)), new File(next, "project-list"), budget);
            copyIfPossible(new File(wq.b(scId)), new File(next, "project-data"), budget);
            FileUtil.writeFile(new File(next, "snapshot.info").getAbsolutePath(),
                    "sc_id=" + scId + "\ncreatedAt=" + System.currentTimeMillis() + "\nbytes=" + budget.bytes);

            FileUtil.deleteFile(previous.getAbsolutePath());
            if (latest.exists() && !latest.renameTo(previous)) {
                FileUtil.deleteFile(latest.getAbsolutePath());
            }
            if (!next.renameTo(latest)) {
                throw new IOException("Cannot promote safe-save snapshot");
            }
        } catch (Exception exception) {
            LogUtil.w(TAG, "Failed to create safe-save snapshot for project " + scId, exception);
            FileUtil.deleteFile(next.getAbsolutePath());
        }
    }

    private static void copyIfPossible(File source, File target, CopyBudget budget) throws IOException {
        if (!source.exists() || budget.bytes >= MAX_SNAPSHOT_BYTES) {
            return;
        }

        if (source.isDirectory()) {
            if (shouldSkipDirectory(source)) {
                return;
            }
            if (!target.exists() && !target.mkdirs()) {
                throw new IOException("Cannot create " + target.getAbsolutePath());
            }

            File[] children = source.listFiles();
            if (children == null) {
                return;
            }
            for (File child : children) {
                copyIfPossible(child, new File(target, child.getName()), budget);
                if (budget.bytes >= MAX_SNAPSHOT_BYTES) {
                    return;
                }
            }
            return;
        }

        if (!source.isFile() || source.length() > MAX_FILE_BYTES
                || budget.bytes + source.length() > MAX_SNAPSHOT_BYTES) {
            return;
        }

        copyFile(source, target);
        budget.bytes += source.length();
    }

    private static boolean shouldSkipDirectory(File directory) {
        String name = directory.getName();
        return name.equals("bin")
                || name.equals("build")
                || name.equals(".gradle")
                || name.equals("cache")
                || name.equals("backups")
                || name.equals("safe-save");
    }

    private static void copyFile(File source, File target) throws IOException {
        File parent = target.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Cannot create " + parent.getAbsolutePath());
        }

        try (FileInputStream inputStream = new FileInputStream(source);
             FileOutputStream outputStream = new FileOutputStream(target, false)) {
            byte[] buffer = new byte[8192];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.flush();
            try {
                outputStream.getFD().sync();
            } catch (IOException ignored) {
                // Some external-storage providers do not support fsync.
            }
        }
    }

    private static final class CopyBudget {
        private long bytes;
    }
}
