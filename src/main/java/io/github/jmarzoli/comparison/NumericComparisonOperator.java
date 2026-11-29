package io.github.jmarzoli.comparison;

import java.math.BigDecimal;

/**
 * Base class for operators that compare two values as decimal numbers.
 * It defines in one place what counts as a valid number: if either value is not one, the comparison does not hold.
 * Subclasses only decide which results of the numeric comparison satisfy them.
 */
public abstract class NumericComparisonOperator implements ComparisonOperator {

    @Override
    public final boolean test(String left, String right) {
        BigDecimal leftNumber;
        BigDecimal rightNumber;
        try {
            leftNumber = new BigDecimal(left);
            rightNumber = new BigDecimal(right);
        } catch (NumberFormatException e) {
            return false;
        }
        return holds(leftNumber.compareTo(rightNumber));
    }

    /**
     * @param comparison negative, zero or positive as the left number is less than, equal to or greater than the right one
     * @return true if the comparison holds for that result
     */
    protected abstract boolean holds(int comparison);

}
