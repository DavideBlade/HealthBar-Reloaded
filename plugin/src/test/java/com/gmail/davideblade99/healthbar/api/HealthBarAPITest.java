package com.gmail.davideblade99.healthbar.api;

import com.gmail.davideblade99.healthbar.TestSupport;
import org.bukkit.entity.Cow;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import org.mockbukkit.mockbukkit.world.WorldMock;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the methods of {@link HealthBarAPI} that other plugins call on a mob, before and while the mob shows a bar.
 * Each test calls them on a cow that a player hits. HealthBar runs with the settings of {@link #CONFIG}.
 *
 * @since 2.0.3
 */
final class HealthBarAPITest {

    /**
     * Config file of this class
     *
     * @since 2.0.8
     */
    private static final String CONFIG = "config.health-bar-api.test.yml";

    /**
     * Name given to the cow in the tests of a named mob
     *
     * @since 2.0.8
     */
    private static final String COW_NAME = "Bessie";

    private ServerMock server;
    private PlayerMock player;
    private Cow cow;

    /**
     * Starts a server with HealthBar and a player, and spawns a cow
     *
     * @since 2.0.3
     */
    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        TestSupport.loadWithConfig(server, CONFIG);
        final WorldMock world = server.addSimpleWorld("world");
        player = server.addPlayer();
        cow = world.spawn(world.getSpawnLocation(), Cow.class);
    }

    /**
     * Stops the server and removes HealthBar's API implementation, so that the next test starts from scratch
     *
     * @since 2.0.7
     */
    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
        TestSupport.resetBackendAPI();
    }

    /**
     * Checks that {@link HealthBarAPI#hasBar} returns false before the player hits the cow and true after
     *
     * @since 2.0.3
     */
    @Test
    @DisplayName("hasBar() tells whether a mob shows a bar")
    void hasBar() {
        assertFalse(HealthBarAPI.hasBar(cow), "The cow has a bar before being hit");

        TestSupport.hitMob(server, player, cow);

        assertTrue(HealthBarAPI.hasBar(cow), "The cow has no bar after being hit");
    }

    /**
     * Checks that {@link HealthBarAPI#mobHideBar} removes the bar of a cow hit by the player
     *
     * @since 2.0.3
     */
    @Test
    @DisplayName("mobHideBar() removes the bar of a mob")
    @SuppressWarnings("removal")
    void mobHideBar() {
        TestSupport.hitMob(server, player, cow);
        assertTrue(HealthBarAPI.hasBar(cow), "The cow has no bar after being hit");

        HealthBarAPI.mobHideBar(cow);

        assertFalse(HealthBarAPI.hasBar(cow), "The cow still has the bar");
    }

    /**
     * Checks that {@link HealthBarAPI#mobRemoveBar} removes the bar of a cow hit by the player
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("mobRemoveBar() removes the bar of a mob")
    void mobRemoveBar() {
        TestSupport.hitMob(server, player, cow);
        assertTrue(HealthBarAPI.hasBar(cow), "The cow has no bar after being hit");

        HealthBarAPI.mobRemoveBar(cow);

        assertFalse(HealthBarAPI.hasBar(cow), "The cow still has the bar");
    }

    /**
     * Checks that {@link HealthBarAPI#getMobName} returns no name for a cow without one, and the name of a named cow
     * both before the player hits it and while the bar is shown in place of the name
     *
     * @since 2.0.3
     */
    @Test
    @DisplayName("getMobName() returns the mob's own name, also while the bar is shown")
    void getMobName() {
        assertNull(HealthBarAPI.getMobName(cow), "The cow without a name has one");

        cow.setCustomName(COW_NAME);
        assertEquals(COW_NAME, HealthBarAPI.getMobName(cow), "The name of the cow is not returned");

        TestSupport.hitMob(server, player, cow);
        assertTrue(HealthBarAPI.hasBar(cow), "The cow has no bar after being hit");
        assertEquals(COW_NAME, HealthBarAPI.getMobName(cow), "The name of the cow is lost while the bar is shown");
    }
}
