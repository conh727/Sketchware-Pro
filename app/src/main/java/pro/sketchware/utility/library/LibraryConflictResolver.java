package pro.sketchware.utility.library;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import a.a.a.Jp;
import a.a.a.ProjectBuilder;
import mod.agus.jcoderz.dex.ClassDef;
import mod.agus.jcoderz.dex.Dex;
import mod.jbk.build.BuiltInLibraries;
import mod.jbk.util.LogUtil;

public final class LibraryConflictResolver {
    private static final String TAG = "LibraryConflictResolver";

    private LibraryConflictResolver() {
    }

    public static ArrayList<HashMap<String, Object>> filterLocalLibraries(
            ProjectBuilder builder,
            List<HashMap<String, Object>> localLibraries
    ) {
        ArrayList<HashMap<String, Object>> acceptedLibraries = new ArrayList<>();
        Set<String> preferredClasses = collectPreferredClasses(builder);
        Set<String> acceptedClasses = new HashSet<>(preferredClasses);
        boolean androidxAlreadyAvailable = containsAndroidxClasses(acceptedClasses);

        for (HashMap<String, Object> localLibrary : localLibraries) {
            Set<String> libraryClasses = collectLocalLibraryClasses(localLibrary);
            if (libraryClasses.isEmpty()) {
                acceptedLibraries.add(localLibrary);
                continue;
            }

            Set<String> duplicateClasses = intersection(libraryClasses, acceptedClasses);
            boolean fullyDuplicate = duplicateClasses.size() == libraryClasses.size();
            boolean frameworkConflict = isFrameworkLibrary(libraryClasses) && !duplicateClasses.isEmpty();
            boolean legacySupportConflict = androidxAlreadyAvailable && containsLegacySupportClasses(libraryClasses);

            if (fullyDuplicate || frameworkConflict || legacySupportConflict) {
                LogUtil.w(TAG, "Skipping local library " + localLibrary.get("name")
                        + " because it conflicts with AndroidX or duplicates " + duplicateClasses.size()
                        + " classes already provided by built-in/earlier libraries");
                continue;
            }

            if (!duplicateClasses.isEmpty()) {
                LogUtil.w(TAG, "Keeping local library " + localLibrary.get("name")
                        + " with " + duplicateClasses.size()
                        + " duplicate classes because it also contains unique project classes");
            }

            acceptedLibraries.add(localLibrary);
            acceptedClasses.addAll(libraryClasses);
            androidxAlreadyAvailable = androidxAlreadyAvailable || containsAndroidxClasses(libraryClasses);
        }

        return acceptedLibraries;
    }

    private static Set<String> collectPreferredClasses(ProjectBuilder builder) {
        Set<String> classes = new HashSet<>();
        for (Jp library : builder.builtInLibraryManager.getLibraries()) {
            collectJarClasses(BuiltInLibraries.getLibraryClassesJarPath(library.getName()), classes);
            collectDexClasses(BuiltInLibraries.getLibraryDexFile(library.getName()), classes);
        }
        return classes;
    }

    private static Set<String> collectLocalLibraryClasses(HashMap<String, Object> localLibrary) {
        Set<String> classes = new HashSet<>();

        Object jarPath = localLibrary.get("jarPath");
        if (jarPath instanceof String) {
            collectJarClasses(new File((String) jarPath), classes);
        }

        Object dexPath = localLibrary.get("dexPath");
        if (dexPath instanceof String) {
            File mainDex = new File((String) dexPath);
            collectDexClasses(mainDex, classes);
            File parent = mainDex.getParentFile();
            File[] siblings = parent == null ? null : parent.listFiles();
            if (siblings != null) {
                for (File sibling : siblings) {
                    String name = sibling.getName();
                    if (!name.equals("classes.dex") && name.startsWith("classes") && name.endsWith(".dex")) {
                        collectDexClasses(sibling, classes);
                    }
                }
            }
        }

        return classes;
    }

    private static void collectJarClasses(File jar, Set<String> classes) {
        if (!jar.isFile()) {
            return;
        }

        try (ZipFile zipFile = new ZipFile(jar)) {
            var entries = zipFile.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                String name = entry.getName();
                if (entry.isDirectory()
                        || !name.endsWith(".class")
                        || name.startsWith("META-INF/versions/")
                        || name.equals("module-info.class")) {
                    continue;
                }
                classes.add("L" + name.substring(0, name.length() - ".class".length()) + ";");
            }
        } catch (Exception exception) {
            LogUtil.w(TAG, "Failed to inspect JAR " + jar.getAbsolutePath() + ": " + exception.getMessage());
        }
    }

    private static void collectDexClasses(File dexFile, Set<String> classes) {
        if (!dexFile.isFile()) {
            return;
        }

        try {
            Dex dex = new Dex(dexFile);
            for (ClassDef classDef : dex.classDefs()) {
                classes.add(dex.typeNames().get(classDef.getTypeIndex()));
            }
        } catch (Exception exception) {
            LogUtil.w(TAG, "Failed to inspect DEX " + dexFile.getAbsolutePath() + ": " + exception.getMessage());
        }
    }

    private static Set<String> intersection(Set<String> first, Set<String> second) {
        Set<String> result = new HashSet<>();
        for (String value : first) {
            if (second.contains(value)) {
                result.add(value);
            }
        }
        return result;
    }

    private static boolean isFrameworkLibrary(Set<String> classes) {
        for (String className : classes) {
            if (className.startsWith("Landroidx/")
                    || className.startsWith("Landroid/support/")
                    || className.startsWith("Lcom/google/android/material/")
                    || className.startsWith("Lcom/google/firebase/")
                    || className.startsWith("Lcom/google/android/gms/")
                    || className.startsWith("Lcom/google/gson/")
                    || className.startsWith("Lokhttp3/")
                    || className.startsWith("Lokio/")
                    || className.startsWith("Lkotlin/")
                    || className.startsWith("Lkotlinx/")) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsAndroidxClasses(Set<String> classes) {
        for (String className : classes) {
            if (className.startsWith("Landroidx/")) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsLegacySupportClasses(Set<String> classes) {
        for (String className : classes) {
            if (className.startsWith("Landroid/support/")) {
                return true;
            }
        }
        return false;
    }
}
