package io.github.jmarzoli.filter;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PropertyExistsTest {

    private final Filter zoneExists = new PropertyExists("zone");

    @Test
    void matchesWhenThePropertyIsPresent() {
        assertTrue(zoneExists.matches(Map.of("zone", "Lombardy-Plant-A")));
    }

    @Test
    void doesNotMatchWhenThePropertyIsMissing() {
        assertFalse(zoneExists.matches(Map.of("isOnline", "true")));
        assertFalse(zoneExists.matches(Map.of()));
    }

    @Test
    void doesNotMatchWhenThePropertyIsMappedToNull() {
        Map<String, String> asset = new HashMap<>();
        asset.put("zone", null);

        assertFalse(zoneExists.matches(asset));
    }

    @Test
    void matchesAnEmptyValue() {
        assertTrue(zoneExists.matches(Map.of("zone", "")));
    }

    @Test
    void treatsPropertyNamesAsCaseSensitive() {
        assertFalse(zoneExists.matches(Map.of("Zone", "Lombardy-Plant-A")));
    }

    @Test
    void rejectsNullProperty() {
        assertThrows(NullPointerException.class, () -> new PropertyExists(null));
    }

    @Test
    void rejectsNullAsset() {
        assertThrows(NullPointerException.class, () -> zoneExists.matches(null));
    }

    @Test
    void printsThePropertyFollowedByExists() {
        assertEquals("zone EXISTS", zoneExists.toString());
    }

}
