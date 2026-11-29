package io.github.jmarzoli.operand;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * A fixed value, the same for every asset.
 */
public final class Value implements Operand {

    private final String value;

    public Value(String value) {
        this.value = Objects.requireNonNull(value, "value must not be null");
    }

    @Override
    public Optional<String> valueIn(Map<String, String> asset) {
        return Optional.of(value);
    }

    @Override
    public String toString() {
        return "\"" + value + "\"";
    }

}
