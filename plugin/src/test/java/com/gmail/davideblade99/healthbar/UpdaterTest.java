package com.gmail.davideblade99.healthbar;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests {@link Updater#isNewer(String, String)} with versions written as text, without contacting SpigotMC
 *
 * @since 2.0.8
 */
final class UpdaterTest {

    /**
     * Version of the plugin
     *
     * @since 2.0.8
     */
    private static final String PLUGIN_VERSION = "2.0.7";

    /**
     * Checks that {@code found} is newer than {@code plugin}
     *
     * @param found  Version to compare with the one of the plugin
     * @param plugin Version of the plugin
     *
     * @since 2.0.8
     */
    private static void assertNewer(@NotNull final String found, @NotNull final String plugin) {
        assertTrue(Updater.isNewer(found, plugin), "\"" + found + "\" is not an update for \"" + plugin + "\"");
    }

    /**
     * Checks that {@code found} is not newer than {@code plugin}
     *
     * @param found  Text to compare with the version of the plugin
     * @param plugin Version of the plugin
     *
     * @since 2.0.8
     */
    private static void assertNotNewer(@Nullable final String found, @NotNull final String plugin) {
        assertFalse(Updater.isNewer(found, plugin), "\"" + found + "\" is an update for \"" + plugin + "\"");
    }

    /**
     * Checks that the parts of the versions are compared as numbers, not as text
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("A version with a bigger number is newer")
    void numbersAreCompared() {
        assertNewer("2.0.10", "2.0.9");
        assertNewer("2.1", "2.0.9");
        assertNewer("3.0.0", "2.9.9");
        assertNewer("2.0.8", "2.0.7");
    }

    /**
     * Checks that an older version, and the same version, are not an update
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("An older or equal version is not newer")
    void olderOrEqualIsNotNewer() {
        assertNotNewer("2.0.9", "2.0.10");
        assertNotNewer("2.0.6", "2.0.7");
        assertNotNewer("2.0.7", "2.0.7");
    }

    /**
     * Checks that a part that is missing counts as 0
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("Missing parts count as zero")
    void missingPartsAreZero() {
        assertNewer("2.0.7", "2.0.6.3");
        assertNotNewer("2.0.6.3", "2.0.7");
        assertNotNewer("2.0", "2.0.0");
        assertNotNewer("2.0.0", "2.0");
        assertNewer("2.0.0.1", "2.0");
    }

    /**
     * Checks that the text from the first space, {@code -} or {@code _} of a version, such as {@code beta}, is not
     * compared
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("A suffix after a space, - or _ is not compared")
    void suffixIsNotCompared() {
        assertNotNewer("2.0.7", "2.0.7 beta");
        assertNotNewer("2.0.7 beta", "2.0.7");
        assertNewer("2.0.8", "2.0.7 beta");
        assertNotNewer("2.0.7", "2.0.7-beta");
        assertNotNewer("2.0.7-beta", "2.0.7");
        assertNewer("2.1", "2.0.7-beta");
        assertNotNewer("2.0.7", "2.0.7_beta");
        assertNewer("2.1_beta", "2.0.7");
    }

    /**
     * Checks that a text that is not a version is not newer than the version of the plugin
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("An answer that is not a version is not newer")
    void unusableAnswerIsNotNewer() {
        assertNotNewer(null, PLUGIN_VERSION);
        assertNotNewer("", PLUGIN_VERSION);
        assertNotNewer("  ", PLUGIN_VERSION);
        assertNotNewer("Not found", PLUGIN_VERSION);
        assertNotNewer("<html>", PLUGIN_VERSION);
        assertNotNewer("2..7", PLUGIN_VERSION);
        assertNotNewer("99999999999.0", PLUGIN_VERSION);
    }

    /**
     * Checks that there is no update when the version of the plugin is not made of numbers
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("A plugin version that is not a version never has an update")
    void unusablePluginVersionIsNotNewer() {
        assertNotNewer(PLUGIN_VERSION, "dev");
        assertNotNewer(PLUGIN_VERSION, "");
    }
}
