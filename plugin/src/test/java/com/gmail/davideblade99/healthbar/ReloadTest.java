package com.gmail.davideblade99.healthbar;

import com.gmail.davideblade99.healthbar.api.HealthBarAPI;
import org.bukkit.entity.Cow;
import org.jetbrains.annotations.NotNull;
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
 * Tests that a mob with a bar gets its own name back when HealthBar reloads its configuration after
 * {@code show-on-named-mobs: append} was changed to {@code show-on-named-mobs: override}, or the other way round.
 * {@code show-on-named-mobs} is the only setting that decides how a bar is removed, so these two changes are the only
 * ones that can give a mob the wrong name on reload.
 *
 * @since 2.0.8
 */
final class ReloadTest {

    /**
     * Config file with {@code show-on-named-mobs: append}
     *
     * @since 2.0.8
     */
    private static final String APPEND_CONFIG = "config.reload-append.test.yml";

    /**
     * Config file with {@code show-on-named-mobs: override}
     *
     * @since 2.0.8
     */
    private static final String OVERRIDE_CONFIG = "config.reload-override.test.yml";

    /**
     * Name given to the cow of the tests
     *
     * @since 2.0.8
     */
    private static final String COW_NAME = "Bessie";

    private ServerMock server;
    private WorldMock world;
    private PlayerMock player;

    /**
     * Starts a server with a world and a player. HealthBar is started by each test, with the config file it needs.
     *
     * @since 2.0.8
     */
    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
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
     * Starts HealthBar with a config file, makes the player hit a cow named {@link #COW_NAME}, replaces config.yml
     * with another config file and reloads HealthBar
     *
     * @param before Config file when the cow is hit
     * @param after  Config file when HealthBar is reloaded
     *
     * @return The cow
     *
     * @since 2.0.8
     */
    @NotNull
    private Cow hitThenReload(@NotNull final String before, @NotNull final String after) {
        final HealthBar plugin = TestSupport.loadWithConfig(server, before);
        final Cow cow = world.spawn(world.getSpawnLocation(), Cow.class);
        cow.setCustomName(COW_NAME);
        cow.setCustomNameVisible(true);

        TestSupport.hitMob(server, player, cow);
        assertTrue(HealthBarAPI.hasBar(cow), "The cow has no bar after being hit");
        assertNotEquals(COW_NAME, cow.getCustomName(), "The bar is not in the custom name");

        TestSupport.replaceConfig(plugin, after);
        plugin.reloadConfigFromDisk();
        return cow;
    }

    /**
     * Checks that, when {@code show-on-named-mobs: append} is changed to {@code show-on-named-mobs: override} and
     * HealthBar reloads, the cow gets its own name back, visible as before the hit, because the bar is removed with the
     * setting it was shown with, not with the new one
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("The name comes back when append is changed to override and the config is reloaded")
    void appendToOverride() {
        final Cow cow = hitThenReload(APPEND_CONFIG, OVERRIDE_CONFIG);

        assertEquals(COW_NAME, cow.getCustomName(), "The original name did not come back");
        assertTrue(cow.isCustomNameVisible(), "The original name is no longer visible");
        assertFalse(HealthBarAPI.hasBar(cow), "The cow still has a bar");
    }

    /**
     * Checks that, when {@code show-on-named-mobs: override} is changed to {@code show-on-named-mobs: append} and
     * HealthBar reloads, the cow gets its own name back, visible as before the hit, because the bar is removed with the
     * setting it was shown with, not with the new one
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("The name comes back when override is changed to append and the config is reloaded")
    void overrideToAppend() {
        final Cow cow = hitThenReload(OVERRIDE_CONFIG, APPEND_CONFIG);

        assertEquals(COW_NAME, cow.getCustomName(), "The original name did not come back");
        assertTrue(cow.isCustomNameVisible(), "The original name is no longer visible");
        assertFalse(HealthBarAPI.hasBar(cow), "The cow still has a bar");
    }
}
