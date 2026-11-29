package io.github.jmarzoli.comparison;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GreaterThanOrEqualToTest {

    private final GreaterThanOrEqualTo greaterThanOrEqualTo = new GreaterThanOrEqualTo();

    @ParameterizedTest
    @CsvSource({
            "85, 20",
            "20, 20",
            "20.0, 20",
            "20, 20.00",
            "-1, -5",
            "0, -0.5",
            // compared as text, these two would give the opposite result
            "10, 9",
            "100, 20"
    })
    void holdsWhenTheLeftValueIsGreaterOrEqual(String left, String right) {
        assertTrue(greaterThanOrEqualTo.test(left, right));
    }

    @ParameterizedTest
    @CsvSource({
            "10, 20",
            "19.99, 20",
            "-5, -1",
            // compared as text, these two would give the opposite result
            "9, 10",
            "20, 100"
    })
    void doesNotHoldWhenTheLeftValueIsLess(String left, String right) {
        assertFalse(greaterThanOrEqualTo.test(left, right));
    }

    @Test
    void usesGreaterThanOrEqualSignAsSymbol() {
        assertEquals(">=", greaterThanOrEqualTo.symbol());
    }

}
