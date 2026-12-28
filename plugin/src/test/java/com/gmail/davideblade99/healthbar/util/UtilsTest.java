package com.gmail.davideblade99.healthbar.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static com.gmail.davideblade99.healthbar.TestSupport.PAPER_VERSION_SUFFIX;
import static com.gmail.davideblade99.healthbar.TestSupport.SPIGOT_VERSION_SUFFIX;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Tests the methods of {@link Utils} that transform text
 *
 * @since 2.0.7
 */
final class UtilsTest {

    /**
     * Checks that {@link Utils#capitalize} upper-cases the first character and leaves the rest of the string unchanged
     *
     * @since 2.0.7
     */
    @Test
    @DisplayName("capitalize() upper-cases only the first character")
    void capitalize() {
        assertEquals("Iron_golem", Utils.capitalize("iron_golem"));
        assertEquals("Cow", Utils.capitalize("cow"));
        assertEquals("X", Utils.capitalize("x"));
        assertEquals("", Utils.capitalize(""));
    }

    /**
     * Checks that {@link Utils#capitalizeFully} upper-cases the first character of every word and lower-cases the
     * rest, leaving the spaces unchanged
     *
     * @since 2.0.7
     */
    @Test
    @DisplayName("capitalizeFully() upper-cases the first character of every word and lower-cases the others")
    void capitalizeFully() {
        assertEquals("Iron Golem", Utils.capitalizeFully("IRON GOLEM"));
        assertEquals("Mushroom Cow", Utils.capitalizeFully("MUSHROOM COW"));
        assertEquals("Cow", Utils.capitalizeFully("COW"));
        assertEquals("Elder  Guardian", Utils.capitalizeFully("ELDER  GUARDIAN"));
        assertEquals("", Utils.capitalizeFully(""));
    }

    /**
     * Checks that {@link Utils#replaceSymbols} replaces every {@code [x]} with a full block ({@code █}) and every
     * {@code [/]} with a half block ({@code ▌})
     *
     * @since 2.0.9
     */
    @Test
    @DisplayName("replaceSymbols() turns [x] into a full block and [/] into a half block")
    void replaceSymbolsBlocks() {
        final String fullBlock = "\u2588";
        final String halfBlock = "\u258C";

        assertEquals(fullBlock, Utils.replaceSymbols("[x]"));
        assertEquals(halfBlock, Utils.replaceSymbols("[/]"));
        assertEquals(fullBlock + fullBlock + halfBlock, Utils.replaceSymbols("[x][x][/]"));
    }

    /**
     * Checks that {@link Utils#parseVersion} returns the numbers between the dots from the left, ignores everything
     * from the first space, {@code -}, {@code _} or dot followed by a letter, and returns {@code null} when the rest is
     * not made of numbers separated by dots
     *
     * @since 2.0.10
     */
    @Test
    @DisplayName("parseVersion() returns the numbers between the dots, or null if something else is there")
    void parseVersion() {
        assertArrayEquals(new int[]{26, 4, 1}, Utils.parseVersion("26.4.1"));
        assertArrayEquals(new int[]{26, 2}, Utils.parseVersion("26.2"));
        assertArrayEquals(new int[]{1, 21, 11}, Utils.parseVersion("1.21.11" + SPIGOT_VERSION_SUFFIX));
        assertArrayEquals(new int[]{2, 0, 10}, Utils.parseVersion("2.0.10 beta"));
        assertArrayEquals(new int[]{2, 0}, Utils.parseVersion("2.0_dev"));
        assertArrayEquals(new int[]{26, 4, 1}, Utils.parseVersion("26.4.1" + PAPER_VERSION_SUFFIX));
        assertArrayEquals(new int[]{1}, Utils.parseVersion("1.x"));
        assertNull(Utils.parseVersion("x.1"));
        assertNull(Utils.parseVersion("1.2x"));
        assertNull(Utils.parseVersion("1..2"));
        assertNull(Utils.parseVersion(""));
    }

    /**
     * Checks that {@link Utils#formatHealth} keeps the existing round-up integer behavior when {@code decimalPlaces <= 0}
     */
    @Test
    @DisplayName("formatHealth() rounds up to integers when decimalPlaces is 0 or negative")
    void formatHealthIntegerMode() {
        assertEquals("20", Utils.formatHealth(20.0, 0));
        assertEquals("21", Utils.formatHealth(20.4, 0));
        assertEquals("15", Utils.formatHealth(14.2, 0));
        assertEquals("1", Utils.formatHealth(0.04, 0));
        assertEquals("0", Utils.formatHealth(0.0, 0));
        assertEquals("0", Utils.formatHealth(-3.5, 0));
        assertEquals("21", Utils.formatHealth(20.4, -2));
    }

    /**
     * Checks that {@link Utils#formatHealth} formats decimals with half-up rounding, guards tiny positive health from
     * displaying zero, handles non-positive/non-finite values, and always uses a dot regardless of the default locale
     */
    @Test
    @DisplayName("formatHealth() formats decimals with half-up rounding, tiny-positive guard, and dot separator")
    void formatHealthDecimalMode() {
        assertEquals("20.4", Utils.formatHealth(20.4, 1));
        assertEquals("14.2", Utils.formatHealth(20.4 - 6.2, 1));
        assertEquals("20.0", Utils.formatHealth(20.0, 1));
        assertEquals("14.3", Utils.formatHealth(14.25, 1));
        assertEquals("14.2", Utils.formatHealth(14.24, 1));
        assertEquals("14.26", Utils.formatHealth(14.255, 2));
        assertEquals("12345.7", Utils.formatHealth(12345.67, 1));

        // Living entity guard: positive health never displays as 0.0 / 0.00
        assertEquals("0.1", Utils.formatHealth(0.04, 1));
        assertEquals("0.1", Utils.formatHealth(Double.MIN_VALUE, 1));
        assertEquals("0.01", Utils.formatHealth(0.004, 2));

        // Zero, negative, and non-finite values
        assertEquals("0.0", Utils.formatHealth(0.0, 1));
        assertEquals("0.0", Utils.formatHealth(-0.0, 1));
        assertEquals("0.0", Utils.formatHealth(-2.7, 1));
        assertEquals("0.00", Utils.formatHealth(0.0, 2));
        assertEquals("0.0", Utils.formatHealth(Double.NaN, 1));
        assertEquals("0.0", Utils.formatHealth(Double.POSITIVE_INFINITY, 1));

        // Locale independence (Italy uses ',' as decimal separator)
        final Locale originalLocale = Locale.getDefault();
        try {
            Locale.setDefault(Locale.ITALY);
            assertEquals("20.4", Utils.formatHealth(20.4, 1));
            assertEquals("0.1", Utils.formatHealth(0.04, 1));
            assertEquals("0.0", Utils.formatHealth(0.0, 1));
        } finally {
            Locale.setDefault(originalLocale);
        }
    }
}
