package io.github.jmarzoli.filter;

import java.util.Map;

/**
 * A condition that an asset either matches or not.
 * Filters can be nested freely with {@link And}, {@link Or} and {@link Not}.
 */
public interface Filter {

    /**
     * Checks whether the asset matches this filter.
     *
     * @param asset the asset's properties, keyed by name. Names are case-sensitive,
     *              and a property mapped to {@code null} counts as missing
     * @return true if the asset matches this filter
     * @throws NullPointerException if the asset is null
     */
    boolean matches(Map<String, String> asset);

}
