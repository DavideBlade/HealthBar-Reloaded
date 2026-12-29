package com.gmail.davideblade99.healthbar;

import com.gmail.davideblade99.healthbar.util.AttributeUtil;
import org.bukkit.entity.Skeleton;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.LivingEntityMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import org.mockbukkit.mockbukkit.world.WorldMock;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests {@code mob-bars.decimal-places} in default text mode, custom text mode, and backward-compatible integer mode.
 */
final class MobDecimalHealthTest {

    private static final String DECIMAL_DEFAULT_TEXT_CONFIG = "config.mob-decimal-default-text.test.yml";
    private static final String DECIMAL_CUSTOM_TEXT_CONFIG = "config.mob-decimal-custom-text.test.yml";
    private static final String INTEGER_DEFAULT_TEXT_CONFIG = "config.mob-integer-default-text.test.yml";

    private ServerMock server;
    private WorldMock world;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        world = server.addSimpleWorld("world");
        player = server.addPlayer();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
        TestSupport.resetBackendAPI();
    }

    private Skeleton spawnSkeletonWithHealth(final double maxHealth) {
        final Skeleton skeleton = world.spawn(world.getSpawnLocation(), Skeleton.class);
        Objects.requireNonNull(skeleton.getAttribute(AttributeUtil.MAX_HEALTH)).setBaseValue(maxHealth);
        skeleton.setHealth(maxHealth);
        return skeleton;
    }

    private void damageMob(final Skeleton skeleton, final double damage) {
        ((LivingEntityMock) skeleton).simulateDamage(damage, player);
        server.getScheduler().performOneTick();
    }

    @Test
    @DisplayName("Default text mode formats mob health with configured decimal places")
    void defaultTextModeFormatsDecimalHealth() {
        TestSupport.loadWithConfig(server, DECIMAL_DEFAULT_TEXT_CONFIG);
        final Skeleton skeleton = spawnSkeletonWithHealth(20.4);

        damageMob(skeleton, 6.2);
        assertEquals("Skeleton 14.2§c❤", skeleton.getCustomName());
    }

    @Test
    @DisplayName("Default text mode keeps tiny positive mob health above zero")
    void defaultTextModeGuardsTinyPositiveHealth() {
        TestSupport.loadWithConfig(server, DECIMAL_DEFAULT_TEXT_CONFIG);
        final Skeleton skeleton = spawnSkeletonWithHealth(20.0);

        damageMob(skeleton, 19.96);
        assertEquals("Skeleton 0.1§c❤", skeleton.getCustomName());
    }

    @Test
    @DisplayName("Custom text mode formats {health} and {max} with configured decimal places")
    void customTextModeFormatsDecimalHealthAndMax() {
        TestSupport.loadWithConfig(server, DECIMAL_CUSTOM_TEXT_CONFIG);
        final Skeleton skeleton = spawnSkeletonWithHealth(20.4);

        damageMob(skeleton, 6.2);
        assertEquals("Skeleton - §a14.2/20.4", skeleton.getCustomName());
    }

    @Test
    @DisplayName("Default decimal-places (0) keeps existing integer rounding behavior")
    void omittedDecimalPlacesDefaultsToIntegerRounding() {
        final HealthBar plugin = TestSupport.loadWithConfig(server, INTEGER_DEFAULT_TEXT_CONFIG);
        assertEquals(0, plugin.getSettings().mobBarDecimalPlaces);

        final Skeleton skeleton = spawnSkeletonWithHealth(20.4);
        damageMob(skeleton, 6.2);
        assertEquals("Skeleton 15§c❤", skeleton.getCustomName());
    }
}
