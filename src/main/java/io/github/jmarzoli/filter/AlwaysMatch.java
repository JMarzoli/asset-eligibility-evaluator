package io.github.jmarzoli.filter;

import java.util.Map;
import java.util.Objects;

/**
 * Matches every asset.
 * It's the explicit way to say that there are no requirements.
 */
public final class AlwaysMatch implements Filter {

    @Override
    public boolean matches(Map<String, String> asset) {
        Objects.requireNonNull(asset, "asset must not be null");
        return true;
    }

    @Override
    public String toString() {
        return "TRUE";
    }

}
