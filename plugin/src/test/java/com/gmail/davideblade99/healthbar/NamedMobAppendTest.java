package com.gmail.davideblade99.healthbar;

import com.gmail.davideblade99.healthbar.api.HealthBarAPI;
import com.gmail.davideblade99.healthbar.util.AttributeUtil;
import com.gmail.davideblade99.healthbar.util.Utils;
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

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests that, with {@code show-on-named-mobs: append}, HealthBar removes from a mob's name only the bar it appended to
 * it, also when the bar or the name contain special regex characters and when another plugin changes the name while
 * the bar is shown. Each test starts HealthBar with the config file it needs.
 *
 * @since 2.0.8
 */
final class NamedMobAppendTest {

    /**
     * Config file with a bar made of "|"
     *
     * @since 2.0.8
     */
    private static final String BAR_MODE_CONFIG = "config.named-mob-append-bar.test.yml";

    /**
     * Config file with a bar made of text with the special characters of a regular expression
     *
     * @since 2.0.8
     */
    private static final String TEXT_MODE_CONFIG = "config.named-mob-append-text.test.yml";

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
     * {@code mob-bars.hide-delay-seconds} of the config file HealthBar was started with, in ticks
     *
     * @since 2.0.8
     */
    private int hideDelayTicks;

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
     * Starts HealthBar with a config file and reads its hide delay, which the test waits for
     *
     * @param fileName Name of the config file in {@code src/test/resources}
     *
     * @since 2.0.8
     */
    private void startHealthBar(@NotNull final String fileName) {
        TestSupport.loadWithConfig(server, fileName);
        hideDelayTicks = TestSupport.mobBarHideDelayTicks(fileName);
    }

    /**
     * Spawns a cow with a visible name
     *
     * @param name Custom name of the cow
     *
     * @return The cow
     *
     * @since 2.0.8
     */
    @NotNull
    private Cow spawnNamedCow(@NotNull final String name) {
        final Cow cow = world.spawn(world.getSpawnLocation(), Cow.class);
        cow.setCustomName(name);
        cow.setCustomNameVisible(true);
        return cow;
    }

    /**
     * Runs the server for the hide delay, at the end of which HealthBar removes the bar
     *
     * @since 2.0.8
     */
    private void waitForHide() {
        server.getScheduler().performTicks(hideDelayTicks);
    }

    /**
     * Checks that the bar made of "|" is appended after a cow's name when the player hits it, and that when the bar
     * disappears the cow gets exactly its name back, visible as before the hit
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("The name comes back exactly when the bar is made of \"|\"")
    void nameComesBack() {
        startHealthBar(BAR_MODE_CONFIG);
        final Cow cow = spawnNamedCow(COW_NAME);

        TestSupport.hitMob(server, player, cow);
        assertNotEquals(COW_NAME, cow.getCustomName(), "The bar was not appended");
        assertTrue(Objects.requireNonNull(cow.getCustomName()).startsWith(COW_NAME + " "),
                "The bar is not after the name");

        waitForHide();
        assertEquals(COW_NAME, cow.getCustomName(), "The original name did not come back");
        assertTrue(cow.isCustomNameVisible(), "The original name is no longer visible");
        assertFalse(HealthBarAPI.hasBar(cow), "The cow still has a bar");
    }

    /**
     * Checks that a cow whose name contains the special characters of a regular expression gets that name back
     * unchanged when the bar disappears
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("A name with regular expression characters comes back exactly")
    void nameWithSpecialCharactersComesBack() {
        final String name = "Bessie (Boss) [1]";
        startHealthBar(BAR_MODE_CONFIG);
        final Cow cow = spawnNamedCow(name);

        TestSupport.hitMob(server, player, cow);
        waitForHide();

        assertEquals(name, cow.getCustomName(), "The original name did not come back");
    }

    /**
     * Checks that a bar made of text with the special characters of a regular expression is appended to a cow's name
     * as configured, and removed completely when it disappears
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("A text bar with regular expression characters is removed exactly")
    void textBarWithSpecialCharactersIsRemoved() {
        startHealthBar(TEXT_MODE_CONFIG);
        final Cow cow = spawnNamedCow(COW_NAME);

        TestSupport.hitMob(server, player, cow);
        final double maxHealth = Objects.requireNonNull(cow.getAttribute(AttributeUtil.MAX_HEALTH)).getValue();
        final String bar =
                "(hp) [" + Utils.roundUpPositive(cow.getHealth()) + "/" + Utils.roundUpPositive(maxHealth) + "]";
        assertEquals(COW_NAME + " " + bar, cow.getCustomName(), "The bar is not the configured text");

        waitForHide();
        assertEquals(COW_NAME, cow.getCustomName(), "The original name did not come back");
    }

    /**
     * Checks that the text another plugin adds after the bar, while the bar is shown, stays in the cow's name when the
     * bar disappears
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("Text added after the bar by another plugin is kept")
    void textAddedAfterTheBarIsKept() {
        final String suffix = " ★";
        startHealthBar(BAR_MODE_CONFIG);
        final Cow cow = spawnNamedCow(COW_NAME);

        TestSupport.hitMob(server, player, cow);
        cow.setCustomName(cow.getCustomName() + suffix);

        waitForHide();
        assertEquals(COW_NAME + suffix, cow.getCustomName(), "The text added after the bar was lost");
    }

    /**
     * Checks that the text another plugin adds before the name, while the bar is shown, stays in the cow's name when
     * the bar disappears
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("Text added before the name by another plugin is kept")
    void textAddedBeforeTheNameIsKept() {
        final String prefix = "[VIP] ";
        startHealthBar(BAR_MODE_CONFIG);
        final Cow cow = spawnNamedCow(COW_NAME);

        TestSupport.hitMob(server, player, cow);
        cow.setCustomName(prefix + cow.getCustomName());

        waitForHide();
        assertEquals(prefix + COW_NAME, cow.getCustomName(), "The text added before the name was lost");
    }

    /**
     * Checks that a cow without a name gets the bar as its whole name when the player hits it, and has no name again,
     * not visible, when the bar disappears
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("A mob without a name has none again when the bar disappears")
    void unnamedMobHasNoNameAgain() {
        startHealthBar(BAR_MODE_CONFIG);
        final Cow cow = world.spawn(world.getSpawnLocation(), Cow.class);

        TestSupport.hitMob(server, player, cow);
        assertNotNull(cow.getCustomName(), "The bar is not in the custom name");

        waitForHide();
        assertNull(cow.getCustomName(), "The bar is still the custom name");
        assertFalse(cow.isCustomNameVisible(), "The name is still visible");
    }

    /**
     * Checks that, if another plugin replaces the whole name while the bar is shown, HealthBar leaves the new name as
     * it is when the bar disappears
     *
     * @since 2.0.8
     */
    @Test
    @DisplayName("A name replaced by another plugin is not changed")
    void replacedNameIsKept() {
        final String newName = "Daisy";
        startHealthBar(BAR_MODE_CONFIG);
        final Cow cow = spawnNamedCow(COW_NAME);

        TestSupport.hitMob(server, player, cow);
        cow.setCustomName(newName);

        waitForHide();
        assertEquals(newName, cow.getCustomName(), "The name set by another plugin was changed");
    }
}
