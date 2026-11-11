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

    public static void main(String[] args) {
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
