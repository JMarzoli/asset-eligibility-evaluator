package io.github.jmarzoli;

import io.github.jmarzoli.comparison.EqualTo;
import io.github.jmarzoli.comparison.GreaterThanOrEqualTo;
import io.github.jmarzoli.comparison.LessThanOrEqualTo;
import io.github.jmarzoli.comparison.VersionAtLeast;
import io.github.jmarzoli.filter.And;
import io.github.jmarzoli.filter.Comparison;
import io.github.jmarzoli.filter.Filter;
import io.github.jmarzoli.filter.Not;
import io.github.jmarzoli.filter.Or;
import io.github.jmarzoli.filter.PropertyExists;
import io.github.jmarzoli.operand.Property;
import io.github.jmarzoli.operand.Value;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The example from the assignment, plus a few realistic scenarios, using real filters and real assets.
 */
class AssetEligibilityScenarioTest {

    private final Filter eligibility = new And(
            new Comparison(new Property("zone"), new EqualTo(), new Value("Lombardy-Plant-A")),
            new Comparison(new Property("isOnline"), new EqualTo(), new Value("true")),
            new Comparison(new Property("batteryLevel"), new GreaterThanOrEqualTo(), new Value("20")));

    private static Map<String, String> sensor() {
        Map<String, String> sensor = new HashMap<>();
        sensor.put("zone", "Lombardy-Plant-A");
        sensor.put("isOnline", "true");
        sensor.put("batteryLevel", "85");
        sensor.put("firmwareVersion", "2.4.1");
        return sensor;
    }

    @Test
    void sensorFromTheAssignmentMatches() {
        assertTrue(eligibility.matches(sensor()));
    }

    @Test
    void sensorNoLongerMatchesWhenTheBatteryDropsTo10() {
        Map<String, String> sensor = sensor();
        sensor.put("batteryLevel", "10");

        assertFalse(eligibility.matches(sensor));
    }

    @Test
    void sensorMatchesWithTheBatteryExactlyAtTheLimit() {
        Map<String, String> sensor = sensor();
        sensor.put("batteryLevel", "20");

        assertTrue(eligibility.matches(sensor));
    }

    @Test
    void sensorDoesNotMatchWhenOfflineOrInAnotherZone() {
        Map<String, String> offline = sensor();
        offline.put("isOnline", "false");
        Map<String, String> otherZone = sensor();
        otherZone.put("zone", "Lombardy-Plant-B");

        assertFalse(eligibility.matches(offline));
        assertFalse(eligibility.matches(otherZone));
    }

    @Test
    void sensorMatchesRegardlessOfTheCaseOfItsValues() {
        Map<String, String> sensor = sensor();
        sensor.put("zone", "LOMBARDY-PLANT-A");
        sensor.put("isOnline", "TRUE");

        assertTrue(eligibility.matches(sensor));
    }

    @Test
    void sensorDoesNotMatchWhenTheBatteryLevelIsMissingOrNotANumber() {
        Map<String, String> missing = sensor();
        missing.remove("batteryLevel");
        Map<String, String> notANumber = sensor();
        notANumber.put("batteryLevel", "n/a");

        assertFalse(eligibility.matches(missing));
        assertFalse(eligibility.matches(notANumber));
    }

    @Test
    void printsTheWholeCriteria() {
        assertEquals(
                "(zone = \"Lombardy-Plant-A\" AND isOnline = \"true\" AND batteryLevel >= \"20\")",
                eligibility.toString());
    }

