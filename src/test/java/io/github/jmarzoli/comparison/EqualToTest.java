package io.github.jmarzoli.comparison;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EqualToTest {

    private final EqualTo equalTo = new EqualTo();

    @Test
    void matchesSameText() {
        assertTrue(equalTo.test("Lombardy-Plant-A", "Lombardy-Plant-A"));
    }

    @ParameterizedTest
    @CsvSource({
            "true, TRUE",
            "TRUE, true",
            "Lombardy-Plant-A, lombardy-plant-a",
            "LoMbArDy-PlAnT-a, Lombardy-Plant-A"
    })
    void ignoresCase(String left, String right) {
        assertTrue(equalTo.test(left, right));
    }

    @Test
    void ignoresCaseRegardlessOfTheDefaultLocale() {
        Locale original = Locale.getDefault();
        try {
            // in Turkish, "TITLE".toLowerCase() turns the I into a dotless i,
            // so a comparison based on toLowerCase() would fail here
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertTrue(equalTo.test("TITLE", "title"));
        } finally {
            Locale.setDefault(original);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "Lombardy-Plant-A, Lombardy-Plant-B",
            "true, false",
            "true, ''"
    })
    void doesNotMatchDifferentText(String left, String right) {
        assertFalse(equalTo.test(left, right));
    }

    @ParameterizedTest
    @CsvSource({
            "'true ', true",
            "' true', true"
    })
    void doesNotIgnoreSurroundingWhitespace(String left, String right) {
        assertFalse(equalTo.test(left, right));
    }

    @Test
    void matchesTwoEmptyStrings() {
        assertTrue(equalTo.test("", ""));
    }

    @Test
    void usesEqualsSignAsSymbol() {
        assertEquals("=", equalTo.symbol());
    }

}
