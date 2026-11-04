/** Full-range regression checks. Run: java BinarySearchExtremes.java
 * Compile BinarySearch.java first: javac BinarySearch.java
 */
public final class BinarySearchExtremes {
    public static void main(String[] args) {
        java.util.Random random = new java.util.Random(2033);
        for (int trial = 0; trial < 300; trial++) {
            int[] values = new int[random.nextInt(100) + 2];
            for (int i = 0; i < values.length; i++) values[i] = random.nextInt();
            values[0] = Integer.MIN_VALUE;
            values[1] = Integer.MAX_VALUE;
            java.util.Arrays.sort(values);
            // Probe arbitrary targets too: existing tests only searched present values.
            int[] targets = java.util.Arrays.copyOf(values, values.length + 100);
            for (int i = values.length; i < targets.length; i++) {
                targets[i] = random.nextInt();
            }
            int[] original = values.clone();
            for (int target : targets) {
                int first = 0;
                while (first < values.length && values[first] != target) first++;
                if (first == values.length) first = -1;
                int last = values.length - 1;
                while (last >= 0 && values[last] != target) last--;
                if (BinarySearch.firstIndexOf(values, target) != first
                        || BinarySearch.lastIndexOf(values, target) != last
                        || BinarySearch.countOccurrences(values, target)
                                != (first == -1 ? 0 : last - first + 1)) {
                    throw new AssertionError("Full-range search mismatch");
                }
            }
            if (!java.util.Arrays.equals(values, original)) {
                throw new AssertionError("Search modified input");
            }
        }
        System.out.println("Full-range search checks passed on 300 arrays.");
    }
}
