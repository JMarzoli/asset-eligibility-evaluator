package io.github.jmarzoli.comparison;

/**
 * Case-insensitive text equality.
 */
public final class EqualTo implements ComparisonOperator {

    @Override
    public boolean test(String left, String right) {
        return left.equalsIgnoreCase(right);
    }

    @Override
    public String symbol() {
        return "=";
    }

}
