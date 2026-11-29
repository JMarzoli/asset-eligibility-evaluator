package io.github.jmarzoli.filter;

import java.util.Map;
import java.util.Objects;

/**
 * Matches an asset that has the given property.
 * A property mapped to null counts as missing, like everywhere else in the API.
 */
public final class PropertyExists implements Filter {

    private final String property;

    public PropertyExists(String property) {
        this.property = Objects.requireNonNull(property, "property must not be null");
    }

    @Override
    public boolean matches(Map<String, String> asset) {
        return asset.get(property) != null;
    }

    @Override
    public String toString() {
        return property + " EXISTS";
    }

}
