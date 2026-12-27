package com.gmail.davideblade99.healthbar.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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
}
