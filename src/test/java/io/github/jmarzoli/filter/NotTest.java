package io.github.jmarzoli.filter;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.github.jmarzoli.filter.StubFilters.matching;
import static io.github.jmarzoli.filter.StubFilters.notMatching;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NotTest {

    private static final Map<String, String> ANY_ASSET = Map.of();

    @Test
    void matchesWhenTheFilterDoesNotMatch() {
        assertTrue(new Not(notMatching("a")).matches(ANY_ASSET));
    }

    @Test
    void doesNotMatchWhenTheFilterMatches() {
        assertFalse(new Not(matching("a")).matches(ANY_ASSET));
    }

    @Test
    void doubleNegationGivesTheOriginalResult() {
        assertTrue(new Not(new Not(matching("a"))).matches(ANY_ASSET));
        assertFalse(new Not(new Not(notMatching("a"))).matches(ANY_ASSET));
    }

    @Test
    void printsNotFollowedByTheFilter() {
        assertEquals("NOT a", new Not(matching("a")).toString());
        assertEquals("NOT (a AND b)", new Not(new And(matching("a"), matching("b"))).toString());
    }

    @Test
    void rejectsNullFilter() {
        assertThrows(NullPointerException.class, () -> new Not(null));
    }

}
