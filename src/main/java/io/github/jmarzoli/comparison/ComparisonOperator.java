package io.github.jmarzoli.comparison;

/**
 * Compares two property values.
 * Each implementation decides how the raw string values are interpreted (as text, as numbers, ...).
 */
public interface ComparisonOperator {

    /**
     * @param left  the left value, never null
     * @param right the right value, never null
     * @return true if the comparison holds
     */
    boolean test(String left, String right);

    /**
     * @return the symbol used in the string representation of a filter, e.g. {@code "="}
     */
    String symbol();

}
