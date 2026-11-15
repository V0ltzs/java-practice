import java.nio.file.*;
import java.net.URLClassLoader;
import javax.tools.ToolProvider;

/** Run all practice checks, or pass suite names, e.g. java RunChecks.java Gcd. */
public final class RunChecks {
    public static void main(String[] args) throws Exception {
        var compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new IllegalStateException("A JDK with the Java compiler is required.");
        }
        String[] suites = {"BinarySearch", "BinarySearchExtremes", "InsertionSort",
                "Gcd", "BracketBalance", "PrefixSums", "MergeSorted"};
        var selected = new java.util.LinkedHashSet<String>();
        var known = java.util.List.of(suites);
        for (String name : args) {
            if (!known.contains(name)) {
                throw new IllegalArgumentException("Unknown suite " + name + ". Choose from " + known);
            }
            selected.add(name);
        }
        if (selected.isEmpty()) {
            selected.addAll(known);
        }
        Path output = Files.createTempDirectory("java-practice-checks-");
        try {
            var options = new java.util.ArrayList<String>(java.util.List.of(
                    "-source", "17", "-target", "17", "-Xlint:-options", "-d", output.toString()));
            for (String suite : suites) {
                options.add(suite + ".java");
            }
            int result = compiler.run(null, System.out, System.err, options.toArray(String[]::new));
            if (result != 0) throw new AssertionError("Compilation failed: " + result);
            try (var loader = new URLClassLoader(
                    new java.net.URL[] {output.toUri().toURL()},
                    ClassLoader.getPlatformClassLoader())) {
                for (String name : selected) {
                    try {
                        loader.loadClass(name).getMethod("main", String[].class)
                                .invoke(null, (Object) new String[0]);
                    } catch (java.lang.reflect.InvocationTargetException failure) {
                        throw new AssertionError(name + " checks failed", failure.getCause());
                    }
                }
            }
            System.out.println("All selected practice suites passed.");
        } finally {
            try (var paths = Files.walk(output)) {
                for (Path path : paths.sorted(java.util.Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }
}
