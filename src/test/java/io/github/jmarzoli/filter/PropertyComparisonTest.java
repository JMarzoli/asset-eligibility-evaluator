package io.github.jmarzoli.filter;

import io.github.jmarzoli.comparison.EqualTo;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PropertyComparisonTest {

    @Test
    void matchesWhenTheOperatorHolds() {
        Filter filter = new PropertyComparison("zone", new RecordingOperator(true), "Lombardy-Plant-A");

        assertTrue(filter.matches(Map.of("zone", "Lombardy-Plant-A")));
    }

    @Test
    void doesNotMatchWhenTheOperatorDoesNotHold() {
        Filter filter = new PropertyComparison("zone", new RecordingOperator(false), "Lombardy-Plant-A");

        assertFalse(filter.matches(Map.of("zone", "Lombardy-Plant-A")));
    }

    @Test
    void passesThePropertyValueAsLeftAndTheFixedValueAsRight() {
        RecordingOperator operator = new RecordingOperator(true);

        new PropertyComparison("batteryLevel", operator, "20").matches(Map.of("batteryLevel", "85"));

        assertEquals("85", operator.left());
        assertEquals("20", operator.right());
    }

    @Test
    void doesNotMatchWhenThePropertyIsMissing() {
        RecordingOperator operator = new RecordingOperator(true);
        Filter filter = new PropertyComparison("zone", operator, "Lombardy-Plant-A");

        assertFalse(filter.matches(Map.of("isOnline", "true")));
        assertEquals(0, operator.calls());
    }

    @Test
    void doesNotMatchWhenThePropertyIsMappedToNull() {
        RecordingOperator operator = new RecordingOperator(true);
        Filter filter = new PropertyComparison("zone", operator, "Lombardy-Plant-A");
        Map<String, String> asset = new HashMap<>();
        asset.put("zone", null);

        assertFalse(filter.matches(asset));
        assertEquals(0, operator.calls());
    }

    @Test
    void rejectsNullAsset() {
        Filter filter = new PropertyComparison("zone", new RecordingOperator(true), "Lombardy-Plant-A");

        assertThrows(NullPointerException.class, () -> filter.matches(null));
    }

    @Test
    void treatsPropertyNamesAsCaseSensitive() {
        Filter filter = new PropertyComparison("zone", new RecordingOperator(true), "Lombardy-Plant-A");

        assertFalse(filter.matches(Map.of("Zone", "Lombardy-Plant-A")));
    }

    @Test
    void printsPropertyOperatorAndQuotedValue() {
        Filter filter = new PropertyComparison("zone", new EqualTo(), "Lombardy-Plant-A");

        assertEquals("zone = \"Lombardy-Plant-A\"", filter.toString());
    }

    @Test
    void rejectsNullArguments() {
        assertThrows(NullPointerException.class, () -> new PropertyComparison(null, new EqualTo(), "x"));
        assertThrows(NullPointerException.class, () -> new PropertyComparison("zone", null, "x"));
        assertThrows(NullPointerException.class, () -> new PropertyComparison("zone", new EqualTo(), null));
    }

}
