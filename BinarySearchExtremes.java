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
            for (int target : values) {
                int first = 0;
                while (values[first] != target) first++;
                int last = values.length - 1;
                while (values[last] != target) last--;
                if (BinarySearch.firstIndexOf(values, target) != first
                        || BinarySearch.lastIndexOf(values, target) != last) {
                    throw new AssertionError("Full-range search mismatch");
                }
            }
        }
        System.out.println("Full-range search checks passed on 300 arrays.");
    }
}
