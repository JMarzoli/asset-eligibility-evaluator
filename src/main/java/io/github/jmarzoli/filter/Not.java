package io.github.jmarzoli.filter;

import java.util.Map;
import java.util.Objects;

/**
 * Matches an asset exactly when the wrapped filter does not match it.
 */
public final class Not implements Filter {

    private final Filter operand;

    public Not(Filter operand) {
        this.operand = Objects.requireNonNull(operand, "operand must not be null");
    }

    @Override
    public boolean matches(Map<String, String> asset) {
        return !operand.matches(asset);
    }

    @Override
    public String toString() {
        return "NOT " + operand;
    }

}
