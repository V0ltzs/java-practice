import java.util.Objects;
import java.util.Random;

/** Precomputes sums for constant-time range queries. Run with java PrefixSums.java. */
public final class PrefixSums {
    private final long[] totals;

    /** Takes a snapshot of the input in O(n) time and space. */
    public PrefixSums(int[] values) {
        Objects.requireNonNull(values, "values");
        totals = new long[values.length + 1];
        for (int i = 0; i < values.length; i++) {
            totals[i + 1] = totals[i] + values[i];
        }
    }

    /** Returns the sum over [from, to). An empty range sums to zero. */
    public long sum(int from, int to) {
        Objects.checkFromToIndex(from, to, totals.length - 1);
        return totals[to] - totals[from];
    }

    /** Counts nonempty contiguous ranges with the given sum in expected O(n) time. */
    public static long countRangesWithSum(int[] values, int target) {
        Objects.requireNonNull(values, "values");
        var frequencies = new java.util.HashMap<Long, Long>();
        frequencies.put(0L, 1L);
        long prefix = 0;
        long count = 0;
        for (int value : values) {
            prefix += value;
            count += frequencies.getOrDefault(prefix - target, 0L);
            frequencies.merge(prefix, 1L, Long::sum);
        }
        return count;
    }

    private static void checkRangeCounts() {
        Random random = new Random(1313);
        for (int trial = 0; trial < 500; trial++) {
            int[] values = random.ints(trial % 30, -4, 5).toArray();
            int target = trial % 9 - 4;
            long expected = 0;
            for (int start = 0; start < values.length; start++) {
                long sum = 0;
                for (int end = start; end < values.length; end++) {
                    sum += values[end];
                    if (sum == target) {
                        expected++;
                    }
                }
            }
            if (countRangesWithSum(values, target) != expected) {
                throw new AssertionError("Incorrect range count for target " + target);
            }
        }
        if (countRangesWithSum(new int[100_000], 0) != 5_000_050_000L
                || countRangesWithSum(new int[] {Integer.MAX_VALUE, 1}, Integer.MIN_VALUE) != 0) {
            throw new AssertionError("Range count or prefix arithmetic overflow");
        }
        System.out.println("502 contiguous range count checks passed.");
    }

    /** Returns the longest contiguous range length with the given sum, or zero. */
    public static int longestRangeWithSum(int[] values, int target) {
        var first = new java.util.HashMap<Long, Integer>();
        first.put(0L, 0);
        long prefix = 0;
        int longest = 0;
        for (int i = 0; i < values.length; i++) {
            prefix += values[i];
            int end = i + 1;
            Integer start = first.get(prefix - target);
            if (start != null) {
                longest = Math.max(longest, end - start);
            }
            first.putIfAbsent(prefix, end);
        }
        return longest;
    }

    /** Maximum sum of a nonempty contiguous range in O(n) time and O(1) space. */
    public static long maxRangeSum(int[] values) {
        Objects.requireNonNull(values, "values");
        if (values.length == 0) {
            throw new IllegalArgumentException("A nonempty array is required");
        }
        long ending = values[0];
        long best = ending;
        for (int i = 1; i < values.length; i++) {
            ending = Math.max(values[i], ending + values[i]);
            best = Math.max(best, ending);
        }
        return best;
    }

    private static void checkMaxRangeSum() {
        Random random = new Random(2020);
        for (int trial = 0; trial < 500; trial++) {
            int[] values = random.ints(1 + random.nextInt(30), -20, 21).toArray();
            long expected = Long.MIN_VALUE;
            for (int start = 0; start < values.length; start++) {
                long sum = 0;
                for (int end = start; end < values.length; end++) {
                    sum += values[end];
                    expected = Math.max(expected, sum);
                }
            }
            int[] snapshot = values.clone();
            if (maxRangeSum(values) != expected || !java.util.Arrays.equals(snapshot, values)) {
                throw new AssertionError("Maximum range sum differs from exhaustive search");
            }
        }
        if (maxRangeSum(new int[] {-8, -2, -5}) != -2
                || maxRangeSum(new int[] {Integer.MAX_VALUE, Integer.MAX_VALUE}) != 4_294_967_294L
                || maxRangeSum(new int[] {Integer.MIN_VALUE}) != Integer.MIN_VALUE) {
            throw new AssertionError("Maximum range sum failed a boundary case");
        }
        try {
            maxRangeSum(new int[0]);
            throw new AssertionError("Empty input should be rejected");
        } catch (IllegalArgumentException expected) {
            // No nonempty range exists.
        }
        System.out.println("504 maximum range sum checks passed.");
    }

