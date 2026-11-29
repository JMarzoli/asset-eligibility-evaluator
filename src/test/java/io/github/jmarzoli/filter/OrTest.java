package io.github.jmarzoli.filter;

import io.github.jmarzoli.comparison.EqualTo;
import io.github.jmarzoli.operand.Property;
import io.github.jmarzoli.operand.Value;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static io.github.jmarzoli.filter.StubFilters.matching;
import static io.github.jmarzoli.filter.StubFilters.mustNotBeEvaluated;
import static io.github.jmarzoli.filter.StubFilters.notMatching;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrTest {

    private static final Map<String, String> ANY_ASSET = Map.of();

    @Test
    void matchesWhenAllFiltersMatch() {
        assertTrue(new Or(matching("a"), matching("b"), matching("c")).matches(ANY_ASSET));
    }

    @Test
    void matchesWhenAnyFilterMatches() {
        assertTrue(new Or(matching("a"), notMatching("b"), notMatching("c")).matches(ANY_ASSET));
        assertTrue(new Or(notMatching("a"), matching("b"), notMatching("c")).matches(ANY_ASSET));
        assertTrue(new Or(notMatching("a"), notMatching("b"), matching("c")).matches(ANY_ASSET));
    }

    @Test
    void doesNotMatchWhenNoFilterMatches() {
        assertFalse(new Or(notMatching("a"), notMatching("b")).matches(ANY_ASSET));
    }

    @Test
    void withASingleFilterGivesThatFilterResult() {
        assertTrue(new Or(matching("a")).matches(ANY_ASSET));
        assertFalse(new Or(notMatching("a")).matches(ANY_ASSET));
    }

    @Test
    void stopsAtTheFirstFilterThatMatches() {
        assertTrue(new Or(notMatching("a"), matching("b"), mustNotBeEvaluated()).matches(ANY_ASSET));
    }

    @Test
    void acceptsAListOfAnyFilterType() {
        List<Comparison> comparisons = List.of(
                new Comparison(new Property("zone"), new EqualTo(), new Value("Lombardy-Plant-A")),
                new Comparison(new Property("zone"), new EqualTo(), new Value("Lombardy-Plant-B")));

        Filter filter = new Or(comparisons);

        assertTrue(filter.matches(Map.of("zone", "Lombardy-Plant-B")));
        assertFalse(filter.matches(Map.of("zone", "Lombardy-Plant-C")));
    }

    @Test
    void isNotAffectedByLaterChangesToTheGivenList() {
        List<Filter> filters = new ArrayList<>(List.of(notMatching("a")));
        Filter filter = new Or(filters);

        filters.add(matching("b"));

        assertFalse(filter.matches(ANY_ASSET));
        assertEquals("(a)", filter.toString());
    }

    @Test
    void isNotAffectedByLaterChangesToTheGivenArray() {
        Filter[] filters = {notMatching("a")};
        Filter filter = new Or(filters);

        filters[0] = matching("b");

        assertFalse(filter.matches(ANY_ASSET));
        assertEquals("(a)", filter.toString());
    }

    @Test
    void rejectsAnEmptyListOfFilters() {
        assertThrows(IllegalArgumentException.class, () -> new Or());
        assertThrows(IllegalArgumentException.class, () -> new Or(List.of()));
    }

    @Test
    void rejectsNullFilters() {
        assertThrows(NullPointerException.class, () -> new Or(matching("a"), null));
        assertThrows(NullPointerException.class, () -> new Or(Arrays.asList(matching("a"), null)));
        assertThrows(NullPointerException.class, () -> new Or((Filter[]) null));
        assertThrows(NullPointerException.class, () -> new Or((List<Filter>) null));
    }

    @Test
    void printsTheFiltersJoinedByOr() {
        assertEquals("(a OR b OR c)", new Or(matching("a"), matching("b"), matching("c")).toString());
    }

}
