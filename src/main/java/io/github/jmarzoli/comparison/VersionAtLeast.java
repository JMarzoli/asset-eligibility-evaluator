package io.github.jmarzoli.comparison;

import java.math.BigInteger;
import java.util.regex.Pattern;

/**
 * Version "at least", e.g. for firmware: {@code "2.10.0"} is at least {@code "2.4.1"}.
 * A version is a sequence of non-negative integers separated by dots, compared part by part.
 * Missing parts count as 0, so {@code "2.4"} is the same version as {@code "2.4.0"}.
 * If either value is not such a version (e.g. {@code "2.4.1-beta"}), the comparison does not hold.
 */
public final class VersionAtLeast implements ComparisonOperator {

    private static final Pattern VERSION = Pattern.compile("\\d+(\\.\\d+)*");

    @Override
    public boolean test(String left, String right) {
        if (!VERSION.matcher(left).matches() || !VERSION.matcher(right).matches()) {
            return false;
        }
        return compare(left.split("\\."), right.split("\\.")) >= 0;
    }

    @Override
    public String symbol() {
        return ">= version";
    }

    private static int compare(String[] left, String[] right) {
        for (int i = 0; i < Math.max(left.length, right.length); i++) {
            int comparison = part(left, i).compareTo(part(right, i));
            if (comparison != 0) {
                return comparison;
            }
        }
        return 0;
    }

    private static BigInteger part(String[] parts, int index) {
        return index < parts.length ? new BigInteger(parts[index]) : BigInteger.ZERO;
    }

}
