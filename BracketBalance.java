import java.util.ArrayDeque;
import java.util.Objects;

/** Stack practice. Run with java BracketBalance.java. */
public final class BracketBalance {
    private BracketBalance() {}

    /** Checks nesting of (), [], and {}, ignoring other characters. */
    public static boolean isBalanced(String text) {
        return firstErrorIndex(text) == -1;
    }

    /**
     * Returns the UTF-16 index of the first unexpected or mismatched closer.
     * Returns text.length() if a closer is missing at the end, or -1 if balanced.
     */
    public static int firstErrorIndex(String text) {
        Objects.requireNonNull(text, "text");
        var expected = new ArrayDeque<Character>();
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            switch (ch) {
                case '(' -> expected.push(')');
                case '[' -> expected.push(']');
                case '{' -> expected.push('}');
                case ')', ']', '}' -> {
                    if (expected.isEmpty() || expected.pop() != ch) {
                        return i;
                    }
                }
                default -> { }
            }
        }
        return expected.isEmpty() ? -1 : text.length();
    }

    public static void main(String[] args) {
        check("", true);
        check("no brackets", true);
        check("f({a[0]})", true);
        check("()[]{}", true);
        check("([)]", false);
        check(")", false);
        check("(()", false);
        check("{]", false);
        check("[".repeat(10_000) + "]".repeat(10_000), true);
        checkIndex("", -1);
        checkIndex("a{b[c(d)]}", -1);
        checkIndex("a([)]", 3);
        checkIndex("ok](", 2);
        checkIndex("((x)", 4);
        checkIndex("(){}]", 4);
        checkIndex("\uD83D\uDE00]", 2);
        System.out.println("9 bracket nesting and 7 error position checks passed.");
    }

    private static void checkIndex(String input, int expected) {
        int actual = firstErrorIndex(input);
        if (actual != expected) {
            throw new AssertionError("Expected bracket error index " + expected + ", got " + actual);
        }
    }

    private static void check(String input, boolean expected) {
        if (isBalanced(input) != expected) {
            throw new AssertionError("Wrong result for input of length " + input.length());
        }
    }
}
