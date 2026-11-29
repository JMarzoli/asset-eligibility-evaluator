package io.github.jmarzoli.filter;

import java.util.Map;
import java.util.Objects;

/**
 * Matches no asset.
 * It's the explicit way to say that nothing is eligible.
 */
public final class NeverMatch implements Filter {

    @Override
    public boolean matches(Map<String, String> asset) {
        Objects.requireNonNull(asset, "asset must not be null");
        return false;
    }

    @Override
    public String toString() {
        return "FALSE";
    }

}
