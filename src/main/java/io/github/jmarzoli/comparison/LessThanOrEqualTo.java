package io.github.jmarzoli.comparison;

/**
 * Numeric "less than or equal to".
 */
public final class LessThanOrEqualTo extends NumericComparisonOperator {

    @Override
    protected boolean holds(int comparison) {
        return comparison <= 0;
    }

    @Override
    public String symbol() {
        return "<=";
    }

}
