package io.github.jmarzoli.filter;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.github.jmarzoli.filter.StubFilters.matching;
import static io.github.jmarzoli.filter.StubFilters.notMatching;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NeverMatchTest {

    private final Filter neverMatch = new NeverMatch();

    @Test
    void matchesNoAsset() {
        assertFalse(neverMatch.matches(Map.of()));
        assertFalse(neverMatch.matches(Map.of("zone", "Lombardy-Plant-A", "batteryLevel", "85")));
    }

    @Test
    void doesNotChangeTheResultOfAnOr() {
        assertTrue(new Or(neverMatch, matching("a")).matches(Map.of()));
        assertFalse(new Or(neverMatch, notMatching("a")).matches(Map.of()));
    }

    @Test
    void matchesEverythingWhenNegated() {
        assertTrue(new Not(neverMatch).matches(Map.of()));
    }

    @Test
    void rejectsNullAsset() {
        assertThrows(NullPointerException.class, () -> neverMatch.matches(null));
    }

    @Test
    void printsFalse() {
        assertEquals("FALSE", neverMatch.toString());
    }

}
