import java.util.ArrayDeque;
import java.util.Objects;

/** Stack practice. Run with java BracketBalance.java. */
public final class BracketBalance {
    private BracketBalance() {}

    /** Checks nesting of (), [], and {}, ignoring other characters. */
    public static boolean isBalanced(String text) {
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
                        return false;
                    }
                }
                default -> { }
            }
        }
        return expected.isEmpty();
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
        System.out.println("9 bracket nesting checks passed.");
    }

    private static void check(String input, boolean expected) {
        if (isBalanced(input) != expected) {
            throw new AssertionError("Wrong result for input of length " + input.length());
        }
    }
}
