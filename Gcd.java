/** Euclid's algorithm for signed int inputs. Run with java Gcd.java. */
public final class Gcd {
    private Gcd() {}

    /** Returns the nonnegative GCD, with gcd(0, 0) defined as zero. */
    public static long gcd(int left, int right) {
        // Widen before taking the absolute value of Integer.MIN_VALUE.
        long a = Math.abs((long) left);
        long b = Math.abs((long) right);
        while (b != 0) {
            long remainder = a % b;
            a = b;
            b = remainder;
        }
        return a;
    }

    public static void main(String[] args) {
        check(0, 0, 0);
        check(0, -42, 42);
        check(Integer.MIN_VALUE, 0, 2147483648L);
        check(Integer.MIN_VALUE, Integer.MAX_VALUE, 1);
        check(-54, 24, 6);
        for (int a = -40; a <= 40; a++) {
            for (int b = -40; b <= 40; b++) {
                int expected = Math.max(Math.abs(a), Math.abs(b));
                while (expected > 0 && (a % expected != 0 || b % expected != 0)) {
                    expected--;
                }
                check(a, b, expected);
            }
        }
        System.out.println("6,566 GCD checks passed.");
    }

    private static void check(int a, int b, long expected) {
        long actual = gcd(a, b);
        if (actual != expected) {
            throw new AssertionError("gcd(" + a + ", " + b + ") = " + actual
                    + ", expected " + expected);
        }
    }
}
