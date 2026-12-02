import java.util.Arrays;
import java.util.Random;

/** Merge sorted arrays and sort arbitrary arrays by merging. */
public final class MergeSorted {
    private MergeSorted() {}

    /** Returns a new sorted array containing all elements from both inputs. */
    public static int[] merge(int[] left, int[] right) {
        int[] result = new int[Math.addExact(left.length, right.length)];
        mergeInto(left, 0, left.length, right, 0, right.length, result, 0);
        return result;
    }

    /** Returns a sorted copy in O(n log n) time using O(n) extra space. */
    public static int[] sortedCopy(int[] values) {
        int[] result = values.clone();
        sort(result, new int[result.length], 0, result.length);
        return result;
    }

    private static void sort(int[] values, int[] buffer, int start, int end) {
        if (end - start < 2) {
            return;
        }
        int mid = start + (end - start) / 2;
        sort(values, buffer, start, mid);
        sort(values, buffer, mid, end);
        mergeInto(values, start, mid, values, mid, end, buffer, start);
        System.arraycopy(buffer, start, values, start, end - start);
    }

    private static void mergeInto(int[] left, int i, int leftEnd,
            int[] right, int j, int rightEnd, int[] result, int out) {
        while (i < leftEnd && j < rightEnd) {
            if (left[i] <= right[j]) {
                result[out++] = left[i++];
            } else {
                result[out++] = right[j++];
            }
        }
        System.arraycopy(left, i, result, out, leftEnd - i);
        out += leftEnd - i;
        System.arraycopy(right, j, result, out, rightEnd - j);
    }

    /** Returns the sorted multiset intersection of two ascending arrays. */
    public static int[] intersect(int[] left, int[] right) {
        int[] common = new int[Math.min(left.length, right.length)];
        int i = 0;
        int j = 0;
        int size = 0;
        while (i < left.length && j < right.length) {
            if (left[i] < right[j]) {
                i++;
            } else if (left[i] > right[j]) {
                j++;
            } else {
                common[size++] = left[i];
                i++;
                j++;
            }
        }
        return Arrays.copyOf(common, size);
    }

    private static void checkIntersection(int[] left, int[] right) {
        int[] originalLeft = left.clone();
        int[] originalRight = right.clone();
        var counts = new java.util.HashMap<Integer, Integer>();
        for (int value : right) {
            counts.merge(value, 1, Integer::sum);
        }
        var expected = new java.util.ArrayList<Integer>();
        for (int value : left) {
            int count = counts.getOrDefault(value, 0);
            if (count > 0) {
                expected.add(value);
                counts.put(value, count - 1);
            }
        }
        int[] actual = intersect(left, right);
        int[] oracle = expected.stream().mapToInt(Integer::intValue).toArray();
        if (!Arrays.equals(actual, oracle) || actual == left || actual == right
                || !Arrays.equals(left, originalLeft) || !Arrays.equals(right, originalRight)
                || !Arrays.equals(actual, intersect(right, left))) {
            throw new AssertionError("Intersection violated multiplicity, symmetry, or input preservation");
        }
    }

    /** Returns the sorted set union of two ascending arrays in O(n + m) time. */
    public static int[] union(int[] left, int[] right) {
        int[] merged = merge(left, right);
        int size = 0;
        for (int value : merged) {
            if (size == 0 || merged[size - 1] != value) {
                merged[size++] = value;
            }
        }
        return Arrays.copyOf(merged, size);
    }

    private static void checkUnion(int[] left, int[] right) {
        int[] leftSnapshot = left.clone();
        int[] rightSnapshot = right.clone();
        var expected = new java.util.TreeSet<Integer>();
        for (int value : left) {
            expected.add(value);
        }
        for (int value : right) {
            expected.add(value);
        }
        int[] oracle = expected.stream().mapToInt(Integer::intValue).toArray();
        int[] actual = union(left, right);
        if (!Arrays.equals(actual, oracle) || actual == left || actual == right
                || !Arrays.equals(left, leftSnapshot) || !Arrays.equals(right, rightSnapshot)) {
            throw new AssertionError("Sorted union differs from set union or changes an input");
        }
    }