    @Test
    void evaluatesNestedCriteria() {
        // in Plant-A, or anywhere else with recent firmware as long as it isn't overheating
        Filter criteria = new Or(
                new Comparison(new Property("zone"), new EqualTo(), new Value("Lombardy-Plant-A")),
                new And(
                        new Comparison(new Property("firmwareVersion"), new VersionAtLeast(), new Value("2.4.1")),
                        new Not(new Comparison(
                                new Property("currentTemperature"), new GreaterThanOrEqualTo(), new Value("80")))));

        assertTrue(criteria.matches(Map.of("zone", "Lombardy-Plant-A")));
        assertTrue(criteria.matches(Map.of(
                "zone", "Piedmont-Plant-B", "firmwareVersion", "2.10.0", "currentTemperature", "45")));
        assertFalse(criteria.matches(Map.of(
                "zone", "Piedmont-Plant-B", "firmwareVersion", "2.10.0", "currentTemperature", "95")));
        assertFalse(criteria.matches(Map.of(
                "zone", "Piedmont-Plant-B", "firmwareVersion", "2.3.9", "currentTemperature", "45")));
        assertEquals(
                "(zone = \"Lombardy-Plant-A\" OR (firmwareVersion >= version \"2.4.1\" AND NOT currentTemperature >= \"80\"))",
                criteria.toString());
    }

    @Test
    void currentTemperatureMustNotExceedTheMaximumAllowed() {
        Filter withinLimit = new Comparison(
                new Property("currentTemperature"), new LessThanOrEqualTo(), new Property("maxAllowedTemperature"));

        assertTrue(withinLimit.matches(Map.of("currentTemperature", "70", "maxAllowedTemperature", "75")));
        assertTrue(withinLimit.matches(Map.of("currentTemperature", "75", "maxAllowedTemperature", "75")));
        assertFalse(withinLimit.matches(Map.of("currentTemperature", "80", "maxAllowedTemperature", "75")));
        assertFalse(withinLimit.matches(Map.of("currentTemperature", "70")));
    }

    @Test
    void firmwareMustBeAtLeastTheMinimumRequiredByTheAsset() {
        // the same operators work between two properties, here with versions
        Filter upToDate = new Comparison(
                new Property("firmwareVersion"), new VersionAtLeast(), new Property("minFirmwareVersion"));

        assertTrue(upToDate.matches(Map.of("firmwareVersion", "2.10.0", "minFirmwareVersion", "2.4.1")));
        assertFalse(upToDate.matches(Map.of("firmwareVersion", "2.3.9", "minFirmwareVersion", "2.4.1")));
    }

    @Test
    void negatingAConditionOnAMissingPropertyMatches() {
        // documented consequence of "a missing property doesn't match"
        Filter notInPlantB = new Not(
                new Comparison(new Property("zone"), new EqualTo(), new Value("Lombardy-Plant-B")));

        assertTrue(notInPlantB.matches(Map.of("isOnline", "true")));
    }

    @Test
    void requiringThePropertyToExistAvoidsMatchingAssetsWithoutIt() {
        // the explicit way around the previous case: "has a zone, and it isn't Plant-B"
        Filter hasAZoneOtherThanPlantB = new And(
                new PropertyExists("zone"),
                new Not(new Comparison(new Property("zone"), new EqualTo(), new Value("Lombardy-Plant-B"))));

        assertFalse(hasAZoneOtherThanPlantB.matches(Map.of("isOnline", "true")));
        assertTrue(hasAZoneOtherThanPlantB.matches(Map.of("zone", "Lombardy-Plant-A")));
        assertFalse(hasAZoneOtherThanPlantB.matches(Map.of("zone", "Lombardy-Plant-B")));
        assertEquals(
                "(zone EXISTS AND NOT zone = \"Lombardy-Plant-B\")",
                hasAZoneOtherThanPlantB.toString());
    }

    @Test
    void sameFilterGivesIndependentResultsAcrossAssets() {
        Map<String, String> lowBattery = sensor();
        lowBattery.put("batteryLevel", "5");
        Map<String, String> offline = sensor();
        offline.put("isOnline", "false");

        List<Boolean> results = List.of(sensor(), lowBattery, offline, sensor()).stream()
                .map(eligibility::matches)
                .toList();

        assertEquals(List.of(true, false, false, true), results);
    }

}