    /** Returns sums of all windows of the given positive width in O(n) time. */
    public static long[] windowSums(int[] values, int width) {
        Objects.requireNonNull(values, "values");
        if (width <= 0 || width > values.length) {
            throw new IllegalArgumentException("Width must be between one and the array length");
        }
        long[] sums = new long[values.length - width + 1];
        long sum = 0;
        for (int i = 0; i < values.length; i++) {
            sum += values[i];
            if (i >= width) {
                sum -= values[i - width];
            }
            if (i >= width - 1) {
                sums[i - width + 1] = sum;
            }
        }
        return sums;
    }

    private static void checkWindowSums() {
        Random random = new Random(2323);
        for (int trial = 0; trial < 500; trial++) {
            int[] values = random.ints(1 + random.nextInt(30)).toArray();
            int width = 1 + random.nextInt(values.length);
            int[] snapshot = values.clone();
            long[] actual = windowSums(values, width);
            if (actual.length != values.length - width + 1) {
                throw new AssertionError("Wrong window count");
            }
            for (int start = 0; start < actual.length; start++) {
                long expected = 0;
                for (int i = start; i < start + width; i++) {
                    expected += values[i];
                }
                if (actual[start] != expected) {
                    throw new AssertionError("Window sum differs from direct summation");
                }
            }
            if (!java.util.Arrays.equals(snapshot, values)) {
                throw new AssertionError("Window sums changed the input");
            }
        }
        if (windowSums(new int[] {Integer.MAX_VALUE, Integer.MAX_VALUE}, 2)[0] != 4_294_967_294L) {
            throw new AssertionError("Window sum overflow");
        }
        for (int width : new int[] {-1, 0, 4}) {
            try {
                windowSums(new int[] {1, 2, 3}, width);
                throw new AssertionError("Invalid width accepted");
            } catch (IllegalArgumentException expected) {
                // Invalid window width.
            }
        }
        System.out.println("504 sliding window sum checks passed.");
    }

    /** Returns the first equilibrium index, where sums on either side are equal, or -1. */
    public static int equilibriumIndex(int[] values) {
        Objects.requireNonNull(values, "values");
        long right = 0;
        for (int value : values) {
            right += value;
        }
        long left = 0;
        for (int i = 0; i < values.length; i++) {
            right -= values[i];
            if (left == right) {
                return i;
            }
            left += values[i];
        }
        return -1;
    }

    private static void checkEquilibriumIndex() {
        Random random = new Random(2525);
        for (int trial = 0; trial < 500; trial++) {
            int[] values = random.ints(random.nextInt(30), -4, 5).toArray();
            int[] snapshot = values.clone();
            int expected = -1;
            for (int pivot = 0; pivot < values.length; pivot++) {
                long left = 0;
                long right = 0;
                for (int i = 0; i < pivot; i++) {
                    left += values[i];
                }
                for (int i = pivot + 1; i < values.length; i++) {
                    right += values[i];
                }
                if (left == right) {
                    expected = pivot;
                    break;
                }
            }
            if (equilibriumIndex(values) != expected || !java.util.Arrays.equals(snapshot, values)) {
                throw new AssertionError("Equilibrium index differs from exhaustive search");
            }
        }
        if (equilibriumIndex(new int[] {0, 0, 0}) != 0
                || equilibriumIndex(new int[] {Integer.MAX_VALUE, Integer.MAX_VALUE, 0,
                        Integer.MAX_VALUE, Integer.MAX_VALUE}) != 2
                || equilibriumIndex(new int[0]) != -1
                || equilibriumIndex(new int[] {7}) != 0) {
            throw new AssertionError("Equilibrium index failed a boundary case");
        }
        System.out.println("504 equilibrium index checks passed.");
    }

    /** Counts nonempty contiguous ranges whose sums are divisible by a positive divisor. */
    public static long countDivisibleRanges(int[] values, int divisor) {
        Objects.requireNonNull(values, "values");
        if (divisor <= 0) {
            throw new IllegalArgumentException("Divisor must be positive");
        }
        var frequencies = new java.util.HashMap<Integer, Long>();
        frequencies.put(0, 1L);
        long count = 0;
        long remainder = 0;
        for (int value : values) {
            remainder = Math.floorMod(remainder + value, divisor);
            int key = (int) remainder;
            count += frequencies.getOrDefault(key, 0L);
            frequencies.merge(key, 1L, Long::sum);
        }
        return count;
    }

