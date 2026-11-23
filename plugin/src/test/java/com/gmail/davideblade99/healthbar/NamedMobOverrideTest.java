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
 * Tests {@code show-on-named-mobs: override}: the bar takes the place of a mob's name while it is shown, and HealthBar
 * gives the mob its name back when the bar disappears. HealthBar runs with the settings of {@link #CONFIG}.
 *
 * @since 2.0.8
 */
final class NamedMobOverrideTest {

    /**
     * Config file of this class
     *
     * @since 2.0.8
     */
    private static final String CONFIG = "config.named-mob-override.test.yml";

    /**
     * Name given to the cows of the tests
     *
     * @since 2.0.8
     */
    private static final String COW_NAME = "Bessie";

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
     * Checks that, while the bar is shown in place of a named cow's name, the API still returns the original name, and
     * that the name comes back, visible, when the bar disappears
     *
     * @since 2.0.7
     */
    @Test
    @DisplayName("A named mob gets its name back when the bar disappears")
    void customNameComesBack() {
        final Cow cow = world.spawn(world.getSpawnLocation(), Cow.class);
        cow.setCustomName(COW_NAME);
        cow.setCustomNameVisible(true);

        TestSupport.hitMob(server, player, cow);
        assertEquals(COW_NAME, HealthBarAPI.getMobName(cow), "The original name is lost while the bar is shown");

        server.getScheduler().performTicks(hideDelayTicks);
        assertEquals(COW_NAME, cow.getCustomName(), "The original name did not come back");
        assertTrue(cow.isCustomNameVisible(), "The original name is no longer visible");
    }
}
