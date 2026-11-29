package io.github.jmarzoli.operand;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * The value of a property of the asset, looked up by name (case-sensitive).
 * A property that is missing or mapped to null gives no value.
 */
public final class Property implements Operand {

    private final String name;

    public Property(String name) {
        this.name = Objects.requireNonNull(name, "name must not be null");
    }

    @Override
    public Optional<String> valueIn(Map<String, String> asset) {
        return Optional.ofNullable(asset.get(name));
    }

    @Override
    public String toString() {
        return name;
    }

}
