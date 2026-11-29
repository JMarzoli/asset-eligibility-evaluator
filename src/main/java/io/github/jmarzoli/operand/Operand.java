package io.github.jmarzoli.operand;

import java.util.Map;
import java.util.Optional;

/**
 * One side of a comparison: something that gives a value for an asset,
 * like one of its properties or a fixed value.
 * Its {@code toString()} is used in the string representation of the filter.
 */
public interface Operand {

    /**
     * Gives this operand's value for the asset.
     *
     * @param asset the asset's properties, keyed by name
     * @return the value, or empty if the asset doesn't provide one (e.g. a missing property)
     */
    Optional<String> valueIn(Map<String, String> asset);

}
