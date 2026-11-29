package io.github.jmarzoli.filter;

import io.github.jmarzoli.comparison.ComparisonOperator;
import io.github.jmarzoli.operand.Operand;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Compares two operands using the given operator, e.g. a property with a fixed value, or two properties.
 * If either operand has no value for the asset (e.g. a missing property), the asset does not match.
 */
public final class Comparison implements Filter {

    private final Operand left;
    private final ComparisonOperator operator;
    private final Operand right;

    public Comparison(Operand left, ComparisonOperator operator, Operand right) {
        this.left = Objects.requireNonNull(left, "left must not be null");
        this.operator = Objects.requireNonNull(operator, "operator must not be null");
        this.right = Objects.requireNonNull(right, "right must not be null");
    }

    @Override
    public boolean matches(Map<String, String> asset) {
        Objects.requireNonNull(asset, "asset must not be null");
        Optional<String> leftValue = left.valueIn(asset);
        Optional<String> rightValue = right.valueIn(asset);
        return leftValue.isPresent() && rightValue.isPresent()
                && operator.test(leftValue.get(), rightValue.get());
    }

    @Override
    public String toString() {
        return left + " " + operator.symbol() + " " + right;
    }

}
