package io.github.jmarzoli.comparison;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LessThanOrEqualToTest {

    private final LessThanOrEqualTo lessThanOrEqualTo = new LessThanOrEqualTo();

    @ParameterizedTest
    @CsvSource({
            "20, 85",
            "20, 20",
            "20.0, 20",
            "20, 20.00",
            "-5, -1",
            "-0.5, 0",
            // compared as text, these two would give the opposite result
            "9, 10",
            "20, 100"
    })
    void holdsWhenTheLeftValueIsLessOrEqual(String left, String right) {
        assertTrue(lessThanOrEqualTo.test(left, right));
    }

    @ParameterizedTest
    @CsvSource({
            "20, 10",
            "20.01, 20",
            "-1, -5",
            // compared as text, these two would give the opposite result
            "10, 9",
            "100, 20"
    })
    void doesNotHoldWhenTheLeftValueIsGreater(String left, String right) {
        assertFalse(lessThanOrEqualTo.test(left, right));
    }

    @Test
    void usesLessThanOrEqualSignAsSymbol() {
        assertEquals("<=", lessThanOrEqualTo.symbol());
    }

}
