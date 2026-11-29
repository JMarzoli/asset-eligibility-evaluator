package io.github.jmarzoli.filter;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.github.jmarzoli.filter.StubFilters.matching;
import static io.github.jmarzoli.filter.StubFilters.notMatching;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlwaysMatchTest {

    private final Filter alwaysMatch = new AlwaysMatch();

    @Test
    void matchesAnyAsset() {
        assertTrue(alwaysMatch.matches(Map.of()));
        assertTrue(alwaysMatch.matches(Map.of("zone", "Lombardy-Plant-A", "batteryLevel", "85")));
    }

    @Test
    void doesNotChangeTheResultOfAnAnd() {
        assertTrue(new And(alwaysMatch, matching("a")).matches(Map.of()));
        assertFalse(new And(alwaysMatch, notMatching("a")).matches(Map.of()));
    }

    @Test
    void matchesNothingWhenNegated() {
        assertFalse(new Not(alwaysMatch).matches(Map.of()));
    }

    @Test
    void rejectsNullAsset() {
        assertThrows(NullPointerException.class, () -> alwaysMatch.matches(null));
    }

    @Test
    void printsTrue() {
        assertEquals("TRUE", alwaysMatch.toString());
    }

}
