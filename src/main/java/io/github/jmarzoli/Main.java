package io.github.jmarzoli;

import io.github.jmarzoli.comparison.EqualTo;
import io.github.jmarzoli.comparison.GreaterThanOrEqualTo;
import io.github.jmarzoli.filter.And;
import io.github.jmarzoli.filter.Filter;
import io.github.jmarzoli.filter.PropertyComparison;

import java.util.HashMap;
import java.util.Map;

public class Main {

    public static void main(String[] args) {

        // 1. creating the asset

        Map<String, String> sensor = new HashMap<>();
        sensor.put("zone", "Lombardy-Plant-A");
        sensor.put("isOnline", "true");
        sensor.put("batteryLevel", "85");
        sensor.put("firmwareVersion", "2.4.1");

        // 2. creating the filter

        // the asset operates in the zone "Lombardy-Plant-A"
        Filter inZone = new PropertyComparison("zone", new EqualTo(), "Lombardy-Plant-A");
        // the asset is currently online
        Filter isOnline = new PropertyComparison("isOnline", new EqualTo(), "true");
        // the asset has a battery level of at least 20%
        Filter hasEnoughBattery = new PropertyComparison("batteryLevel", new GreaterThanOrEqualTo(), "20");
        Filter firmwareVersion = new PropertyComparison("firmwareVersion", new EqualTo(), "2.4.1");

        Filter eligibility = new And(inZone, isOnline, hasEnoughBattery, firmwareVersion);

        // 3. testing the asset on the filter

        Boolean result = eligibility.matches(sensor);

        System.out.println("Testing asset: " + sensor);
        System.out.println("Using filter: " + eligibility);
        System.out.println("Result is: " + (result ? "passed" : "rejected"));

    }

}
