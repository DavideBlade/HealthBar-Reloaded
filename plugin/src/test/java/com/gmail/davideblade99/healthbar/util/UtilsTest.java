package com.gmail.davideblade99.healthbar.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
