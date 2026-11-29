package io.github.jmarzoli.comparison;

/**
 * Numeric "greater than or equal to".
 */
public final class GreaterThanOrEqualTo extends NumericComparisonOperator {

    @Override
    protected boolean holds(int comparison) {
        return comparison >= 0;
    }

    @Override
    public String symbol() {
        return ">=";
    }

}