    private static void checkDivisibleRanges() {
        Random random = new Random(2929);
        for (int trial = 0; trial < 500; trial++) {
            int[] values = random.ints(random.nextInt(30)).toArray();
            int divisor = 1 + random.nextInt(20);
            long expected = 0;
            for (int start = 0; start < values.length; start++) {
                long sum = 0;
                for (int end = start; end < values.length; end++) {
                    sum += values[end];
                    if (sum % divisor == 0) {
                        expected++;
                    }
                }
            }
            if (countDivisibleRanges(values, divisor) != expected) {
                throw new AssertionError("Divisible range count differs from exhaustive search");
            }
        }
        if (countDivisibleRanges(new int[100_000], Integer.MAX_VALUE) != 5_000_050_000L
                || countDivisibleRanges(new int[] {-1, 5}, 5) != 1
                || countDivisibleRanges(new int[0], 1) != 0) {
            throw new AssertionError("Divisible ranges failed a boundary case");
        }
        for (int invalid : new int[] {0, -1}) {
            try {
                countDivisibleRanges(new int[0], invalid);
                throw new AssertionError("Nonpositive divisor accepted");
            } catch (IllegalArgumentException expected) {
                // Divisor must be positive.
            }
        }
        System.out.println("505 divisible range count checks passed.");
    }

    /** Returns the length of the longest contiguous range with no repeated values. */
    public static int longestDistinctRange(int[] values) {
        Objects.requireNonNull(values, "values");
        var lastSeen = new java.util.HashMap<Integer, Integer>();
        int start = 0;
        int longest = 0;
        for (int end = 0; end < values.length; end++) {
            Integer previous = lastSeen.put(values[end], end);
            if (previous != null) {
                start = Math.max(start, previous + 1);
            }
            longest = Math.max(longest, end - start + 1);
        }
        return longest;
    }

    private static void checkDistinctRanges() {
        Random random = new Random(3030);
        for (int trial = 0; trial < 500; trial++) {
            int[] values = random.ints(random.nextInt(40), -5, 6).toArray();
            int[] snapshot = values.clone();
            int expected = 0;
            for (int start = 0; start < values.length; start++) {
                var seen = new java.util.HashSet<Integer>();
                for (int end = start; end < values.length && seen.add(values[end]); end++) {
                    expected = Math.max(expected, end - start + 1);
                }
            }
            if (longestDistinctRange(values) != expected || !java.util.Arrays.equals(snapshot, values)) {
                throw new AssertionError("Distinct range differs from exhaustive search");
            }
        }
        if (longestDistinctRange(new int[0]) != 0
                || longestDistinctRange(new int[] {1, 2, 2, 3, 1, 4}) != 4
                || longestDistinctRange(new int[] {7, 7, 7}) != 1
                || longestDistinctRange(new int[] {Integer.MIN_VALUE, 0, Integer.MAX_VALUE}) != 3) {
            throw new AssertionError("Distinct range failed a boundary case");
        }
        System.out.println("504 longest distinct range checks passed.");
    }

    /** Returns exact products of all elements except each position, without division. */
    public static java.math.BigInteger[] productsExceptSelf(int[] values) {
        Objects.requireNonNull(values, "values");
        var result = new java.math.BigInteger[values.length];
        var product = java.math.BigInteger.ONE;
        for (int i = 0; i < values.length; i++) {
            result[i] = product;
            product = product.multiply(java.math.BigInteger.valueOf(values[i]));
        }
        product = java.math.BigInteger.ONE;
        for (int i = values.length - 1; i >= 0; i--) {
            result[i] = result[i].multiply(product);
            product = product.multiply(java.math.BigInteger.valueOf(values[i]));
        }
        return result;
    }

    private static void checkProductsExceptSelf() {
        Random random = new Random(1201);
        for (int trial = 0; trial < 500; trial++) {
            int[] values = random.ints(random.nextInt(20), -4, 5).toArray();
            int[] snapshot = values.clone();
            var actual = productsExceptSelf(values);
            if (actual.length != values.length) {
                throw new AssertionError("Wrong product count");
            }
            for (int i = 0; i < values.length; i++) {
                var expected = java.math.BigInteger.ONE;
                for (int j = 0; j < values.length; j++) {
                    if (i != j) {
                        expected = expected.multiply(java.math.BigInteger.valueOf(values[j]));
                    }
                }
                if (!actual[i].equals(expected)) {
                    throw new AssertionError("Product differs from direct multiplication");
                }
            }
            if (!java.util.Arrays.equals(snapshot, values)) {
                throw new AssertionError("Products changed the input");
            }
        }
        var large = productsExceptSelf(new int[] {Integer.MAX_VALUE, Integer.MAX_VALUE,
                Integer.MAX_VALUE, Integer.MAX_VALUE});
        if (!large[0].equals(java.math.BigInteger.valueOf(Integer.MAX_VALUE).pow(3))
                || !productsExceptSelf(new int[] {0})[0].equals(java.math.BigInteger.ONE)) {
            throw new AssertionError("Product failed an arbitrary precision or singleton case");
        }
        System.out.println("502 products-except-self checks passed.");
    }

