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

class AndTest {

    private static final Map<String, String> ANY_ASSET = Map.of();

    @Test
    void matchesWhenAllFiltersMatch() {
        assertTrue(new And(matching("a"), matching("b"), matching("c")).matches(ANY_ASSET));
    }

    @Test
    void doesNotMatchWhenAnyFilterDoesNotMatch() {
        assertFalse(new And(notMatching("a"), matching("b"), matching("c")).matches(ANY_ASSET));
        assertFalse(new And(matching("a"), notMatching("b"), matching("c")).matches(ANY_ASSET));
        assertFalse(new And(matching("a"), matching("b"), notMatching("c")).matches(ANY_ASSET));
    }

    @Test
    void doesNotMatchWhenNoFilterMatches() {
        assertFalse(new And(notMatching("a"), notMatching("b")).matches(ANY_ASSET));
    }

    @Test
    void withASingleFilterGivesThatFilterResult() {
        assertTrue(new And(matching("a")).matches(ANY_ASSET));
        assertFalse(new And(notMatching("a")).matches(ANY_ASSET));
    }

    @Test
    void stopsAtTheFirstFilterThatDoesNotMatch() {
        assertFalse(new And(matching("a"), notMatching("b"), mustNotBeEvaluated()).matches(ANY_ASSET));
    }

    @Test
    void acceptsAListOfAnyFilterType() {
        List<Comparison> comparisons = List.of(
                new Comparison(new Property("zone"), new EqualTo(), new Value("Lombardy-Plant-A")),
                new Comparison(new Property("isOnline"), new EqualTo(), new Value("true")));

        Filter filter = new And(comparisons);

        assertTrue(filter.matches(Map.of("zone", "Lombardy-Plant-A", "isOnline", "true")));
        assertFalse(filter.matches(Map.of("zone", "Lombardy-Plant-A", "isOnline", "false")));
    }

    @Test
    void isNotAffectedByLaterChangesToTheGivenList() {
        List<Filter> filters = new ArrayList<>(List.of(matching("a")));
        Filter filter = new And(filters);

        filters.add(notMatching("b"));

        assertTrue(filter.matches(ANY_ASSET));
        assertEquals("(a)", filter.toString());
    }

    @Test
    void isNotAffectedByLaterChangesToTheGivenArray() {
        Filter[] filters = {matching("a")};
        Filter filter = new And(filters);

        filters[0] = notMatching("b");

        assertTrue(filter.matches(ANY_ASSET));
        assertEquals("(a)", filter.toString());
    }

    @Test
    void rejectsAnEmptyListOfFilters() {
        assertThrows(IllegalArgumentException.class, () -> new And());
        assertThrows(IllegalArgumentException.class, () -> new And(List.of()));
    }

    @Test
    void rejectsNullFilters() {
        assertThrows(NullPointerException.class, () -> new And(matching("a"), null));
        assertThrows(NullPointerException.class, () -> new And(Arrays.asList(matching("a"), null)));
        assertThrows(NullPointerException.class, () -> new And((Filter[]) null));
        assertThrows(NullPointerException.class, () -> new And((List<Filter>) null));
    }

    @Test
    void printsTheFiltersJoinedByAnd() {
        assertEquals("(a AND b AND c)", new And(matching("a"), matching("b"), matching("c")).toString());
    }

}
