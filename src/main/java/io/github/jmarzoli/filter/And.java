package io.github.jmarzoli.filter;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Matches an asset only when all the given filters match it.
 * Filters are evaluated in order, stopping at the first one that does not match.
 */
public final class And implements Filter {

    private final List<Filter> filters;

    /**
     * @throws IllegalArgumentException if no filter is given
     * @throws NullPointerException     if any filter is null
     */
    public And(Filter... filters) {
        this(List.of(filters));
    }

    /**
     * @throws IllegalArgumentException if the list is empty
     * @throws NullPointerException     if the list or any of its filters is null
     */
    public And(List<? extends Filter> filters) {
        this.filters = List.copyOf(filters);
        if (this.filters.isEmpty()) {
            throw new IllegalArgumentException("And requires at least one filter");
        }
    }

    @Override
    public boolean matches(Map<String, String> asset) {
        return filters.stream().allMatch(filter -> filter.matches(asset));
    }

    @Override
    public String toString() {
        return filters.stream()
                .map(Filter::toString)
                .collect(Collectors.joining(" AND ", "(", ")"));
    }

}
