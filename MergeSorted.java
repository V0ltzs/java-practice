import java.util.Arrays;
import java.util.Random;

/** Merge two ascending arrays in linear time. */
public final class MergeSorted {
    private MergeSorted() {}

    /** Returns a new sorted array containing all elements from both inputs. */
    public static int[] merge(int[] left, int[] right) {
        int[] result = new int[Math.addExact(left.length, right.length)];
        int i = 0;
        int j = 0;
        int out = 0;
        while (i < left.length && j < right.length) {
            if (left[i] <= right[j]) {
                result[out++] = left[i++];
            } else {
                result[out++] = right[j++];
            }
        }
        System.arraycopy(left, i, result, out, left.length - i);
        out += left.length - i;
        System.arraycopy(right, j, result, out, right.length - j);
        return result;
    }

    public static void main(String[] args) {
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
