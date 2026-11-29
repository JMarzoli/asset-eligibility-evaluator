package io.github.jmarzoli.operand;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValueTest {

    private final Operand twenty = new Value("20");

    @Test
    void givesTheSameValueForAnyAsset() {
        assertEquals(Optional.of("20"), twenty.valueIn(Map.of()));
        assertEquals(Optional.of("20"), twenty.valueIn(Map.of("batteryLevel", "85")));
    }

    @Test
    void rejectsNullValue() {
        assertThrows(NullPointerException.class, () -> new Value(null));
    }

    @Test
    void printsTheValueInQuotes() {
        assertEquals("\"20\"", twenty.toString());
    }

}
