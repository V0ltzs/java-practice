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

    /** Returns the nonnegative least common multiple, or zero if either input is zero. */
    public static long lcm(int left, int right) {
        if (left == 0 || right == 0) {
            return 0;
        }
        return Math.abs((left / gcd(left, right)) * right);
    }

    /** Coefficients x and y satisfy left * x + right * y == gcd. */
    public record Bezout(long gcd, long x, long y) {}

    /** Finds the nonnegative GCD and its coefficients using extended Euclid. */
    public static Bezout extendedGcd(int left, int right) {
        long a = Math.abs((long) left);
        long b = Math.abs((long) right);
        long x = 1, nextX = 0;
        long y = 0, nextY = 1;
        while (b != 0) {
            long quotient = a / b;
            long remainder = a % b;
            long newX = x - quotient * nextX;
            long newY = y - quotient * nextY;
            a = b;
            b = remainder;
            x = nextX;
            nextX = newX;
            y = nextY;
            nextY = newY;
        }
        return new Bezout(a, left < 0 ? -x : x, right < 0 ? -y : y);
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
                int multiple = 0;
                if (a != 0 && b != 0) {
                    multiple = Math.abs(a);
                    while (multiple % b != 0) {
                        multiple += Math.abs(a);
                    }
                }
                checkLcm(a, b, multiple);
            }
        }
        checkLcm(Integer.MIN_VALUE, Integer.MAX_VALUE, 4611686016279904256L);
        checkLcm(Integer.MIN_VALUE, Integer.MIN_VALUE, 2147483648L);
        checkLcm(Integer.MIN_VALUE, 0, 0);
        System.out.println("6,566 GCD and Bezout checks and 6,564 LCM checks passed.");
    }

    private static void checkLcm(int a, int b, long expected) {
        long actual = lcm(a, b);
        if (actual != expected) {
            throw new AssertionError("lcm(" + a + ", " + b + ") = " + actual
                    + ", expected " + expected);
        }
    }

    private static void check(int a, int b, long expected) {
        Bezout result = extendedGcd(a, b);
        if (result.gcd() != expected || a * result.x() + b * result.y() != expected) {
            throw new AssertionError("Invalid extended GCD for " + a + " and " + b);
        }
        long actual = gcd(a, b);
        if (actual != expected) {
            throw new AssertionError("gcd(" + a + ", " + b + ") = " + actual
                    + ", expected " + expected);
        }
    }
}
