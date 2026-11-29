package io.github.jmarzoli.comparison;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the parsing rules shared by all numeric operators, through a test-only subclass.
 */
class NumericComparisonOperatorTest {

    /**
     * Holds for any comparison result and remembers the result it was given.
     */
    private static final class RecordingOperator extends NumericComparisonOperator {

        private Integer lastComparison;

        @Override
        protected boolean holds(int comparison) {
            lastComparison = comparison;
            return true;
        }

        @Override
        public String symbol() {
            return "?";
        }

    }

    private final RecordingOperator operator = new RecordingOperator();

    @ParameterizedTest
    @CsvSource({
            "20, 20",
            "-5, 3",
            "20.5, 1",
            "0.001, 0",
            "1e2, 100",
            "+7, 7"
    })
    void acceptsValidNumbers(String left, String right) {
        assertTrue(operator.test(left, right));
    }

    @Test
    void passesTheSignOfTheNumericComparison() {
        operator.test("1", "2");
        assertTrue(operator.lastComparison < 0);

        operator.test("2", "2");
        assertEquals(0, operator.lastComparison);

        operator.test("3", "2");
        assertTrue(operator.lastComparison > 0);
    }

    @Test
    void comparesValuesNotTheirScale() {
        operator.test("20.0", "20");
        assertEquals(0, operator.lastComparison);
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "", " 85", "85 ", "85%", "1,5", "NaN", "Infinity", "0x1A"})
    void doesNotHoldWhenTheLeftValueIsNotANumber(String invalid) {
        assertFalse(operator.test(invalid, "20"));
        assertNull(operator.lastComparison);
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "", " 85", "85 ", "85%", "1,5", "NaN", "Infinity", "0x1A"})
    void doesNotHoldWhenTheRightValueIsNotANumber(String invalid) {
        assertFalse(operator.test("20", invalid));
        assertNull(operator.lastComparison);
    }

}
