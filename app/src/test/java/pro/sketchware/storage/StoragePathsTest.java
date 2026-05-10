package pro.sketchware.storage;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.io.File;

public class StoragePathsTest {

    @Test
    public void resolvesLegacySketchwarePathsAgainstConfiguredBase() {
        File base = new File("build/test-storage");
        StoragePaths.initForTests(new File(base, ".sketchware"));

        assertEquals(
                new File(base, ".sketchware/data/123").getPath(),
                StoragePaths.resolveLegacyRelativePath(".sketchware/data/123").getPath()
        );
    }

    @Test
    public void keepsPublicSketchwarePathsBesidePrivateRoot() {
        File base = new File("build/test-storage");
        StoragePaths.initForTests(new File(base, ".sketchware"));

        assertEquals(
                new File(base, "sketchware/signed_apk").getPath(),
                StoragePaths.getSignedApkDir().getPath()
        );
    }
}
