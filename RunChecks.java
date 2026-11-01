import java.nio.file.*;
import java.net.URLClassLoader;
import javax.tools.ToolProvider;

/** Run every practice check with Java 17+: java RunChecks.java */
public final class RunChecks {
    public static void main(String[] args) throws Exception {
        var compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new IllegalStateException("A JDK with the Java compiler is required.");
        }
        Path output = Files.createTempDirectory("java-practice-checks-");
        try {
            int result = compiler.run(null, System.out, System.err,
                    "--release", "17", "-d", output.toString(),
                    "BinarySearch.java", "BinarySearchExtremes.java", "InsertionSort.java");
            if (result != 0) throw new AssertionError("Compilation failed: " + result);
            try (var loader = new URLClassLoader(
                    new java.net.URL[] {output.toUri().toURL()},
                    ClassLoader.getPlatformClassLoader())) {
                for (String name : new String[] {
                        "BinarySearch", "BinarySearchExtremes", "InsertionSort"}) {
                    try {
                        loader.loadClass(name).getMethod("main", String[].class)
                                .invoke(null, (Object) new String[0]);
                    } catch (java.lang.reflect.InvocationTargetException failure) {
                        throw new AssertionError(name + " checks failed", failure.getCause());
                    }
                }
            }
            System.out.println("All practice suites passed.");
        } finally {
            try (var paths = Files.walk(output)) {
                for (Path path : paths.sorted(java.util.Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }
}
