package com.gmail.davideblade99.healthbar;

import com.gmail.davideblade99.healthbar.Updater.ResponseHandler;
import com.gmail.davideblade99.healthbar.api.internal.BackendAPI;
import com.gmail.davideblade99.healthbar.command.Commands;
import com.gmail.davideblade99.healthbar.hooks.LevelledMobsHook;
import com.gmail.davideblade99.healthbar.hooks.MythicMobsHook;
import com.gmail.davideblade99.healthbar.listener.*;
import com.gmail.davideblade99.healthbar.manager.EntityTrackerManager;
import com.gmail.davideblade99.healthbar.manager.PlayerBarManager;
import com.gmail.davideblade99.healthbar.util.Utils;
import dev.aurelium.auramobs.AuraMobs;
import io.github.arcaneplugins.levelledmobs.LevelInterface;
import io.lumine.mythic.bukkit.BukkitAPIHelper;
import io.lumine.mythic.bukkit.MythicBukkit;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;

/**
 * Main plugin class (not final: MockBukkit loads it through a subclass in the tests)
 */
public class HealthBar extends JavaPlugin {

    /**
     * Name of the file, packed in the plugin's jar file, that lists the supported Minecraft versions of each
     * {@link Platform}.
     * <p>
     * The file is a JSON object with an array of versions for each platform, from the oldest to the newest version,
     * e.g., {@code {"spigot": ["1.17.1", "1.18.2", "26.4.1"], "paper": ["1.17.1", "1.18.2", "26.2"]}}; each array is
     * named after its {@link Platform} in lower case. Each version is written {@code x.y} or {@code x.y.z}, e.g.,
     * {@code 26.2} ({@code x} = 26, {@code y} = 2) or {@code 26.4.1} ({@code z} = 1); a missing {@code z} counts as 0.
     * The supported versions of a platform go:
     * <ul>
     *     <li>from the first listed version, e.g., {@code 1.17.1} ({@code 1.17} is not supported);</li>
     *     <li>up to every release with the same {@code x.y} as the last listed version, e.g., every {@code 26.4.x}
     *     release for {@code 26.4.1}.</li>
     * </ul>
     * Every version between the two is supported, also when it is not listed, e.g., {@code 1.18.1}.
     *
     * @since 2.0.10
     */
    private static final String SUPPORTED_VERSIONS_FILE = "supported-versions.json";
    public final static String CHAT_PREFIX = "§2[§aHealthBar§2] ";

    private static HealthBar instance;
    private Settings settings;
    private EntityTrackerManager entityTrackerManager;
    private PlayerBarManager playerBarManager;
    private NamespacedKey namespace;
    private MythicBukkit mythicMobs;
    private LevelInterface levelledMobs;
    private AuraMobs auraMobs;
    private boolean wildStackerEnabled;
    private boolean eliteMobsEnabled;

    public HealthBar() {
        super();
    }

    @Override
    public void onEnable() {
        final ConsoleCommandSender console = Bukkit.getConsoleSender();
        final Platform platform = Platform.fromServerName(Bukkit.getName());
        if (platform == null) {
            console.sendMessage("§cThis version of HealthBar does not support " + Bukkit.getName() +
                    ": the plugin may not work properly");
        } else {
            try {
                if (!isSupported(platform, Bukkit.getBukkitVersion())) {
                    final String[] supportedVersions = readSupportedVersions(platform);
                    final int[] latestVersion = Utils.parseVersion(supportedVersions[supportedVersions.length - 1]);

                    console.sendMessage("§cOn " + Utils.capitalizeFully(platform.name()) + ", this version of " +
                            "HealthBar supports Minecraft from " + supportedVersions[0] + " to " + latestVersion[0] +
                            "." + latestVersion[1] + ".x");
                    console.sendMessage("§cThe server is on a different version and the plugin may not work properly");
                }
            } catch (final IllegalStateException | UncheckedIOException | JsonParseException e) {
                console.sendMessage("§cCannot check the Minecraft version of the server: " + e.getMessage());
            }
        }

        instance = this;
        namespace = new NamespacedKey(this, "HealthBar");
        settings = new Settings(this);
        playerBarManager = new PlayerBarManager(this);
        entityTrackerManager = new EntityTrackerManager(this);

        checkHooks();

        registerListeners();
        registerCommands();

        showHealthBar();

        BackendAPI.setImplementation(new DefaultBackendAPI(this));

        if (settings.checkForUpdates) {
            new Updater(this).checkForUpdate(new ResponseHandler() {
                @Override
                public void onUpdateFound(@NotNull final String newVersion) {
                    final String pluginVersion = getDescription().getVersion();
                    final String currentVersion =
                            pluginVersion.contains(" ") ? pluginVersion.split(" ")[0] : pluginVersion;

                    final ConsoleCommandSender console = Bukkit.getConsoleSender();
                    console.sendMessage("§aFound a new version: " + newVersion + " (Yours: v" + currentVersion + ")");
                    console.sendMessage("§aDownload it on spigot:");
                    console.sendMessage("§aspigotmc.org/resources/104616");
                }
            });
        }
    }