    /** Returns distinct left values absent from right, given ascending inputs. */
    public static int[] difference(int[] left, int[] right) {
        int[] result = new int[left.length];
        int size = 0;
        int j = 0;
        for (int i = 0; i < left.length; i++) {
            if (i > 0 && left[i] == left[i - 1]) {
                continue;
            }
            while (j < right.length && right[j] < left[i]) {
                j++;
            }
            if (j == right.length || right[j] != left[i]) {
                result[size++] = left[i];
            }
        }
        return Arrays.copyOf(result, size);
    }

    private static void checkDifference(int[] left, int[] right) {
        int[] originalLeft = left.clone();
        int[] originalRight = right.clone();
        var expected = new java.util.TreeSet<Integer>();
        for (int value : left) {
            expected.add(value);
        }
        for (int value : right) {
            expected.remove(value);
        }
        int[] actual = difference(left, right);
        if (!Arrays.equals(actual, expected.stream().mapToInt(Integer::intValue).toArray())
                || actual == left || actual == right
                || !Arrays.equals(left, originalLeft) || !Arrays.equals(right, originalRight)) {
            throw new AssertionError("Sorted difference violated set semantics or input preservation");
        }
    }

    /** Returns whether distinct positions in an ascending array sum to target. */
    public static boolean hasPairSum(int[] values, long target) {
        int left = 0;
        int right = values.length - 1;
        while (left < right) {
            long sum = (long) values[left] + values[right];
            if (sum == target) {
                return true;
            }
            if (sum < target) {
                left++;
            } else {
                right--;
            }
        }
        return false;
    }

    private static void checkPairSums() {
        Random random = new Random(1202);
        for (int trial = 0; trial < 500; trial++) {
            int[] values = random.ints(random.nextInt(30), -20, 21).sorted().toArray();
            long target = random.nextInt(101) - 50;
            boolean expected = false;
            for (int i = 0; i < values.length; i++) {
                for (int j = i + 1; j < values.length; j++) {
                    expected |= (long) values[i] + values[j] == target;
                }
            }
            int[] snapshot = values.clone();
            if (hasPairSum(values, target) != expected || !Arrays.equals(values, snapshot)) {
                throw new AssertionError("Pair sum differs from exhaustive search");
            }
        }
        if (hasPairSum(new int[] {2}, 4) || !hasPairSum(new int[] {2, 2}, 4)
                || !hasPairSum(new int[] {Integer.MAX_VALUE, Integer.MAX_VALUE}, 4_294_967_294L)
                || hasPairSum(new int[] {Integer.MIN_VALUE, Integer.MIN_VALUE}, 0)
                || hasPairSum(new int[] {-1, 1}, Long.MAX_VALUE)) {
            throw new AssertionError("Pair sum failed a distinct-position or overflow check");
        }
        System.out.println("505 sorted pair sum checks passed.");
    }

