# Java Practice

Small, meaningful Java programming improvements with executable checks.

## Run all checks

From the repository root, use a **JDK 17 or newer** (no external dependencies):

```sh
java RunChecks.java
```

The runner compiles all exercise sources for Java 17 into a temporary directory,
executes each suite, and removes the temporary compiled files. A compilation
error or failed check causes a nonzero exit. Checks do not require the JVM
`-ea` flag.

## Exercises and coverage

- `BinarySearch.firstIndexOf` and `lastIndexOf`: first/last occurrence in a
  sorted ascending array, or -1 when absent. O(log n) time, O(1) space;
  input is not modified. Includes edge cases and 23,000 seeded comparisons
  against linear scans.
- `BinarySearchExtremes`: regression checks on 300 seeded arrays with values
  spanning the integer range, including Integer.MIN_VALUE/MAX_VALUE.
- `InsertionSort.sort`: ascending in-place insertion sort, O(n²) worst-case
  time and O(1) space; already sorted input takes O(n) time. Includes 506
  example/random cases, all 3,280 arrays of length 0–7 over {-1, 0, 1},
  repeated-sort checks, and null handling.

Search arrays must already be sorted. Search and sort methods reject null.

To run the standalone suites individually:

```sh
java BinarySearch.java
java InsertionSort.java
javac BinarySearch.java
java BinarySearchExtremes.java
```

The last suite depends on BinarySearch, so its standalone command needs that
class compiled first. Prefer the all-checks runner to avoid manual compilation.

## Contribution workflow

Inspect current main and recent history before choosing useful work.
Run relevant checks before committing each completed improvement separately
to main using the account's verified GitHub email. Never create empty commits,
fake activity, backdated commits, duplicate work, or unrelated churn.
If validation or access fails, report the blocker.