    @Override
    public void onDisable() {
        playerBarManager.clearHealthBars();
        entityTrackerManager.removeAllMobHealthBars();

        instance = null;
        settings = null;
        entityTrackerManager = null;
        playerBarManager = null;
        namespace = null;
        mythicMobs = null;
        levelledMobs = null;
        auraMobs = null;
        wildStackerEnabled = false;
        eliteMobsEnabled = false;

        Bukkit.getConsoleSender().sendMessage("§aHealthBar disabled: all the health bars have been removed.");
    }

    /**
     * Reloads the different configuration files
     */
    public void reloadConfigFromDisk() {
        this.entityTrackerManager.removeAllMobHealthBars();
        this.settings = new Settings(this);
        this.playerBarManager.reload();

        showHealthBar();
    }

    /**
     * Show the health bar of all entities in the server
     */
    private void showHealthBar() {
        // Show health bar on all entities
        if (settings.isMobBarAlwaysSet()) {
            for (World world : Bukkit.getWorlds()) {
                for (LivingEntity mob : world.getLivingEntities())
                    if (mob.getType() != EntityType.PLAYER)
                        entityTrackerManager.registerMobHit(mob, false, true);
            }
        }

        // Set health bar for players already connected (possible in case of /reload)
        for (Player player : Bukkit.getOnlinePlayers()) {
            playerBarManager.updatePlayer(player);
            playerBarManager.updateScoreboard(player);
            playerBarManager.fixTabName(player);
        }
    }

    /**
     * Register all listeners of the plugin
     */
    private void registerListeners() {
        final PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(new HealthListener(this), this);
        pm.registerEvents(new PlayerRenameEntityListener(this), this);
        pm.registerEvents(new InventoryListener(this), this);

        // Register listener only if the health bar of players is enabled
        if (settings.playerBarEnabled) {
            pm.registerEvents(new PlayerJoinListener(this), this);
            pm.registerEvents(new PlayerTeleportListener(this), this);
            pm.registerEvents(new PlayerRespawnListener(this), this);
        }

        // Register listener only if the health bar of mobs is enabled
        if (settings.mobBarEnabled) {
            pm.registerEvents(new ChunkListener(this), this);
            pm.registerEvents(new EntitySpawnListener(this), this);
        }

        if (!settings.barInDeathMessages) // Register listener only if the plugin needs to fix death messages
            pm.registerEvents(new PlayerDeathListener(this), this);

        // Register the listener only if the bar to be used on LevelledMobs mobs is the one configured in HealthBar
        if (levelledMobs != null && settings.barOnLevelledMobs.equalsIgnoreCase("HealthBar"))
            pm.registerEvents(new LevelledMobsBarSet(this), this);
    }

    /**
     * Registers all plugin commands
     */
    private void registerCommands() {
        getCommand("healthbar").setExecutor(new Commands(this));
    }

