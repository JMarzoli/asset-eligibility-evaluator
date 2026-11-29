package io.github.jmarzoli.comparison;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VersionAtLeastTest {

    private final VersionAtLeast versionAtLeast = new VersionAtLeast();

    @ParameterizedTest
    @CsvSource({
            "2.4.1, 2.4.1",
            "2.4.2, 2.4.1",
            "2.5.0, 2.4.1",
            "3.0.0, 2.4.1",
            "3, 2.99.99"
    })
    void holdsForTheSameOrANewerVersion(String left, String right) {
        assertTrue(versionAtLeast.test(left, right));
    }

    @ParameterizedTest
    @CsvSource({
            "2.4.0, 2.4.1",
            "2.3.9, 2.4.1",
            "1.99.99, 2"
    })
    void doesNotHoldForAnOlderVersion(String left, String right) {
        assertFalse(versionAtLeast.test(left, right));
    }

    @Test
    void comparesEachPartAsANumber() {
        // compared as text, "2.10.0" would come before "2.4.1"
        assertTrue(versionAtLeast.test("2.10.0", "2.4.1"));
        assertFalse(versionAtLeast.test("1.9", "1.10"));
    }

    @Test
    void treatsMissingPartsAsZero() {
        assertTrue(versionAtLeast.test("2.4", "2.4.0"));
        assertTrue(versionAtLeast.test("2.4.0", "2.4"));
        assertTrue(versionAtLeast.test("2", "2.0.0"));
        assertFalse(versionAtLeast.test("2.4", "2.4.1"));
    }

    @Test
    void ignoresLeadingZeros() {
        assertTrue(versionAtLeast.test("02.4.1", "2.4.1"));
        assertTrue(versionAtLeast.test("2.4.1", "2.04.001"));
    }

    @Test
    void handlesPartsLargerThanALong() {
        assertTrue(versionAtLeast.test("99999999999999999999.1", "99999999999999999998.9"));
        assertFalse(versionAtLeast.test("99999999999999999998.9", "99999999999999999999.1"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"2.4.1-beta", "v2.4.1", "2..4", "2.4.", ".2.4", "", " 2.4", "2.4 ", "2,4", "-1.0", "abc"})
    void doesNotHoldWhenEitherValueIsNotAVersion(String invalid) {
        assertFalse(versionAtLeast.test(invalid, "1.0"));
        assertFalse(versionAtLeast.test("1.0", invalid));
    }

    @Test
    void usesVersionSymbol() {
        assertEquals(">= version", versionAtLeast.symbol());
    }

}
