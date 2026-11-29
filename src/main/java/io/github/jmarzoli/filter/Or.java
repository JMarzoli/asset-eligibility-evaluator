package io.github.jmarzoli.filter;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Matches an asset when at least one of the given filters matches it.
 * Filters are evaluated in order, stopping at the first one that matches.
 */
public final class Or implements Filter {

    private final List<Filter> filters;

    /**
     * @throws IllegalArgumentException if no filter is given
     * @throws NullPointerException     if any filter is null
     */
    public Or(Filter... filters) {
        this(List.of(filters));
    }

    /**
     * @throws IllegalArgumentException if the list is empty
     * @throws NullPointerException     if the list or any of its filters is null
     */
    public Or(List<? extends Filter> filters) {
        this.filters = List.copyOf(filters);
        if (this.filters.isEmpty()) {
            throw new IllegalArgumentException("Or requires at least one filter");
        }
    }

    @Override
    public boolean matches(Map<String, String> asset) {
        return filters.stream().anyMatch(filter -> filter.matches(asset));
    }

    @Override
    public String toString() {
        return filters.stream()
                .map(Filter::toString)
                .collect(Collectors.joining(" OR ", "(", ")"));
    }

}