    /** Returns trapped rainwater for nonnegative bar heights in O(n) time and O(1) space. */
    public static long trappedWater(int[] heights) {
        Objects.requireNonNull(heights, "heights");
        for (int height : heights) {
            if (height < 0) {
                throw new IllegalArgumentException("Heights must be nonnegative");
            }
        }
        int left = 0;
        int right = heights.length - 1;
        int leftMax = 0;
        int rightMax = 0;
        long water = 0;
        while (left <= right) {
            if (leftMax <= rightMax) {
                leftMax = Math.max(leftMax, heights[left]);
                water += leftMax - heights[left++];
            } else {
                rightMax = Math.max(rightMax, heights[right]);
                water += rightMax - heights[right--];
            }
        }
        return water;
    }

    private static void checkTrappedWater() {
        Random random = new Random(1203);
        for (int trial = 0; trial < 500; trial++) {
            int[] heights = random.ints(random.nextInt(30), 0, 20).toArray();
            int[] snapshot = heights.clone();
            long expected = 0;
            for (int i = 0; i < heights.length; i++) {
                int leftMax = 0;
                int rightMax = 0;
                for (int j = 0; j <= i; j++) {
                    leftMax = Math.max(leftMax, heights[j]);
                }
                for (int j = i; j < heights.length; j++) {
                    rightMax = Math.max(rightMax, heights[j]);
                }
                expected += Math.min(leftMax, rightMax) - heights[i];
            }
            if (trappedWater(heights) != expected || !java.util.Arrays.equals(snapshot, heights)) {
                throw new AssertionError("Trapped water differs from exhaustive boundary search");
            }
        }
        if (trappedWater(new int[] {Integer.MAX_VALUE, 0, 0, Integer.MAX_VALUE}) != 4_294_967_294L
                || trappedWater(new int[0]) != 0) {
            throw new AssertionError("Trapped water failed a boundary case");
        }
        try {
            trappedWater(new int[] {1, -1, 2});
            throw new AssertionError("Negative height accepted");
        } catch (IllegalArgumentException expected) {
            // Heights cannot be negative.
        }
        System.out.println("503 trapped water checks passed.");
    }

    /** Returns the next strictly greater value's index for each position, or -1. */
    public static int[] nextGreaterIndices(int[] values) {
        Objects.requireNonNull(values, "values");
        int[] result = new int[values.length];
        java.util.Arrays.fill(result, -1);
        int[] stack = new int[values.length];
        int size = 0;
        for (int i = 0; i < values.length; i++) {
            while (size > 0 && values[stack[size - 1]] < values[i]) {
                result[stack[--size]] = i;
            }
            stack[size++] = i;
        }
        return result;
    }

    private static void checkNextGreaterIndices() {
        Random random = new Random(1204);
        for (int trial = 0; trial < 500; trial++) {
            int[] values = random.ints(random.nextInt(40), -5, 6).toArray();
            int[] snapshot = values.clone();
            int[] actual = nextGreaterIndices(values);
            if (actual.length != values.length) {
                throw new AssertionError("Wrong next-greater result length");
            }
            for (int i = 0; i < values.length; i++) {
                int expected = -1;
                for (int j = i + 1; j < values.length; j++) {
                    if (values[j] > values[i]) {
                        expected = j;
                        break;
                    }
                }
                if (actual[i] != expected) {
                    throw new AssertionError("Next greater index differs from direct search");
                }
            }
            if (!java.util.Arrays.equals(values, snapshot)) {
                throw new AssertionError("Next greater search changed the input");
            }
        }
        if (!java.util.Arrays.equals(nextGreaterIndices(new int[] {2, 2, 3}), new int[] {2, 2, -1})
                || !java.util.Arrays.equals(nextGreaterIndices(
                        new int[] {Integer.MIN_VALUE, Integer.MAX_VALUE}), new int[] {1, -1})
                || nextGreaterIndices(new int[0]).length != 0) {
            throw new AssertionError("Next greater search failed a boundary case");
        }
        System.out.println("503 next greater index checks passed.");
    }

    /** Returns each fixed-width window's maximum in O(n) time using a deque. */
    public static int[] windowMaxima(int[] values, int width) {
        Objects.requireNonNull(values, "values");
        if (width <= 0 || width > values.length) {
            throw new IllegalArgumentException("Width must be between one and the array length");
        }
        int[] result = new int[values.length - width + 1];
        var deque = new java.util.ArrayDeque<Integer>();
        for (int i = 0; i < values.length; i++) {
            while (!deque.isEmpty() && deque.peekFirst() <= i - width) {
                deque.removeFirst();
            }
            while (!deque.isEmpty() && values[deque.peekLast()] <= values[i]) {
                deque.removeLast();
            }
            deque.addLast(i);
            if (i >= width - 1) {
                result[i - width + 1] = values[deque.peekFirst()];
            }
        }
        return result;
    }

