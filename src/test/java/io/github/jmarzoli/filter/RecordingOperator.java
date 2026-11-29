package io.github.jmarzoli.filter;

import io.github.jmarzoli.comparison.ComparisonOperator;

/**
 * A comparison operator with a fixed result that records what it was asked to compare,
 * used to test the {@link Comparison} filter in isolation.
 */
final class RecordingOperator implements ComparisonOperator {

    private final boolean result;
    private String left;
    private String right;
    private int calls;

    RecordingOperator(boolean result) {
        this.result = result;
    }

    @Override
    public boolean test(String left, String right) {
        this.left = left;
        this.right = right;
        calls++;
        return result;
    }

    @Override
    public String symbol() {
        return "~";
    }

    String left() {
        return left;
    }

    String right() {
        return right;
    }

    int calls() {
        return calls;
    }

}