    /**
     * Reads the supported versions of a platform listed in {@value #SUPPORTED_VERSIONS_FILE}
     *
     * @param platform Platform whose versions are read
     *
     * @return The listed versions, from the oldest to the newest, e.g., {@code 1.21.11}
     *
     * @throws IllegalStateException if the file is missing from the plugin's jar file or lists no version for the
     *                               platform
     * @throws UncheckedIOException  if the file cannot be read
     * @throws JsonParseException    if the file is not a JSON object or the platform's versions are not an array of
     *                               strings
     *
     * @since 2.0.10
     */
    @NotNull
    static String[] readSupportedVersions(@NotNull final Platform platform) {
        try (InputStream input = HealthBar.class.getResourceAsStream("/" + SUPPORTED_VERSIONS_FILE)) {
            if (input == null)
                throw new IllegalStateException(SUPPORTED_VERSIONS_FILE + " is missing from the plugin's jar file");

            final Gson gson = new Gson();
            final JsonObject platforms = gson.fromJson(new InputStreamReader(input, StandardCharsets.UTF_8),
                    JsonObject.class);
            final JsonElement platformVersions =
                    platforms == null ? null : platforms.get(platform.name().toLowerCase(Locale.ROOT));
            final String[] versions = platformVersions == null ? null : gson.fromJson(platformVersions, String[].class);
            if (versions == null || versions.length == 0)
                throw new IllegalStateException(SUPPORTED_VERSIONS_FILE + " lists no version for " + platform);

            return versions;
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Checks whether a Minecraft version is one of the supported versions of a platform, as
     * {@value #SUPPORTED_VERSIONS_FILE} lists them
     *
     * @param platform      Platform of the server
     * @param bukkitVersion Version as {@link Bukkit#getBukkitVersion()} returns it, e.g., {@code 1.21.11-R0.1-SNAPSHOT}
     *
     * @return {@code true} if the version is supported, {@code false} if it is not or if it is not made of numbers
     * separated by dots
     *
     * @throws IllegalStateException if {@value #SUPPORTED_VERSIONS_FILE} is missing from the plugin's jar file or
     *                               lists no version for the platform
     * @throws UncheckedIOException  if {@value #SUPPORTED_VERSIONS_FILE} cannot be read
     * @throws JsonParseException    if {@value #SUPPORTED_VERSIONS_FILE} is not a JSON object or the platform's
     *                               versions are not an array of strings
     *
     * @since 2.0.10
     */
    static boolean isSupported(@NotNull final Platform platform, @NotNull final String bukkitVersion) {
        final int[] server = Utils.parseVersion(bukkitVersion);
        if (server == null)
            return false;

        final String[] supportedVersions = readSupportedVersions(platform);
        final int[] oldestVersion = Utils.parseVersion(supportedVersions[0]);
        final int[] latestVersion = Utils.parseVersion(supportedVersions[supportedVersions.length - 1]);

        // Only the first two numbers (x.y) of the latest version limit the supported versions: every z release of x.y.z
        // is supported
        return Utils.compareVersions(server, oldestVersion) >= 0
                && Utils.compareVersions(Arrays.copyOf(server, 2), Arrays.copyOf(latestVersion, 2)) <= 0;
    }

    /**
     * Method that is responsible for checking all HealthBar hooks and eventually initializing references
     */
    private void checkHooks() {
        if (Bukkit.getPluginManager().isPluginEnabled("MythicMobs"))
            this.mythicMobs = new MythicMobsHook().getAPI();

        if (Bukkit.getPluginManager().isPluginEnabled("LevelledMobs"))
            this.levelledMobs = new LevelledMobsHook().getAPI();

        // The API does not expose the method (AuraMobs#isAuraMob()) for checking whether an entity is an AuraMobs mob
        if (Bukkit.getPluginManager().isPluginEnabled("AuraMobs"))
            this.auraMobs = (AuraMobs) Bukkit.getPluginManager().getPlugin("AuraMobs");

        if (Bukkit.getPluginManager().isPluginEnabled("WildStacker"))
            this.wildStackerEnabled = true;

        if (Bukkit.getPluginManager().isPluginEnabled("EliteMobs"))
            this.eliteMobsEnabled = true;
    }

    public Settings getSettings() {
        return settings;
    }

    public static HealthBar getInstance() {
        return instance;
    }

    public EntityTrackerManager getEntityTrackerManager() {
        return entityTrackerManager;
    }

    public PlayerBarManager getPlayerBarManager() {
        return playerBarManager;
    }

    public NamespacedKey getNamespace() {
        return namespace;
    }

    /**
     * @return MythicMobs API or {@code null} if the plugin is not installed or enabled
     */
    @Nullable
    public BukkitAPIHelper getMythicMobsAPI() {
        return mythicMobs == null ? null : mythicMobs.getAPIHelper();
    }

    /**
     * @return LevelledMobs API or {@code null} if the plugin is not installed or enabled
     */
    @Nullable
    public LevelInterface getLevelledMobsAPI() {
        return levelledMobs;
    }

    /**
     * @return The instance of the main class {@link AuraMobs} or {@code null} if the plugin is not installed or enabled
     */
    @Nullable
    public AuraMobs getAuraMobsMobs() {
        return auraMobs;
    }

    /**
     * @return True if WildStacker has been properly installed and enabled, otherwise false
     */
    public boolean isWildStackerEnabled() {
        return wildStackerEnabled;
    }

    /**
     * @return True if EliteMobs has been properly installed and enabled, otherwise false
     *
     * @since 2.0.6
     */
    public boolean isEliteMobsEnabled() {
        return eliteMobsEnabled;
    }
}