    private static void checkWindowMaxima() {
        Random random = new Random(1205);
        for (int trial = 0; trial < 500; trial++) {
            int[] values = random.ints(1 + random.nextInt(40), -10, 11).toArray();
            int width = 1 + random.nextInt(values.length);
            int[] snapshot = values.clone();
            int[] actual = windowMaxima(values, width);
            if (actual.length != values.length - width + 1) {
                throw new AssertionError("Wrong maximum window count");
            }
            for (int start = 0; start < actual.length; start++) {
                int expected = Integer.MIN_VALUE;
                for (int i = start; i < start + width; i++) {
                    expected = Math.max(expected, values[i]);
                }
                if (actual[start] != expected) {
                    throw new AssertionError("Window maximum differs from direct search");
                }
            }
            if (!java.util.Arrays.equals(snapshot, values)) {
                throw new AssertionError("Window maxima changed the input");
            }
        }
        if (!java.util.Arrays.equals(windowMaxima(new int[] {Integer.MAX_VALUE,
                Integer.MIN_VALUE, 0}, 2), new int[] {Integer.MAX_VALUE, 0})) {
            throw new AssertionError("Window maxima failed integer boundaries");
        }
        for (int width : new int[] {-1, 0, 4}) {
            try {
                windowMaxima(new int[] {1, 2, 3}, width);
                throw new AssertionError("Invalid width accepted");
            } catch (IllegalArgumentException expected) {
                // Invalid window width.
            }
        }
        System.out.println("504 sliding window maximum checks passed.");
    }

    /** Returns the largest rectangle area in a histogram of nonnegative heights. */
    public static long largestHistogramRectangle(int[] heights) {
        Objects.requireNonNull(heights, "heights");
        for (int height : heights) {
            if (height < 0) {
                throw new IllegalArgumentException("Heights must be nonnegative");
            }
        }
        int[] stack = new int[heights.length];
        int size = 0;
        long largest = 0;
        for (int i = 0; i <= heights.length; i++) {
            int height = i == heights.length ? 0 : heights[i];
            while (size > 0 && heights[stack[size - 1]] > height) {
                int popped = stack[--size];
                int start = size == 0 ? 0 : stack[size - 1] + 1;
                largest = Math.max(largest, (long) heights[popped] * (i - start));
            }
            if (i < heights.length) {
                stack[size++] = i;
            }
        }
        return largest;
    }

    private static void checkHistogramRectangles() {
        Random random = new Random(1206);
        for (int trial = 0; trial < 500; trial++) {
            int[] heights = random.ints(random.nextInt(35), 0, 20).toArray();
            int[] snapshot = heights.clone();
            long expected = 0;
            for (int start = 0; start < heights.length; start++) {
                int minimum = Integer.MAX_VALUE;
                for (int end = start; end < heights.length; end++) {
                    minimum = Math.min(minimum, heights[end]);
                    expected = Math.max(expected, (long) minimum * (end - start + 1));
                }
            }
            if (largestHistogramRectangle(heights) != expected
                    || !java.util.Arrays.equals(snapshot, heights)) {
                throw new AssertionError("Histogram area differs from exhaustive range search");
            }
        }
        if (largestHistogramRectangle(new int[] {Integer.MAX_VALUE, Integer.MAX_VALUE}) != 4_294_967_294L
                || largestHistogramRectangle(new int[0]) != 0
                || largestHistogramRectangle(new int[] {2, 1, 5, 6, 2, 3}) != 10) {
            throw new AssertionError("Histogram area failed a boundary case");
        }
        try {
            largestHistogramRectangle(new int[] {1, -1});
            throw new AssertionError("Negative height accepted");
        } catch (IllegalArgumentException expected) {
            // Heights cannot be negative.
        }
        System.out.println("504 histogram rectangle checks passed.");
    }

    /** Length of the longest strictly increasing subsequence in O(n log n) time. */
    public static int increasingSubsequenceLength(int[] values) {
        Objects.requireNonNull(values, "values");
        int[] tails = new int[values.length];
        int size = 0;
        for (int value : values) {
            int low = 0;
            int high = size;
            while (low < high) {
                int mid = low + (high - low) / 2;
                if (tails[mid] < value) {
                    low = mid + 1;
                } else {
                    high = mid;
                }
            }
            tails[low] = value;
            if (low == size) {
                size++;
            }
        }
        return size;
    }

