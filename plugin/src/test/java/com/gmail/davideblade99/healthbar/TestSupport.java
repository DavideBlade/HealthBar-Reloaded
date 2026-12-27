package com.gmail.davideblade99.healthbar;

import com.gmail.davideblade99.healthbar.api.internal.BackendAPI;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.jetbrains.annotations.NotNull;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.LivingEntityMock;
import org.mockbukkit.mockbukkit.plugin.PluginManagerMock;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

/**
 * Helpers for the tests that run HealthBar on a MockBukkit server. Each test starts HealthBar with a config file from
 * {@code src/test/resources}, so that it states the settings it relies on instead of depending on the default ones.
 *
 * @since 2.0.7
 */
public final class TestSupport {

    /**
     * Ticks that the server runs in a second, to convert the delays of the config files, which are in seconds
     *
     * @since 2.0.8
     */
    private static final int TICKS_PER_SECOND = 20;

    /**
     * Damage dealt by {@link #hitMob(ServerMock, Player, LivingEntity)}
     *
     * @since 2.0.8
     */
    private static final double MELEE_DAMAGE = 2;

    /**
     * Suffix that {@link org.bukkit.Bukkit#getBukkitVersion()} appends to the Minecraft version on Spigot and on Paper
     * before 26.1 (revision of the API, as a snapshot)
     *
     * @since 2.0.10
     */
    public static final String SPIGOT_VERSION_SUFFIX = "-R0.1-SNAPSHOT";

    /**
     * Suffix that {@link org.bukkit.Bukkit#getBukkitVersion()} appends to the Minecraft version on Paper 26.1 and later
     * (build number and release channel)
     *
     * @since 2.0.10
     */
    public static final String PAPER_VERSION_SUFFIX = ".build.93-beta";

    /** Enforce non-instantiability with a private constructor */
    private TestSupport() {
        throw new IllegalAccessError();
    }

    /**
     * Loads and enables HealthBar with a file from {@code src/test/resources} as its config.yml. The file is copied
     * into the plugin's folder before HealthBar is enabled, so that HealthBar reads it from there as on a real server,
     * and the permissions of plugin.yml are registered, as a real server does for a plugin it loads.
     *
     * @param server   MockBukkit server
     * @param fileName Name of the file in {@code src/test/resources}
     *
     * @return The enabled plugin
     *
     * @see MockBukkit#load(Class)
     *
     * @since 2.0.8
     */
    @NotNull
    public static HealthBar loadWithConfig(@NotNull final ServerMock server, @NotNull final String fileName) {
        final PluginManagerMock pluginManager = server.getPluginManager();
        final HealthBar plugin = (HealthBar) pluginManager.loadPlugin(HealthBar.class, new Object[0]);

        replaceConfig(plugin, fileName);

        plugin.getDescription().getPermissions().forEach(pluginManager::addPermission);
        pluginManager.enablePlugin(plugin);
        return plugin;
    }

    /**
     * Overwrites the config.yml in HealthBar's folder with a file from {@code src/test/resources}, as an administrator
     * does who edits it before a reload
     *
     * @param plugin   HealthBar
     * @param fileName Name of the file in {@code src/test/resources}
     *
     * @since 2.0.8
     */
    public static void replaceConfig(@NotNull final HealthBar plugin, @NotNull final String fileName) {
        try (InputStream config = openResource(fileName)) {
            Files.copy(config, plugin.getDataFolder().toPath().resolve("config.yml"),
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Reads {@code mob-bars.hide-delay-seconds} from the specified config {@code fileName}, so that a test waits for
     * the configured delay
     *
     * @param fileName Name of the file in {@code src/test/resources}
     *
     * @return The hide delay of the mob bars, in ticks
     *
     * @throws IllegalArgumentException If the file does not set a positive hide delay
     *
     * @since 2.0.8
     */
    public static int mobBarHideDelayTicks(@NotNull final String fileName) {
        final YamlConfiguration config;
        try (Reader reader = new InputStreamReader(openResource(fileName), StandardCharsets.UTF_8)) {
            config = YamlConfiguration.loadConfiguration(reader);
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }

        final int seconds = config.getInt("mob-bars.hide-delay-seconds");
        if (seconds <= 0)
            throw new IllegalArgumentException(fileName + " does not set a positive mob-bars.hide-delay-seconds");

        return seconds * TICKS_PER_SECOND;
    }

    /**
     * Makes a player hit a mob in melee, dealing {@link #MELEE_DAMAGE} damage, in the order the server follows:
     * <ol>
     *     <li>fires an {@link EntityDamageByEntityEvent};</li>
     *     <li>lowers the mob's health by the damage of the event, unless it was cancelled;</li>
     *     <li>runs the next tick.</li>
     * </ol>
     *
     * @param server MockBukkit server
     * @param player Player who hits the mob
     * @param mob    Mob hit by the player, spawned on the MockBukkit server
     *
     * @see LivingEntityMock#simulateDamage(double, Entity)
     *
     * @since 2.0.8
     */
    public static void hitMob(@NotNull final ServerMock server, @NotNull final Player player,
                              @NotNull final LivingEntity mob) {
        ((LivingEntityMock) mob).simulateDamage(MELEE_DAMAGE, player);
        server.getScheduler().performOneTick();
    }

    /**
     * Removes the API implementation that HealthBar sets when enabled, so that HealthBar can be enabled again:
     * {@link BackendAPI} accepts only one implementation
     *
     * @see BackendAPI#setImplementation(BackendAPI)
     *
     * @since 2.0.7
     */
    public static void resetBackendAPI() {
        try {
            final Field implementation = BackendAPI.class.getDeclaredField("implementation");
            implementation.setAccessible(true);
            implementation.set(null, null);
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Opens a file located in {@code src/test/resources}
     *
     * @param fileName Name of the file in {@code src/test/resources}
     *
     * @return The content of the file, to be closed by the caller
     *
     * @throws NullPointerException If the file is not in {@code src/test/resources}
     *
     * @since 2.0.8
     */
    @NotNull
    private static InputStream openResource(@NotNull final String fileName) {
        return Objects.requireNonNull(TestSupport.class.getResourceAsStream("/" + fileName), fileName + " not found");
    }
}
