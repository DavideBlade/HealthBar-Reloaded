package com.gmail.davideblade99.healthbar;

import org.bukkit.Bukkit;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;

/**
 * Checks on SpigotMC whether a newer version of the plugin is available. A version is newer when its numbers are
 * bigger, compared one by one from the left: {@code 3.2.1} is newer than {@code 3.1.3} even if {@code 3.1.3} was
 * published later, and {@code 2.0.10} is newer than {@code 2.0.9}.
 * <p>
 * {@link #checkForUpdate(ResponseHandler)} fetches the latest version on an
 * {@link org.bukkit.scheduler.BukkitScheduler#runTaskAsynchronously(Plugin, Runnable) asynchronous task}, so that the
 * server does not wait for SpigotMC, and gives up if SpigotMC does not connect or answer within
 * {@value #TIMEOUT_MILLIS} ms. It then calls the {@link ResponseHandler} on the
 * {@link Bukkit#isPrimaryThread() main thread}, where the Bukkit API can be used.
 *
 * @since 2.0.1
 */
public final class Updater {

    /**
     * Time, in milliseconds, after which the connection to SpigotMC or the wait for its answer is given up
     *
     * @since 2.0.8
     */
    private static final int TIMEOUT_MILLIS = 5000;

    private final Plugin plugin;

    public Updater(@NotNull final Plugin plugin) {
        this.plugin = plugin;
    }

    public interface ResponseHandler {

        /**
         * Handles a version of the plugin on SpigotMC that is newer than the one installed
         *
         * @param newVersion Version found on SpigotMC
         */
        void onUpdateFound(@NotNull final String newVersion);
    }

    /**
     * Checks on SpigotMC whether a newer version of the plugin is available and, if so, passes it to
     * {@code responseHandler}
     *
     * @param responseHandler Handler of the new version
     */
    public void checkForUpdate(@NotNull final ResponseHandler responseHandler) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                final String newVersion = fetchLatestVersion();

                if (isNewer(newVersion, plugin.getDescription().getVersion()))
                    runOnMainThread(() -> responseHandler.onUpdateFound(newVersion.trim().split(" ")[0]));
            } catch (final IOException e) {
                runOnMainThread(() -> Bukkit.getConsoleSender()
                        .sendMessage("§cCould not contact Spigot to check for updates."));
            } catch (final Exception e) {
                e.printStackTrace();
                runOnMainThread(() -> Bukkit.getConsoleSender()
                        .sendMessage("§cUnable to check for updates: unhandled exception."));
            }
        });
    }

    /**
     * Compares the version found on SpigotMC with the version of the plugin, number by number (a missing part is 0) and
     * only up to the first space, {@code -} or {@code _} ({@code 2.0.7 beta}, {@code 2.0.7-beta} and {@code 2.0.7_beta}
     * are {@code 2.0.7})
     *
     * @param versionOfSpigot Version found on SpigotMC
     * @param pluginVersion   Version of the plugin
     *
     * @return True if the version found is newer than the plugin's one, false if it is the same or older or if one of
     * the two is not made of numbers separated by dots
     *
     * @since 2.0.8
     */
    static boolean isNewer(@Nullable final String versionOfSpigot, @NotNull final String pluginVersion) {
        if (versionOfSpigot == null)
            return false;

        final int[] found = parseVersion(versionOfSpigot);
        final int[] current = parseVersion(pluginVersion);
        if (found == null || current == null)
            return false;

        final int length = Math.max(found.length, current.length);
        for (int i = 0; i < length; i++) {
            final int foundPart = i < found.length ? found[i] : 0;
            final int currentPart = i < current.length ? current[i] : 0;

            if (foundPart != currentPart)
                return foundPart > currentPart;
        }

        return false;
    }

    /**
     * Splits a version into its numbers, ignoring everything from the first space, {@code -} or {@code _}
     *
     * @param version Version to split
     *
     * @return The numbers of the version, or {@code null} if it is not made of numbers separated by dots
     *
     * @since 2.0.8
     */
    @Nullable
    private static int[] parseVersion(@NotNull final String version) {
        final String[] parts = version.trim().split("[ _-]", 2)[0].split("\\.", -1);

        final int[] numbers = new int[parts.length];
        try {
            for (int i = 0; i < parts.length; i++)
                numbers[i] = Integer.parseInt(parts[i]);
        } catch (final NumberFormatException e) {
            return null;
        }

        return numbers;
    }

    /**
     * Fetches the latest version of the plugin from SpigotMC
     *
     * @return The latest version, or {@code null} if SpigotMC answered with nothing
     *
     * @throws IOException If SpigotMC cannot be reached or does not answer within {@link #TIMEOUT_MILLIS}
     *
     * @since 2.0.8
     */
    @Nullable
    private String fetchLatestVersion() throws IOException {
        final HttpURLConnection con = (HttpURLConnection) URI.create(
                "https://api.spigotmc.org/legacy/update.php?resource=104616").toURL().openConnection();
        con.setConnectTimeout(TIMEOUT_MILLIS);
        con.setReadTimeout(TIMEOUT_MILLIS);

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
            return reader.readLine();
        } finally {
            con.disconnect();
        }
    }

    /**
     * Runs a task on the {@link Bukkit#isPrimaryThread() main thread} if the plugin is enabled
     *
     * @param task Task to run
     *
     * @since 2.0.8
     */
    private void runOnMainThread(@NotNull final Runnable task) {
        try {
            Bukkit.getScheduler().runTask(plugin, task);
        } catch (final IllegalPluginAccessException ignored) {
            // The plugin was disabled in the meantime
        }
    }
}