    private static void checkIncreasingSubsequences() {
        Random random = new Random(1207);
        for (int trial = 0; trial < 500; trial++) {
            int[] values = random.ints(random.nextInt(35), -10, 11).toArray();
            int[] snapshot = values.clone();
            int[] lengths = new int[values.length];
            int expected = 0;
            for (int i = 0; i < values.length; i++) {
                lengths[i] = 1;
                for (int j = 0; j < i; j++) {
                    if (values[j] < values[i]) {
                        lengths[i] = Math.max(lengths[i], lengths[j] + 1);
                    }
                }
                expected = Math.max(expected, lengths[i]);
            }
            if (increasingSubsequenceLength(values) != expected
                    || !java.util.Arrays.equals(snapshot, values)) {
                throw new AssertionError("Increasing subsequence differs from quadratic dynamic programming");
            }
        }
        if (increasingSubsequenceLength(new int[] {2, 2, 2}) != 1
                || increasingSubsequenceLength(new int[] {Integer.MIN_VALUE, 0, Integer.MAX_VALUE}) != 3
                || increasingSubsequenceLength(new int[0]) != 0
                || increasingSubsequenceLength(new int[] {5, 4, 3, 2, 1}) != 1) {
            throw new AssertionError("Increasing subsequence failed a boundary case");
        }
        System.out.println("504 increasing subsequence checks passed.");
    }

    /** Returns the majority value (more than half the entries), or an empty optional. */
    public static java.util.OptionalInt majorityValue(int[] values) {
        Objects.requireNonNull(values, "values");
        int candidate = 0;
        int balance = 0;
        for (int value : values) {
            if (balance == 0) {
                candidate = value;
            }
            balance += value == candidate ? 1 : -1;
        }
        int count = 0;
        for (int value : values) {
            if (value == candidate) {
                count++;
            }
        }
        return count > values.length / 2
                ? java.util.OptionalInt.of(candidate) : java.util.OptionalInt.empty();
    }

    private static void checkMajorityValues() {
        Random random = new Random(1208);
        for (int trial = 0; trial < 500; trial++) {
            int[] values = random.ints(random.nextInt(40), -2, 3).toArray();
            int[] snapshot = values.clone();
            var counts = new java.util.HashMap<Integer, Integer>();
            for (int value : values) {
                counts.merge(value, 1, Integer::sum);
            }
            var expected = java.util.OptionalInt.empty();
            for (var entry : counts.entrySet()) {
                if (entry.getValue() > values.length / 2) {
                    expected = java.util.OptionalInt.of(entry.getKey());
                }
            }
            if (!majorityValue(values).equals(expected) || !java.util.Arrays.equals(snapshot, values)) {
                throw new AssertionError("Majority differs from frequency counting");
            }
        }
        if (majorityValue(new int[0]).isPresent()
                || majorityValue(new int[] {1, 1, 2, 2}).isPresent()
                || majorityValue(new int[] {Integer.MIN_VALUE}).orElseThrow() != Integer.MIN_VALUE
                || majorityValue(new int[] {Integer.MAX_VALUE, 0, Integer.MAX_VALUE}).orElseThrow()
                        != Integer.MAX_VALUE) {
            throw new AssertionError("Majority failed an empty, tie, or boundary case");
        }
        System.out.println("504 majority value checks passed.");
    }

    /** Returns the smallest positive integer absent from the input, preserving its contents. */
    public static int firstMissingPositive(int[] values) {
        Objects.requireNonNull(values, "values");
        var present = new java.util.BitSet();
        for (int value : values) {
            if (value > 0 && value <= values.length) {
                present.set(value - 1);
            }
        }
        return Math.addExact(present.nextClearBit(0), 1);
    }

    private static void checkMissingPositives() {
        Random random = new Random(1209);
        for (int trial = 0; trial < 500; trial++) {
            int[] values = random.ints(random.nextInt(40), -10, 41).toArray();
            int[] snapshot = values.clone();
            var present = new java.util.HashSet<Integer>();
            for (int value : values) {
                present.add(value);
            }
            int expected = 1;
            while (present.contains(expected)) {
                expected++;
            }
            if (firstMissingPositive(values) != expected || !java.util.Arrays.equals(snapshot, values)) {
                throw new AssertionError("Missing positive differs from set membership search");
            }
        }
        if (firstMissingPositive(new int[0]) != 1
                || firstMissingPositive(new int[] {1, 2, 3}) != 4
                || firstMissingPositive(new int[] {Integer.MIN_VALUE, Integer.MAX_VALUE, 1, 1}) != 2
                || firstMissingPositive(new int[] {3, 4, -1, 1}) != 2) {
            throw new AssertionError("Missing positive failed a boundary case");
        }
        System.out.println("504 first missing positive checks passed.");
    }

    /** Counts inversions (i < j and values[i] > values[j]) without changing the input. */
    public static long inversionCount(int[] values) {
        Objects.requireNonNull(values, "values");
        int[] copy = values.clone();
        return countInversions(copy, new int[copy.length], 0, copy.length);
    }

