package io.github.jmarzoli.filter;

import io.github.jmarzoli.comparison.ComparisonOperator;

import java.util.Map;
import java.util.Objects;

/**
 * Compares the values of two properties of the same asset, using the given operator.
 * An asset that does not have both properties does not match.
 */
public final class PropertyToPropertyComparison implements Filter {

    private final String leftProperty;
    private final ComparisonOperator operator;
    private final String rightProperty;

    public PropertyToPropertyComparison(String leftProperty, ComparisonOperator operator, String rightProperty) {
        this.leftProperty = Objects.requireNonNull(leftProperty, "leftProperty must not be null");
        this.operator = Objects.requireNonNull(operator, "operator must not be null");
        this.rightProperty = Objects.requireNonNull(rightProperty, "rightProperty must not be null");
    }

    @Override
    public boolean matches(Map<String, String> asset) {
        String leftValue = asset.get(leftProperty);
        String rightValue = asset.get(rightProperty);
        return leftValue != null && rightValue != null && operator.test(leftValue, rightValue);
    }

    @Override
    public String toString() {
        return leftProperty + " " + operator.symbol() + " " + rightProperty;
    }

}
