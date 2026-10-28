# Java Practice

Small, meaningful Java programming improvements with executable checks.

## Requirements and checks

Use Java 17 or newer. No external dependencies are needed.

```sh
java BinarySearch.java
```

This runs 14 checks covering empty input, single elements, boundaries, absent values, duplicate values, integer extremes, and null handling. Checks throw AssertionError on failure and do not depend on the JVM -ea flag.

## Exercises

- `BinarySearch.firstIndexOf`: find the first occurrence in a sorted ascending array in O(log n) time and O(1) extra space. Input must already be sorted; it is not modified.

## Contribution workflow

Inspect the current main branch before choosing a small algorithm, regression test, or bug fix. Run relevant checks before committing. Keep each completed improvement in its own descriptive commit on main. Use the account's verified GitHub email. Never create empty commits, fake activity, backdated commits, or unrelated churn. If validation or access fails, report the blocker without manufacturing a commit.
