package io.github.jmarzoli.filter;

import io.github.jmarzoli.comparison.ComparisonOperator;

import java.util.Map;
import java.util.Objects;

/**
 * Compares the value of an asset property with a fixed value, using the given operator.
 * An asset that does not have the property does not match.
 */
public final class PropertyComparison implements Filter {

    private final String property;
    private final ComparisonOperator operator;
    private final String value;

    public PropertyComparison(String property, ComparisonOperator operator, String value) {
        this.property = Objects.requireNonNull(property, "property must not be null");
        this.operator = Objects.requireNonNull(operator, "operator must not be null");
        this.value = Objects.requireNonNull(value, "value must not be null");
    }

    @Override
    public boolean matches(Map<String, String> asset) {
        String actual = asset.get(property);
        return actual != null && operator.test(actual, value);
    }

    @Override
    public String toString() {
        return property + " " + operator.symbol() + " \"" + value + "\"";
    }

}
