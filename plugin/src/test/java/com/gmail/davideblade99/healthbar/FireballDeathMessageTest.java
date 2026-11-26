package com.gmail.davideblade99.healthbar;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Ghast;
import org.bukkit.entity.LargeFireball;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import org.mockbukkit.mockbukkit.world.WorldMock;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests the death message that HealthBar writes for a player killed by a fireball. The player dies from a fireball
 * that a mob shot, as the server reports it in a {@link PlayerDeathEvent}. HealthBar runs with the settings of
 * {@link #CONFIG}.
 *
 * @since 2.0.9
 */
final class FireballDeathMessageTest {

    /**
     * Config file of this class
     *
     * @since 2.0.9
     */
    private static final String CONFIG = "config.fireball-death-message.test.yml";

    /**
     * Server of the test, with HealthBar enabled
     *
     * @since 2.0.9
     */
    private ServerMock server;

    /**
     * World of the test, where the ghast and its fireball are spawned
     *
     * @since 2.0.9
     */
    private WorldMock world;

    /**
     * Player of the test, killed by the fireball
     *
     * @since 2.0.9
     */
    private PlayerMock victim;

    /**
     * Starts a server with HealthBar, a world and the player who will die
     *
     * @since 2.0.9
     */
    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        TestSupport.loadWithConfig(server, CONFIG);
        world = server.addSimpleWorld("world");
        victim = server.addPlayer();
    }

    /**
     * Stops the server and removes HealthBar's API implementation, so that the next test starts from scratch
     *
     * @since 2.0.9
     */
    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
        TestSupport.resetBackendAPI();
    }

    /**
     * Checks that the message of a player killed by a fireball of a ghast has a space between the name of the player
     * and the words "was fireballed by"
     *
     * @since 2.0.9
     */
    @Test
    @DisplayName("The message of a player killed by a mob's fireball separates the player's name from the text")
    void spaceAfterThePlayerName() {
        final Ghast ghast = world.spawn(world.getSpawnLocation(), Ghast.class);
        final LargeFireball fireball = world.spawn(world.getSpawnLocation(), LargeFireball.class);
        fireball.setShooter(ghast);
        final String expectedMessage = victim.getName() + " was fireballed by Ghast";

        victim.simulateDamage(1, fireball); // Sets the last damage cause, which HealthBar reads
        final PlayerDeathEvent event = new PlayerDeathEvent(victim,
                DamageSource.builder(DamageType.FIREBALL).withCausingEntity(ghast).withDirectEntity(fireball).build(),
                List.of(), 0, Component.text(expectedMessage), true);
        server.getPluginManager().callEvent(event);

        assertEquals(expectedMessage, PlainTextComponentSerializer.plainText().serialize(event.deathMessage()),
                "The death message is not the expected one");
    }
}
