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

    /**
     * Returns the inverse in [0, modulus).
     * @throws IllegalArgumentException if modulus is less than two
     * @throws ArithmeticException if value and modulus are not coprime
     */
    public static int modularInverse(int value, int modulus) {
        if (modulus < 2) {
            throw new IllegalArgumentException("Modulus must be at least two");
        }
        Bezout result = extendedGcd(value, modulus);
        if (result.gcd() != 1) {
            throw new ArithmeticException("Value and modulus must be coprime");
        }
        return Math.floorMod(result.x(), modulus);
    }

    private static void checkInverses() {
        for (int modulus = 2; modulus <= 32; modulus++) {
            for (int value = -32; value <= 32; value++) {
                int expected = 0;
                while (expected < modulus && Math.floorMod(value * expected, modulus) != 1) {
                    expected++;
                }
                int actual;
                try {
                    actual = modularInverse(value, modulus);
                } catch (ArithmeticException failure) {
                    if (expected == modulus) {
                        continue;
                    }
                    throw failure;
                }
                if (actual != expected) {
                    throw new AssertionError("Wrong inverse for " + value + " modulo " + modulus);
                }
            }
        }
        if (modularInverse(Integer.MIN_VALUE, Integer.MAX_VALUE) != Integer.MAX_VALUE - 1) {
            throw new AssertionError("Wrong inverse at integer limits");
        }
        for (int modulus : new int[] {-7, 0, 1}) {
            try {
                modularInverse(3, modulus);
                throw new AssertionError("Accepted invalid modulus " + modulus);
            } catch (IllegalArgumentException expected) {
                // Invalid moduli are rejected.
            }
        }
        System.out.println("2,019 modular inverse checks passed.");
    }

    /** Computes base^exponent modulo a positive modulus in O(log exponent) time. */
    public static int modularPower(int base, int exponent, int modulus) {
        if (exponent < 0 || modulus <= 0) {
            throw new IllegalArgumentException("Exponent must be nonnegative and modulus positive");
        }
        long factor = Math.floorMod(base, modulus);
        long result = 1 % modulus;
        while (exponent > 0) {
            if ((exponent & 1) != 0) {
                result = result * factor % modulus;
            }
            factor = factor * factor % modulus;
            exponent >>>= 1;
        }
        return (int) result;
    }

    private static void checkModularPower() {
        var random = new java.util.Random(2222);
        for (int trial = 0; trial < 1000; trial++) {
            int base = random.nextInt();
            int exponent = random.nextInt(Integer.MAX_VALUE);
            int modulus = 1 + random.nextInt(Integer.MAX_VALUE);
            int expected = java.math.BigInteger.valueOf(base).modPow(
                    java.math.BigInteger.valueOf(exponent),
                    java.math.BigInteger.valueOf(modulus)).intValueExact();
            if (modularPower(base, exponent, modulus) != expected) {
                throw new AssertionError("Modular power differs from BigInteger");
            }
        }
        if (modularPower(0, 0, 1) != 0 || modularPower(Integer.MIN_VALUE, 0, 7) != 1
                || modularPower(-2, 3, 5) != 2) {
            throw new AssertionError("Modular power failed a boundary case");
        }
        for (int[] invalid : new int[][] {{2, -1, 5}, {2, 3, 0}, {2, 3, -5}}) {
            try {
                modularPower(invalid[0], invalid[1], invalid[2]);
                throw new AssertionError("Invalid modular power arguments accepted");
            } catch (IllegalArgumentException expected) {
                // Invalid arguments have no supported result.
            }
        }
        System.out.println("1,006 modular power checks passed.");
    }

    /** Tests primality of any signed int using trial division through its square root. */
    public static boolean isPrime(int value) {
        if (value < 2) {
            return false;
        }
        if (value % 2 == 0) {
            return value == 2;
        }
        for (int divisor = 3; divisor <= value / divisor; divisor += 2) {
            if (value % divisor == 0) {
                return false;
            }
        }
        return true;
    }

    private static void checkPrimes() {
        boolean[] composite = new boolean[10_001];
        composite[0] = true;
        composite[1] = true;
        for (int prime = 2; prime * prime < composite.length; prime++) {
            if (!composite[prime]) {
                for (int multiple = prime * prime; multiple < composite.length; multiple += prime) {
                    composite[multiple] = true;
                }
            }
        }
        for (int value = 0; value < composite.length; value++) {
            if (isPrime(value) == composite[value]) {
                throw new AssertionError("Primality differs from sieve for " + value);
            }
        }
        if (isPrime(Integer.MIN_VALUE) || isPrime(-1) || !isPrime(Integer.MAX_VALUE)
                || isPrime(2_147_395_600) || isPrime(561)) {
            throw new AssertionError("Primality failed a boundary or composite case");
        }
        System.out.println("10,006 primality checks passed.");
    }

    /** Returns prime factors in ascending order, including repeats. Requires value >= 1. */
    public static int[] primeFactors(int value) {
        if (value < 1) {
            throw new IllegalArgumentException("Value must be positive");
        }
        var factors = new java.util.ArrayList<Integer>();
        for (int divisor = 2; divisor <= value / divisor; divisor++) {
            while (value % divisor == 0) {
                factors.add(divisor);
                value /= divisor;
            }
        }
        if (value > 1) {
            factors.add(value);
        }
        return factors.stream().mapToInt(Integer::intValue).toArray();
    }

    private static void checkPrimeFactors() {
        int[][] examples = {{1}, {12, 2, 2, 3}, {97, 97},
                {Integer.MAX_VALUE, Integer.MAX_VALUE}};
        for (int[] example : examples) {
            if (!java.util.Arrays.equals(primeFactors(example[0]),
                    java.util.Arrays.copyOfRange(example, 1, example.length))) {
                throw new AssertionError("Incorrect prime factors");
            }
        }
        var random = new java.util.Random(2727);
        for (int trial = 0; trial < 500; trial++) {
            int value = 1 + random.nextInt(Integer.MAX_VALUE);
            long product = 1;
            int previous = 1;
            for (int factor : primeFactors(value)) {
                if (factor < previous || !java.math.BigInteger.valueOf(factor).isProbablePrime(50)) {
                    throw new AssertionError("Factors must be ordered primes");
                }
                product *= factor;
                previous = factor;
            }
            if (product != value) {
                throw new AssertionError("Factors do not reconstruct input");
            }
        }
        for (int invalid : new int[] {0, -1, Integer.MIN_VALUE}) {
            try {
                primeFactors(invalid);
                throw new AssertionError("Nonpositive input accepted");
            } catch (IllegalArgumentException expected) {
                // Factorization requires a positive integer.
            }
        }
        System.out.println("507 prime factorization checks passed.");
    }

    /** Counts positive integers up to value that are coprime to it. Requires value >= 1. */
    public static int totient(int value) {
        int result = value;
        int previous = 0;
        for (int prime : primeFactors(value)) {
            if (prime != previous) {
                result -= result / prime;
                previous = prime;
            }
        }
        return result;
    }

    private static void checkTotient() {
        for (int value = 1; value <= 500; value++) {
            int expected = 0;
            for (int candidate = 1; candidate <= value; candidate++) {
                if (java.math.BigInteger.valueOf(value).gcd(
                        java.math.BigInteger.valueOf(candidate)).intValue() == 1) {
                    expected++;
                }
            }
            if (totient(value) != expected) {
                throw new AssertionError("Totient differs from direct coprime counting");
            }
        }
        if (totient(Integer.MAX_VALUE) != Integer.MAX_VALUE - 1
                || totient(1_073_741_824) != 536_870_912) {
            throw new AssertionError("Totient failed a large prime or prime power");
        }
        for (int invalid : new int[] {0, -1, Integer.MIN_VALUE}) {
            try {
                totient(invalid);
                throw new AssertionError("Nonpositive totient input accepted");
            } catch (IllegalArgumentException expected) {
                // Totient requires a positive integer.
            }
        }
        System.out.println("505 totient checks passed.");
    }

    public static void main(String[] args) {
        checkTotient();
        checkPrimeFactors();
        checkPrimes();
        checkModularPower();
        checkInverses();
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
