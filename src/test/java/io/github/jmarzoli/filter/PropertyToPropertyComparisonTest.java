package io.github.jmarzoli.filter;

import io.github.jmarzoli.comparison.LessThanOrEqualTo;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PropertyToPropertyComparisonTest {

    private static final Map<String, String> SENSOR = Map.of(
            "currentTemperature", "70",
            "maxAllowedTemperature", "75");

    @Test
    void matchesWhenTheOperatorHolds() {
        Filter filter = new PropertyToPropertyComparison(
                "currentTemperature", new RecordingOperator(true), "maxAllowedTemperature");

        assertTrue(filter.matches(SENSOR));
    }

    @Test
    void doesNotMatchWhenTheOperatorDoesNotHold() {
        Filter filter = new PropertyToPropertyComparison(
                "currentTemperature", new RecordingOperator(false), "maxAllowedTemperature");

        assertFalse(filter.matches(SENSOR));
    }

    @Test
    void passesTheLeftPropertyValueAsLeftAndTheRightOneAsRight() {
        RecordingOperator operator = new RecordingOperator(true);

        new PropertyToPropertyComparison("currentTemperature", operator, "maxAllowedTemperature").matches(SENSOR);

        assertEquals("70", operator.left());
        assertEquals("75", operator.right());
    }

    @Test
    void doesNotMatchWhenEitherPropertyIsMissing() {
        RecordingOperator operator = new RecordingOperator(true);
        Filter filter = new PropertyToPropertyComparison("currentTemperature", operator, "maxAllowedTemperature");

        assertFalse(filter.matches(Map.of("maxAllowedTemperature", "75")));
        assertFalse(filter.matches(Map.of("currentTemperature", "70")));
        assertFalse(filter.matches(Map.of()));
        assertEquals(0, operator.calls());
    }

    @Test
    void doesNotMatchWhenEitherPropertyIsMappedToNull() {
        RecordingOperator operator = new RecordingOperator(true);
        Filter filter = new PropertyToPropertyComparison("currentTemperature", operator, "maxAllowedTemperature");
        Map<String, String> leftNull = new HashMap<>(SENSOR);
        leftNull.put("currentTemperature", null);
        Map<String, String> rightNull = new HashMap<>(SENSOR);
        rightNull.put("maxAllowedTemperature", null);

        assertFalse(filter.matches(leftNull));
        assertFalse(filter.matches(rightNull));
        assertEquals(0, operator.calls());
    }

    @Test
    void canCompareAPropertyWithItself() {
        Filter filter = new PropertyToPropertyComparison("currentTemperature", new LessThanOrEqualTo(), "currentTemperature");

        assertTrue(filter.matches(SENSOR));
    }

    @Test
    void treatsPropertyNamesAsCaseSensitive() {
        Filter filter = new PropertyToPropertyComparison(
                "currentTemperature", new RecordingOperator(true), "MaxAllowedTemperature");

        assertFalse(filter.matches(SENSOR));
    }

    @Test
    void rejectsNullArguments() {
        assertThrows(NullPointerException.class,
                () -> new PropertyToPropertyComparison(null, new LessThanOrEqualTo(), "maxAllowedTemperature"));
        assertThrows(NullPointerException.class,
                () -> new PropertyToPropertyComparison("currentTemperature", null, "maxAllowedTemperature"));
        assertThrows(NullPointerException.class,
                () -> new PropertyToPropertyComparison("currentTemperature", new LessThanOrEqualTo(), null));
    }

    @Test
    void rejectsNullAsset() {
        Filter filter = new PropertyToPropertyComparison(
                "currentTemperature", new RecordingOperator(true), "maxAllowedTemperature");

        assertThrows(NullPointerException.class, () -> filter.matches(null));
    }

    @Test
    void printsBothPropertyNamesWithoutQuotes() {
        Filter filter = new PropertyToPropertyComparison(
                "currentTemperature", new LessThanOrEqualTo(), "maxAllowedTemperature");

        assertEquals("currentTemperature <= maxAllowedTemperature", filter.toString());
    }

}
