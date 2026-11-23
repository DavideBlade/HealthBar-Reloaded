package com.gmail.davideblade99.healthbar;

import com.gmail.davideblade99.healthbar.api.HealthBarAPI;
import org.bukkit.NamespacedKey;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Cow;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.persistence.PersistentDataType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import org.mockbukkit.mockbukkit.world.WorldMock;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests {@code show-condition: on-damage-or-look}: after the hide delay the bar stays set as the name of a mob, which
 * the client shows when a player looks at it, and HealthBar replaces it with the original name whenever it removes the
 * bar for good. Each test hits a named cow and then checks the cow's name. HealthBar runs with the settings of
 * {@link #CONFIG}.
 *
 * @since 2.0.8
 */
final class ShowOnDamageOrLookTest {

    /**
     * Config file of this class
     *
     * @since 2.0.8
     */
    private static final String CONFIG = "config.show-on-damage-or-look.test.yml";

    /**
     * Name given to the cow of the tests
     *
     * @since 2.0.8
     */
    private static final String COW_NAME = "Bessie";

    private ServerMock server;
    private HealthBar plugin;
    private PlayerMock player;
    private Cow cow;

    /**
     * {@code mob-bars.hide-delay-seconds} of {@link #CONFIG}, in ticks
     *
     * @since 2.0.8
     */
    private int hideDelayTicks;

    /**
     * Starts a server with HealthBar and a player, spawns a cow with the visible name {@link #COW_NAME} and makes the
     * player hit it
     *
     * @since 2.0.8
     */
    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = TestSupport.loadWithConfig(server, CONFIG);
        hideDelayTicks = TestSupport.mobBarHideDelayTicks(CONFIG);
        final WorldMock world = server.addSimpleWorld("world");
        player = server.addPlayer();

        // The name is set before the spawn event, which is where HealthBar sets the bar in this mode
        cow = world.spawn(world.getSpawnLocation(), Cow.class, spawned -> {
            spawned.setCustomName(COW_NAME);
            spawned.setCustomNameVisible(true);
        });
        TestSupport.hitMob(server, player, cow);

        assertTrue(HealthBarAPI.hasBar(cow), "The cow has no bar after being hit");
        assertNotEquals(COW_NAME, cow.getCustomName(), "The bar is not the custom name");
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
     * Checks that once the hide delay has passed the bar is still the cow's name, which the client shows when a player
     * looks at the cow, but the name is no longer visible all the time
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("After the hide delay the bar stays set but the name is hidden")
    void barStaysSetAfterDelay() {
        final String bar = cow.getCustomName();

        server.getScheduler().performTicks(hideDelayTicks);

        assertEquals(bar, cow.getCustomName(), "The bar is no longer the custom name");
        assertFalse(cow.isCustomNameVisible(), "The name is still visible after the hide delay");
        assertTrue(HealthBarAPI.hasBar(cow), "The bar was removed after the hide delay");
        assertEquals(COW_NAME, HealthBarAPI.getMobName(cow), "The original name is lost");
    }

    /**
     * Checks that the cow gets its own name back, visible as before the hit, when its chunk is unloaded, because the
     * cow is saved to disk with that name and HealthBar does not remember the bar after that
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("The name comes back when the chunk is unloaded")
    void nameComesBackOnChunkUnload() {
        server.getPluginManager().callEvent(new ChunkUnloadEvent(cow.getChunk()));

        assertEquals(COW_NAME, cow.getCustomName(), "The original name did not come back");
        assertTrue(cow.isCustomNameVisible(), "The original name is no longer visible");
        assertFalse(HealthBarAPI.hasBar(cow), "The cow still has a bar");
    }

    /**
     * Checks that the cow gets its own name back, visible as before the hit, and is no longer marked as having a bar
     * when HealthBar is disabled
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("The name comes back when the plugin is disabled")
    void nameComesBackOnDisable() {
        final NamespacedKey marker = plugin.getNamespace(); // Null once the plugin is disabled

        server.getPluginManager().disablePlugin(plugin);

        assertEquals(COW_NAME, cow.getCustomName(), "The original name did not come back");
        assertTrue(cow.isCustomNameVisible(), "The original name is no longer visible");
        assertFalse(cow.getPersistentDataContainer().has(marker, PersistentDataType.BYTE),
                "The cow is still marked as having a bar");
    }

    /**
     * Checks that the other plugins that read the cow's name when it dies find its own name, not the bar
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("The name is the original one when the death event is processed by other plugins")
    void nameIsOriginalOnDeath() {
        final ArrayList<String> namesSeenByOthers = new ArrayList<>();
        server.getPluginManager().registerEvents(new Listener() {
            /**
             * Records the name that a plugin reading it at the end of the event would find
             *
             * @param event Event triggered when a mob dies
             *
             * @since 2.0.8
             */
            @EventHandler(priority = EventPriority.MONITOR)
            public void onEntityDeath(final EntityDeathEvent event) {
                namesSeenByOthers.add(event.getEntity().getCustomName());
            }
        }, plugin);

        final DamageSource source = DamageSource.builder(DamageType.PLAYER_ATTACK).withCausingEntity(player)
                .withDirectEntity(player).build();
        server.getPluginManager().callEvent(new EntityDeathEvent(cow, source, new ArrayList<>()));

        assertEquals(1, namesSeenByOthers.size(), "The death event was not processed by the other listener");
        assertEquals(COW_NAME, namesSeenByOthers.get(0), "The other plugins did not find the original name");
        assertFalse(HealthBarAPI.hasBar(cow), "The cow still has a bar");
    }
}
