import java.util.Arrays;
import java.util.Objects;

/** Stable insertion sort practice. Run: java InsertionSort.java */
public final class InsertionSort {
    private InsertionSort() {}

    /** Sorts values in place in ascending order; O(n^2) time, O(1) space.
     * Already sorted input takes O(n) time. Null input is rejected.
     */
    public static void sort(int[] values) {
        Objects.requireNonNull(values, "values");
        for (int i = 1; i < values.length; i++) {
            int value = values[i];
            int j = i;
            while (j > 0 && values[j - 1] > value) {
                values[j] = values[j - 1];
                j--;
            }
            values[j] = value;
        }
    }

    private static void check(int[] input) {
        int[] expected = input.clone();
        Arrays.sort(expected);
        sort(input);
        if (!Arrays.equals(input, expected)) {
            throw new AssertionError("Sort mismatch: " + Arrays.toString(input));
        }
    }

    public static void main(String[] args) {
        check(new int[] {});
        check(new int[] {7});
        check(new int[] {1, 2, 3, 4});
        check(new int[] {4, 3, 2, 1});
        check(new int[] {3, -1, 3, 0, -1});
        check(new int[] {Integer.MAX_VALUE, 0, Integer.MIN_VALUE});
        java.util.Random random = new java.util.Random(1068);
        for (int trial = 0; trial < 500; trial++) {
            int[] values = new int[random.nextInt(65)];
            for (int i = 0; i < values.length; i++) {
                values[i] = random.nextInt();
            }
            check(values);
        }
        try {
            sort(null);
            throw new AssertionError("Null must be rejected");
        } catch (NullPointerException expected) {
            // Expected contract.
        }
        System.out.println("All 506 sorting cases and null check passed.");
    }
}
