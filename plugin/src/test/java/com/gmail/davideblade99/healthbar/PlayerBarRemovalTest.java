package com.gmail.davideblade99.healthbar;

import com.gmail.davideblade99.healthbar.api.HealthBarAPI;
import com.gmail.davideblade99.healthbar.manager.PlayerBarManager;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests that HealthBar treats as player bars only the {@link Team}s of the main {@link Scoreboard} that it created,
 * while it leaves alone the teams of other plugins. HealthBar runs with the settings of {@link #CONFIG}.
 *
 * @since 2.0.8
 */
final class PlayerBarRemovalTest {

    /**
     * Config file of this class
     *
     * @since 2.0.8
     */
    private static final String CONFIG = "config.player-bar-removal.test.yml";

    /**
     * Name of a {@link Team} of another plugin that begins with {@value PlayerBarManager#PLAYER_BAR_PREFIX}
     *
     * @since 2.0.8
     */
    private static final String ADMIN_NAME = PlayerBarManager.PLAYER_BAR_PREFIX + "Admin";

    /**
     * Names of {@link Team}s of other plugins: {@link #ADMIN_NAME}, and one with
     * {@value PlayerBarManager#PLAYER_BAR_PREFIX} in the middle
     *
     * @since 2.0.8
     */
    private static final String[] OTHER_PLUGIN_NAMES = {
            ADMIN_NAME, "north" + PlayerBarManager.PLAYER_BAR_PREFIX + "idge"};

    /**
     * Player bars that HealthBar creates only while the server is running: the one given to a player whose bar is
     * hidden, and the one of the text mode for 12 health out of 20
     *
     * @since 2.0.8
     */
    private static final String[] RUNTIME_PLAYER_BARS = {
            PlayerBarManager.PLAYER_BAR_PREFIX + "0", PlayerBarManager.PLAYER_BAR_PREFIX + "12-20"};

    /**
     * Health of a full player bar, in tenths
     *
     * @since 2.0.8
     */
    private static final int FULL_BAR_TENTHS = 10;

    private ServerMock server;
    private HealthBar plugin;
    private Scoreboard scoreboard;

    /**
     * Starts a server with HealthBar and registers on the main {@link Scoreboard} the {@link Team}s of other plugins
     * and the {@link #RUNTIME_PLAYER_BARS}
     *
     * @since 2.0.8
     */
    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = TestSupport.loadWithConfig(server, CONFIG);
        scoreboard = server.getScoreboardManager().getMainScoreboard();

        for (final String name : OTHER_PLUGIN_NAMES)
            scoreboard.registerNewTeam(name);
        for (final String name : RUNTIME_PLAYER_BARS)
            scoreboard.registerNewTeam(name);

        for (int tenths = 1; tenths <= FULL_BAR_TENTHS; tenths++)
            assertNotNull(scoreboard.getTeam(PlayerBarManager.PLAYER_BAR_PREFIX + tenths),
                    "HealthBar did not create the player bar of " + tenths + " tenths of health");
    }

    /**
     * Stops the server and removes HealthBar's API implementation, so that the next test starts from scratch
     *
     * @since 2.0.8
     */
    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
        TestSupport.resetBackendAPI();
    }

    /**
     * Checks that the {@link Team}s of other plugins are still on the main {@link Scoreboard}
     *
     * @since 2.0.8
     */
    private void assertOtherPluginsKept() {
        for (final String name : OTHER_PLUGIN_NAMES)
            assertNotNull(scoreboard.getTeam(name), "The team " + name + " of another plugin was removed");
    }

    /**
     * Checks that a player bar of HealthBar is not on the main {@link Scoreboard}
     *
     * @param name Name of the player bar
     *
     * @since 2.0.8
     */
    private void assertRemoved(@NotNull final String name) {
        assertNull(scoreboard.getTeam(name), "The player bar " + name + " was not removed");
    }

    /**
     * Checks that, when HealthBar reloads, its player bars are removed and created again, and the {@link Team}s of
     * other plugins are left untouched
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("Reloading does not remove the teams of other plugins")
    void reloadKeepsOtherPlugins() {
        plugin.reloadConfigFromDisk();

        assertOtherPluginsKept();
        for (final String name : RUNTIME_PLAYER_BARS)
            assertRemoved(name);
        for (int tenths = 1; tenths <= FULL_BAR_TENTHS; tenths++)
            assertNotNull(scoreboard.getTeam(PlayerBarManager.PLAYER_BAR_PREFIX + tenths),
                    "The player bar of " + tenths + " tenths of health was not created again");
    }

    /**
     * Checks that, when HealthBar is disabled, it removes all its player bars and leaves the {@link Team}s of other
     * plugins
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("Disabling does not remove the teams of other plugins")
    void disableKeepsOtherPlugins() {
        server.getPluginManager().disablePlugin(plugin);

        assertOtherPluginsKept();
        for (final String name : RUNTIME_PLAYER_BARS)
            assertRemoved(name);
        for (int tenths = 1; tenths <= FULL_BAR_TENTHS; tenths++)
            assertRemoved(PlayerBarManager.PLAYER_BAR_PREFIX + tenths);
    }

    /**
     * Checks that a player in a {@link Team} of another plugin, {@link #ADMIN_NAME}, does not count as having a bar
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("A player in a team of another plugin has no bar")
    void otherPluginDoesNotGiveABar() {
        final PlayerMock player = server.addPlayer();
        scoreboard.getTeam(ADMIN_NAME).addEntry(player.getName());

        assertFalse(HealthBarAPI.hasBar(player),
                "The team " + ADMIN_NAME + " of another plugin counts as a player bar");
    }
}