    private static long countInversions(int[] values, int[] buffer, int start, int end) {
        if (end - start < 2) {
            return 0;
        }
        int mid = start + (end - start) / 2;
        long count = countInversions(values, buffer, start, mid)
                + countInversions(values, buffer, mid, end);
        int left = start;
        int right = mid;
        int out = start;
        while (left < mid && right < end) {
            if (values[left] <= values[right]) {
                buffer[out++] = values[left++];
            } else {
                buffer[out++] = values[right++];
                count += mid - left;
            }
        }
        while (left < mid) {
            buffer[out++] = values[left++];
        }
        while (right < end) {
            buffer[out++] = values[right++];
        }
        System.arraycopy(buffer, start, values, start, end - start);
        return count;
    }

    private static void checkInversions() {
        Random random = new Random(1210);
        for (int trial = 0; trial < 500; trial++) {
            int[] values = random.ints(random.nextInt(40), -5, 6).toArray();
            int[] snapshot = values.clone();
            long expected = 0;
            for (int i = 0; i < values.length; i++) {
                for (int j = i + 1; j < values.length; j++) {
                    if (values[i] > values[j]) {
                        expected++;
                    }
                }
            }
            if (inversionCount(values) != expected || !java.util.Arrays.equals(snapshot, values)) {
                throw new AssertionError("Inversion count differs from pair enumeration");
            }
        }
        int[] descending = new int[100_000];
        for (int i = 0; i < descending.length; i++) {
            descending[i] = descending.length - i;
        }
        if (inversionCount(descending) != 4_999_950_000L
                || inversionCount(new int[] {2, 2, 2}) != 0
                || inversionCount(new int[] {Integer.MAX_VALUE, Integer.MIN_VALUE}) != 1) {
            throw new AssertionError("Inversion count failed a duplicate or overflow case");
        }
        System.out.println("503 inversion count checks passed.");
    }

    /** Returns the longest run of consecutive integer values, ignoring duplicates. */
    public static int longestConsecutiveRun(int[] values) {
        Objects.requireNonNull(values, "values");
        var remaining = new java.util.HashSet<Integer>();
        for (int value : values) {
            remaining.add(value);
        }
        int longest = 0;
        for (int value : values) {
            if (!remaining.remove(value)) {
                continue;
            }
            int length = 1;
            int lower = value;
            while (lower != Integer.MIN_VALUE && remaining.remove(lower - 1)) {
                lower--;
                length++;
            }
            int upper = value;
            while (upper != Integer.MAX_VALUE && remaining.remove(upper + 1)) {
                upper++;
                length++;
            }
            longest = Math.max(longest, length);
        }
        return longest;
    }

    private static void checkConsecutiveRuns() {
        Random random = new Random(1211);
        for (int trial = 0; trial < 500; trial++) {
            int[] values = random.ints(random.nextInt(40), -15, 16).toArray();
            int[] sorted = values.clone();
            java.util.Arrays.sort(sorted);
            int expected = 0;
            int length = 0;
            for (int i = 0; i < sorted.length; i++) {
                if (i > 0 && sorted[i] == sorted[i - 1]) {
                    continue;
                }
                length = i > 0 && (long) sorted[i] - sorted[i - 1] == 1 ? length + 1 : 1;
                expected = Math.max(expected, length);
            }
            int[] snapshot = values.clone();
            if (longestConsecutiveRun(values) != expected || !java.util.Arrays.equals(snapshot, values)) {
                throw new AssertionError("Consecutive run differs from sorted scan");
            }
        }
        if (longestConsecutiveRun(new int[0]) != 0
                || longestConsecutiveRun(new int[] {Integer.MIN_VALUE, Integer.MAX_VALUE}) != 1
                || longestConsecutiveRun(new int[] {Integer.MAX_VALUE - 1, Integer.MAX_VALUE}) != 2
                || longestConsecutiveRun(new int[] {100, 4, 200, 1, 3, 2, 2}) != 4) {
            throw new AssertionError("Consecutive run failed a boundary case");
        }
        System.out.println("504 consecutive run checks passed.");
    }

    /** Returns the shortest nonempty range with sum at least target, or zero if absent. */
    public static int shortestRangeAtLeast(int[] values, long target) {
        Objects.requireNonNull(values, "values");
        long[] prefix = new long[values.length + 1];
        for (int i = 0; i < values.length; i++) {
            prefix[i + 1] = prefix[i] + values[i];
        }
        var deque = new java.util.ArrayDeque<Integer>();
        int shortest = Integer.MAX_VALUE;
        for (int end = 0; end < prefix.length; end++) {
            while (!deque.isEmpty() && prefix[end] - prefix[deque.peekFirst()] >= target) {
                shortest = Math.min(shortest, end - deque.removeFirst());
            }
            while (!deque.isEmpty() && prefix[deque.peekLast()] >= prefix[end]) {
                deque.removeLast();
            }
            deque.addLast(end);
        }
        return shortest == Integer.MAX_VALUE ? 0 : shortest;
    }

