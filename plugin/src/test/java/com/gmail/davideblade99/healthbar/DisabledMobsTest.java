package com.gmail.davideblade99.healthbar;

import com.gmail.davideblade99.healthbar.api.HealthBarAPI;
import org.bukkit.entity.Cow;
import org.bukkit.entity.Zombie;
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
 * Tests {@code disabled-types} and {@code disabled-worlds}: a mob of a disabled type, or in a disabled world, gets no
 * bar when a player hits it. Each test also hits a cow in the world "world", which are not disabled, so that a missing
 * bar can only come from these settings. HealthBar runs with the settings of {@link #CONFIG}.
 *
 * @since 2.0.8
 */
final class DisabledMobsTest {

    /**
     * Config file of this class
     *
     * @since 2.0.8
     */
    private static final String CONFIG = "config.disabled-mobs.test.yml";

    private ServerMock server;
    private WorldMock world;
    private PlayerMock player;

    /**
     * Starts a server with HealthBar, a world where mob bars are enabled and a player
     *
     * @since 2.0.8
     */
    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        TestSupport.loadWithConfig(server, CONFIG);
        world = server.addSimpleWorld("world");
        player = server.addPlayer();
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
     * Makes the player hit a cow in the world "world" and checks that it gets a bar
     *
     * @since 2.0.8
     */
    private void assertEnabledCowGetsBar() {
        final Cow cow = world.spawn(world.getSpawnLocation(), Cow.class);
        TestSupport.hitMob(server, player, cow);
        assertTrue(HealthBarAPI.hasBar(cow), "A cow in the world \"world\" got no bar: mob bars are not working");
    }

    /**
     * Checks that a zombie hit by the player gets no bar, because zombies are in {@code disabled-types}
     *
     * @since 2.0.7
     */
    @Test
    @DisplayName("No bar on the mob types disabled in the configuration")
    void noBarOnDisabledTypes() {
        assertEnabledCowGetsBar();
        final Zombie zombie = world.spawn(world.getSpawnLocation(), Zombie.class);

        TestSupport.hitMob(server, player, zombie);

        assertFalse(HealthBarAPI.hasBar(zombie), "Zombies are in disabled-types but got a bar");
    }

    /**
     * Checks that a cow hit by the player in world_nether gets no bar, because that world is in
     * {@code disabled-worlds}
     *
     * @since 2.0.7
     */
    @Test
    @DisplayName("No bar in the worlds disabled in the configuration")
    void noBarInDisabledWorlds() {
        assertEnabledCowGetsBar();
        final WorldMock nether = server.addSimpleWorld("world_nether");
        final Cow cow = nether.spawn(nether.getSpawnLocation(), Cow.class);

        TestSupport.hitMob(server, player, cow);

        assertFalse(HealthBarAPI.hasBar(cow), "world_nether is in disabled-worlds but the cow got a bar");
    }
}
