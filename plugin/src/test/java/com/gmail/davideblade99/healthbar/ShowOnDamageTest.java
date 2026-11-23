package com.gmail.davideblade99.healthbar;

import com.gmail.davideblade99.healthbar.api.HealthBarAPI;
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
 * Tests {@code show-condition: on-damage}: a mob gets a visible bar when a player hits it and loses it once the hide
 * delay has passed. HealthBar runs with the settings of {@link #CONFIG}.
 *
 * @since 2.0.8
 */
final class ShowOnDamageTest {

    /**
     * Config file of this class
     *
     * @since 2.0.8
     */
    private static final String CONFIG = "config.show-on-damage.test.yml";

    private ServerMock server;
    private WorldMock world;
    private PlayerMock player;

    /**
     * {@code mob-bars.hide-delay-seconds} of {@link #CONFIG}, in ticks
     *
     * @since 2.0.8
     */
    private int hideDelayTicks;

    /**
     * Starts a server with HealthBar, a world and a player
     *
     * @since 2.0.8
     */
    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        TestSupport.loadWithConfig(server, CONFIG);
        hideDelayTicks = TestSupport.mobBarHideDelayTicks(CONFIG);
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
     * Checks that a cow has no bar until the player hits it, and then has a visible bar as its name
     *
     * @since 2.0.7
     */
    @Test
    @DisplayName("A mob hit by a player shows a visible bar")
    void barAppearsOnHit() {
        final Cow cow = world.spawn(world.getSpawnLocation(), Cow.class);
        assertFalse(HealthBarAPI.hasBar(cow), "The cow has a bar before being hit");

        TestSupport.hitMob(server, player, cow);

        assertTrue(HealthBarAPI.hasBar(cow), "The cow has no bar after being hit");
        assertNotNull(cow.getCustomName(), "The bar is not in the custom name");
        assertTrue(cow.isCustomNameVisible(), "The bar is not visible");
    }

    /**
     * Checks that the bar of a cow hit by the player disappears once {@code hide-delay-seconds} have passed, and that
     * the cow's name is no longer visible
     *
     * @since 2.0.7
     */
    @Test
    @DisplayName("The bar disappears after the hide delay")
    void barDisappearsAfterDelay() {
        final Cow cow = world.spawn(world.getSpawnLocation(), Cow.class);
        TestSupport.hitMob(server, player, cow);

        server.getScheduler().performTicks(hideDelayTicks);

        assertFalse(HealthBarAPI.hasBar(cow), "The bar is still there after the hide delay");
        assertFalse(cow.isCustomNameVisible(), "The name is still visible after the hide delay");
    }
}