    private static void checkShortestRanges() {
        Random random = new Random(1212);
        for (int trial = 0; trial < 500; trial++) {
            int[] values = random.ints(random.nextInt(35), -10, 11).toArray();
            long target = random.nextInt(61) - 30;
            int[] snapshot = values.clone();
            int expected = Integer.MAX_VALUE;
            for (int start = 0; start < values.length; start++) {
                long sum = 0;
                for (int end = start; end < values.length; end++) {
                    sum += values[end];
                    if (sum >= target) {
                        expected = Math.min(expected, end - start + 1);
                    }
                }
            }
            if (expected == Integer.MAX_VALUE) {
                expected = 0;
            }
            if (shortestRangeAtLeast(values, target) != expected
                    || !java.util.Arrays.equals(snapshot, values)) {
                throw new AssertionError("Shortest range differs from exhaustive enumeration");
            }
        }
        if (shortestRangeAtLeast(new int[0], -1) != 0
                || shortestRangeAtLeast(new int[] {2, -1, 2}, 3) != 3
                || shortestRangeAtLeast(new int[] {Integer.MAX_VALUE, Integer.MAX_VALUE}, 4_294_967_294L) != 2
                || shortestRangeAtLeast(new int[] {0}, Long.MAX_VALUE) != 0
                || shortestRangeAtLeast(new int[] {-1}, Long.MIN_VALUE) != 1) {
            throw new AssertionError("Shortest range failed a boundary case");
        }
        System.out.println("505 shortest range checks passed.");
    }

    public static void main(String[] args) {
        checkShortestRanges();
        checkConsecutiveRuns();
        checkInversions();
        checkMissingPositives();
        checkMajorityValues();
        checkIncreasingSubsequences();
        checkHistogramRectangles();
        checkWindowMaxima();
        checkNextGreaterIndices();
        checkTrappedWater();
        checkProductsExceptSelf();
        checkDistinctRanges();
        checkDivisibleRanges();
        checkEquilibriumIndex();
        checkWindowSums();
        checkMaxRangeSum();
        var rangeRandom = new java.util.Random(1717);
        for (int trial = 0; trial < 500; trial++) {
            int[] sample = rangeRandom.ints(rangeRandom.nextInt(25), -4, 5).toArray();
            int target = rangeRandom.nextInt(17) - 8;
            int expectedLength = 0;
            for (int start = 0; start < sample.length; start++) {
                long sum = 0;
                for (int end = start; end < sample.length; end++) {
                    sum += sample[end];
                    if (sum == target) {
                        expectedLength = Math.max(expectedLength, end - start + 1);
                    }
                }
            }
            if (longestRangeWithSum(sample, target) != expectedLength) {
                throw new AssertionError("Longest range differs from exhaustive search");
            }
        }
        if (longestRangeWithSum(new int[] {0, 0, 0}, 0) != 3
                || longestRangeWithSum(new int[] {Integer.MAX_VALUE, Integer.MAX_VALUE}, -2) != 0) {
            throw new AssertionError("Longest range failed a repeated prefix or overflow check");
        }
        System.out.println("502 longest range checks passed.");
        checkRangeCounts();
        int[] input = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE};
        PrefixSums snapshot = new PrefixSums(input);
        input[0] = 0;
        if (snapshot.sum(0, 2) != 4_294_967_294L
                || snapshot.sum(2, 3) != Integer.MIN_VALUE
                || snapshot.sum(3, 3) != 0) {
            throw new AssertionError("Snapshot or integer boundary check failed");
        }
        for (int[] range : new int[][] {{-1, 2}, {1, 4}, {2, 1}}) {
            try {
                snapshot.sum(range[0], range[1]);
                throw new AssertionError("Accepted an invalid range");
            } catch (IndexOutOfBoundsException expected) {
                // Invalid ranges are rejected.
            }
        }

        Random random = new Random(1068);
        for (int length = 0; length <= 64; length++) {
            int[] values = random.ints(length).toArray();
            PrefixSums sums = new PrefixSums(values);
            for (int from = 0; from <= length; from++) {
                long expected = 0;
                for (int to = from; to <= length; to++) {
                    if (sums.sum(from, to) != expected) {
                        throw new AssertionError("Wrong sum for [" + from + ", " + to + ")");
                    }
                    if (to < length) {
                        expected += values[to];
                    }
                }
            }
        }
        System.out.println("Prefix sums passed all range, snapshot, and boundary checks.");
    }
}
