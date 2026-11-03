import java.util.Objects;

/**
 * Binary search practice. Run with: javac BinarySearch.java && java BinarySearch
 */
public final class BinarySearch {
    private BinarySearch() {}

    /**
     * Returns the first index of target in a sorted ascending array, or -1.
     * Runs in O(log n) time and O(1) extra space; does not modify the input.
     * @throws NullPointerException if values is null
     */
    public static int firstIndexOf(int[] values, int target) {
        Objects.requireNonNull(values, "values");
        int low = 0;
        int high = values.length;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (values[mid] < target) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low < values.length && values[low] == target ? low : -1;
    }

    /**
     * Returns the last index of target in a sorted ascending array, or -1.
     * Runs in O(log n) time and O(1) space without modifying input.
     * @throws NullPointerException if values is null
     */
    public static int lastIndexOf(int[] values, int target) {
        Objects.requireNonNull(values, "values");
        int low = 0;
        int high = values.length;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (values[mid] <= target) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low > 0 && values[low - 1] == target ? low - 1 : -1;
    }

    /**
     * Counts target occurrences in a sorted ascending array in O(log n) time.
     * Returns zero when absent; does not modify input; rejects null.
     */
    public static int countOccurrences(int[] values, int target) {
        int first = firstIndexOf(values, target);
        return first == -1 ? 0 : lastIndexOf(values, target) - first + 1;
    }

    private static void check(int expected, int[] values, int target) {
        int actual = firstIndexOf(values, target);
        if (actual != expected) {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
    }

    public static void main(String[] args) {
        check(-1, new int[] {}, 3);
        check(0, new int[] {3}, 3);
        check(-1, new int[] {3}, 2);
        check(0, new int[] {1, 3, 5, 7}, 1);
        check(3, new int[] {1, 3, 5, 7}, 7);
        check(2, new int[] {1, 3, 5, 7}, 5);
        check(-1, new int[] {1, 3, 5, 7}, 4);
        check(-1, new int[] {1, 3, 5, 7}, 0);
        check(-1, new int[] {1, 3, 5, 7}, 8);
        check(1, new int[] {1, 3, 3, 3, 5}, 3);
        check(0, new int[] {2, 2, 2}, 2);
        check(0, new int[] {Integer.MIN_VALUE, 0, Integer.MAX_VALUE}, Integer.MIN_VALUE);
        check(2, new int[] {Integer.MIN_VALUE, 0, Integer.MAX_VALUE}, Integer.MAX_VALUE);
        try {
            firstIndexOf(null, 0);
            throw new AssertionError("Null input must be rejected");
        } catch (NullPointerException expected) {
            // Expected contract.
        }
        if (lastIndexOf(new int[] {Integer.MIN_VALUE, 0, Integer.MAX_VALUE,
                Integer.MAX_VALUE}, Integer.MAX_VALUE) != 3) {
            throw new AssertionError("Integer maximum duplicate boundary failed");
        }
        try {
            lastIndexOf(null, 0);
            throw new AssertionError("Null input must be rejected");
        } catch (NullPointerException expected) {
            // Expected contract.
        }
        if (countOccurrences(new int[] {Integer.MAX_VALUE, Integer.MAX_VALUE},
                Integer.MAX_VALUE) != 2
                || countOccurrences(new int[] {Integer.MIN_VALUE}, Integer.MIN_VALUE) != 1
                || countOccurrences(new int[] {}, 0) != 0) {
            throw new AssertionError("Occurrence count boundary failure");
        }
        try {
            countOccurrences(null, 0);
            throw new AssertionError("Null count input must be rejected");
        } catch (NullPointerException expected) {
            // Expected contract.
        }
        // Compare against an independent linear scan over reproducible random inputs.
        java.util.Random random = new java.util.Random(1068);
        for (int trial = 0; trial < 500; trial++) {
            int[] values = new int[random.nextInt(65)];
            for (int i = 0; i < values.length; i++) {
                values[i] = random.nextInt(21) - 10;
            }
            java.util.Arrays.sort(values);
            int[] original = values.clone();
            for (int target = -11; target <= 11; target++) {
                int expected = -1;
                for (int i = 0; i < values.length; i++) {
                    if (values[i] == target) {
                        expected = i;
                        break;
                    }
                }
                check(expected, values, target);
                int expectedCount = 0;
                for (int value : values) {
                    if (value == target) expectedCount++;
                }
                if (countOccurrences(values, target) != expectedCount) {
                    throw new AssertionError("Incorrect occurrence count");
                }
                int expectedLast = -1;
                for (int i = values.length - 1; i >= 0; i--) {
                    if (values[i] == target) {
                        expectedLast = i;
                        break;
                    }
                }
                if (lastIndexOf(values, target) != expectedLast) {
                    throw new AssertionError("Incorrect last occurrence");
                }
            }
            if (!java.util.Arrays.equals(values, original)) {
                throw new AssertionError("Search modified its input");
            }
        }
        System.out.println("All 14 examples and 34,500 randomized first/last/count checks passed.");
    }
}