    public static void main(String[] args) {
        checkPairSums();
        checkDifference(new int[0], new int[0]);
        checkDifference(new int[] {Integer.MIN_VALUE, 0, 0, Integer.MAX_VALUE}, new int[] {0});
        checkDifference(new int[] {1, 1, 2}, new int[0]);
        int[] same = {1, 1, 2};
        checkDifference(same, same);
        Random differenceRandom = new Random(2424);
        for (int trial = 0; trial < 500; trial++) {
            checkDifference(differenceRandom.ints(differenceRandom.nextInt(40), -10, 11).sorted().toArray(),
                    differenceRandom.ints(differenceRandom.nextInt(40), -10, 11).sorted().toArray());
        }
        System.out.println("504 sorted set difference checks passed.");
        checkUnion(new int[0], new int[0]);
        checkUnion(new int[] {Integer.MIN_VALUE, 0, 0}, new int[] {0, Integer.MAX_VALUE});
        checkUnion(new int[] {1, 1}, new int[0]);
        Random unionRandom = new Random(2121);
        for (int trial = 0; trial < 500; trial++) {
            checkUnion(unionRandom.ints(unionRandom.nextInt(40), -10, 11).sorted().toArray(),
                    unionRandom.ints(unionRandom.nextInt(40), -10, 11).sorted().toArray());
        }
        System.out.println("503 sorted set union checks passed.");
        Random intersectionRandom = new Random(1919);
        for (int trial = 0; trial < 1000; trial++) {
            int[] left = intersectionRandom.ints(intersectionRandom.nextInt(50), -5, 6).sorted().toArray();
            int[] right = intersectionRandom.ints(intersectionRandom.nextInt(50), -5, 6).sorted().toArray();
            checkIntersection(left, right);
        }
        int[] shared = {Integer.MIN_VALUE, 0, 0, Integer.MAX_VALUE};
        checkIntersection(shared, shared);
        System.out.println("1,001 intersection oracle and input preservation checks passed.");
        if (!Arrays.equals(intersect(new int[] {1, 1, 1, 3, 5}, new int[] {1, 1, 2, 5}),
                new int[] {1, 1, 5})
                || intersect(new int[0], new int[] {0}).length != 0
                || intersect(new int[] {-1}, new int[] {1}).length != 0
                || !Arrays.equals(intersect(new int[] {Integer.MIN_VALUE, Integer.MAX_VALUE},
                        new int[] {Integer.MAX_VALUE}), new int[] {Integer.MAX_VALUE})) {
            throw new AssertionError("Sorted multiset intersection failed");
        }
        System.out.println("4 sorted intersection checks passed.");
        check(new int[0], new int[0]);
        check(new int[0], new int[] {1, 2});
        check(new int[] {1, 2}, new int[0]);
        check(new int[] {Integer.MIN_VALUE, 3, 3}, new int[] {3, Integer.MAX_VALUE});
        Random random = new Random(1414);
        for (int trial = 0; trial < 500; trial++) {
            int[] left = random.ints(random.nextInt(50), -20, 21).sorted().toArray();
            int[] right = random.ints(random.nextInt(50), -20, 21).sorted().toArray();
            check(left, right);
        }
        System.out.println("504 sorted merge checks passed.");

        checkSort(new int[0]);
        checkSort(new int[] {7});
        checkSort(new int[] {Integer.MAX_VALUE, 0, 0, Integer.MIN_VALUE});
        checkSort(new int[] {-4, -1, 0, 3, 8});
        for (int trial = 0; trial < 500; trial++) {
            checkSort(random.ints(random.nextInt(100), -20, 21).toArray());
        }
        System.out.println("504 merge sort checks passed.");
    }

    private static void checkSort(int[] values) {
        int[] original = values.clone();
        int[] expected = values.clone();
        Arrays.sort(expected);
        int[] actual = sortedCopy(values);
        if (actual == values || !Arrays.equals(expected, actual) || !Arrays.equals(original, values)) {
            throw new AssertionError("Merge sort returned a wrong result or reused or changed the input");
        }
    }

    private static void check(int[] left, int[] right) {
        int[] originalLeft = left.clone();
        int[] originalRight = right.clone();
        int[] expected = Arrays.copyOf(left, left.length + right.length);
        System.arraycopy(right, 0, expected, left.length, right.length);
        Arrays.sort(expected);
        int[] actual = merge(left, right);
        if (actual == left || actual == right || !Arrays.equals(expected, actual)
                || !Arrays.equals(originalLeft, left) || !Arrays.equals(originalRight, right)) {
            throw new AssertionError("Merge produced a wrong result or reused or changed an input");
        }
    }
}
