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
        int index = bound(values, target, false);
        return index < values.length && values[index] == target ? index : -1;
    }

    /**
     * Returns the last index of target in a sorted ascending array, or -1.
     * Runs in O(log n) time and O(1) space without modifying input.
     * @throws NullPointerException if values is null
     */
    public static int lastIndexOf(int[] values, int target) {
        int index = bound(values, target, true) - 1;
        return index >= 0 && values[index] == target ? index : -1;
    }

    /**
     * Counts target occurrences in a sorted ascending array in O(log n) time.
     * Returns zero when absent; does not modify input; rejects null.
     */
    public static int countOccurrences(int[] values, int target) {
        int first = firstIndexOf(values, target);
        return first == -1 ? 0 : lastIndexOf(values, target) - first + 1;
    }

    /**
     * Counts values in the inclusive interval [minimum, maximum] in a sorted
     * ascending array. An inverted interval is empty. Takes O(log n) time.
     */
    public static int countInRange(int[] values, int minimum, int maximum) {
        Objects.requireNonNull(values, "values");
        if (minimum > maximum) {
            return 0;
        }
        return bound(values, maximum, true) - bound(values, minimum, false);
    }

    private static int bound(int[] values, int target, boolean afterEquals) {
        Objects.requireNonNull(values, "values");
        int low = 0;
        int high = values.length;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (values[mid] < target || (afterEquals && values[mid] == target)) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low;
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
        int[] extremes = {Integer.MIN_VALUE, -1, 0, Integer.MAX_VALUE, Integer.MAX_VALUE};
        if (countInRange(extremes, Integer.MIN_VALUE, Integer.MAX_VALUE) != 5
                || countInRange(extremes, Integer.MAX_VALUE, Integer.MAX_VALUE) != 2
                || countInRange(extremes, 1, 100) != 0
                || countInRange(extremes, 1, -1) != 0
                || countInRange(new int[0], -1, 1) != 0) {
            throw new AssertionError("Range count boundary failure");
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
                int expectedRange = 0;
                for (int value : values) {
                    if (value >= target && value <= target + 3) expectedRange++;
                }
                if (countInRange(values, target, target + 3) != expectedRange) {
                    throw new AssertionError("Incorrect range count");
                }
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
        System.out.println("All binary search examples and 46,000 randomized checks passed.");
    }
}
