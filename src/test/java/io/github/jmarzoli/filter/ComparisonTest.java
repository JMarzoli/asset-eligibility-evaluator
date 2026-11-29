package io.github.jmarzoli.filter;

import io.github.jmarzoli.comparison.EqualTo;
import io.github.jmarzoli.comparison.LessThanOrEqualTo;
import io.github.jmarzoli.operand.Property;
import io.github.jmarzoli.operand.Value;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ComparisonTest {

    private static final Map<String, String> SENSOR = Map.of(
            "batteryLevel", "85",
            "currentTemperature", "70",
            "maxAllowedTemperature", "75");

    @Test
    void matchesWhenTheOperatorHolds() {
        Filter filter = new Comparison(new Property("batteryLevel"), new RecordingOperator(true), new Value("20"));

        assertTrue(filter.matches(SENSOR));
    }

    @Test
    void doesNotMatchWhenTheOperatorDoesNotHold() {
        Filter filter = new Comparison(new Property("batteryLevel"), new RecordingOperator(false), new Value("20"));

        assertFalse(filter.matches(SENSOR));
    }

    @Test
    void comparesAPropertyWithAFixedValue() {
        RecordingOperator operator = new RecordingOperator(true);

        new Comparison(new Property("batteryLevel"), operator, new Value("20")).matches(SENSOR);

        assertEquals("85", operator.left());
        assertEquals("20", operator.right());
    }

    @Test
    void comparesTwoProperties() {
        RecordingOperator operator = new RecordingOperator(true);

        new Comparison(new Property("currentTemperature"), operator, new Property("maxAllowedTemperature"))
                .matches(SENSOR);

        assertEquals("70", operator.left());
        assertEquals("75", operator.right());
    }

    @Test
    void comparesAFixedValueWithAProperty() {
        RecordingOperator operator = new RecordingOperator(true);

        new Comparison(new Value("20"), operator, new Property("batteryLevel")).matches(SENSOR);

        assertEquals("20", operator.left());
        assertEquals("85", operator.right());
    }

    @Test
    void doesNotMatchWhenEitherSideHasNoValue() {
        RecordingOperator operator = new RecordingOperator(true);
        Filter filter = new Comparison(
                new Property("currentTemperature"), operator, new Property("maxAllowedTemperature"));

        assertFalse(filter.matches(Map.of("maxAllowedTemperature", "75")));
        assertFalse(filter.matches(Map.of("currentTemperature", "70")));
        assertFalse(filter.matches(Map.of()));
        assertEquals(0, operator.calls());
    }

    @Test
    void doesNotMatchWhenThePropertyIsMappedToNull() {
        RecordingOperator operator = new RecordingOperator(true);
        Filter filter = new Comparison(new Property("batteryLevel"), operator, new Value("20"));
        Map<String, String> asset = new HashMap<>();
        asset.put("batteryLevel", null);

        assertFalse(filter.matches(asset));
        assertEquals(0, operator.calls());
    }

    @Test
    void canCompareAPropertyWithItself() {
        Filter filter = new Comparison(
                new Property("currentTemperature"), new LessThanOrEqualTo(), new Property("currentTemperature"));

        assertTrue(filter.matches(SENSOR));
    }

    @Test
    void rejectsNullArguments() {
        assertThrows(NullPointerException.class,
                () -> new Comparison(null, new EqualTo(), new Value("x")));
        assertThrows(NullPointerException.class,
                () -> new Comparison(new Property("zone"), null, new Value("x")));
        assertThrows(NullPointerException.class,
                () -> new Comparison(new Property("zone"), new EqualTo(), null));
    }

    @Test
    void rejectsNullAsset() {
        // two fixed values never read the asset, so this checks the filter's own null check
        Filter filter = new Comparison(new Value("20"), new RecordingOperator(true), new Value("20"));

        assertThrows(NullPointerException.class, () -> filter.matches(null));
    }

    @Test
    void printsAPropertyComparedWithAFixedValue() {
        Filter filter = new Comparison(new Property("zone"), new EqualTo(), new Value("Lombardy-Plant-A"));

        assertEquals("zone = \"Lombardy-Plant-A\"", filter.toString());
    }

    @Test
    void printsTwoComparedPropertiesWithoutQuotes() {
        Filter filter = new Comparison(
                new Property("currentTemperature"), new LessThanOrEqualTo(), new Property("maxAllowedTemperature"));

        assertEquals("currentTemperature <= maxAllowedTemperature", filter.toString());
    }

}
