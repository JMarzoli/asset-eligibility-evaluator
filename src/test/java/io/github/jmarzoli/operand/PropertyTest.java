package io.github.jmarzoli.operand;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PropertyTest {

    private final Operand zone = new Property("zone");

    @Test
    void givesThePropertyValue() {
        assertEquals(Optional.of("Lombardy-Plant-A"), zone.valueIn(Map.of("zone", "Lombardy-Plant-A")));
    }

    @Test
    void givesNoValueWhenThePropertyIsMissing() {
        assertEquals(Optional.empty(), zone.valueIn(Map.of("isOnline", "true")));
    }

    @Test
    void givesNoValueWhenThePropertyIsMappedToNull() {
        Map<String, String> asset = new HashMap<>();
        asset.put("zone", null);

        assertEquals(Optional.empty(), zone.valueIn(asset));
    }

    @Test
    void givesAnEmptyStringAsAValue() {
        assertEquals(Optional.of(""), zone.valueIn(Map.of("zone", "")));
    }

    @Test
    void treatsPropertyNamesAsCaseSensitive() {
        assertEquals(Optional.empty(), zone.valueIn(Map.of("Zone", "Lombardy-Plant-A")));
    }

    @Test
    void rejectsNullName() {
        assertThrows(NullPointerException.class, () -> new Property(null));
    }

    @Test
    void rejectsNullAsset() {
        assertThrows(NullPointerException.class, () -> zone.valueIn(null));
    }

    @Test
    void printsItsName() {
        assertEquals("zone", zone.toString());
    }

}
