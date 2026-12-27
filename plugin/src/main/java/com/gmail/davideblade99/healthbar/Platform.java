package com.gmail.davideblade99.healthbar;

import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

/**
 * Server software that HealthBar supports. Each platform has its own supported Minecraft versions, listed in the
 * array named after the platform in lower case (e.g., {@code paper}) in {@link HealthBar#SUPPORTED_VERSIONS_FILE}.
 *
 * @since 2.0.10
 */
enum Platform {

    /**
     * Spigot platform
     *
     * @since 2.0.10
     */
    // Spigot names itself "CraftBukkit" up to 1.21.11 and "Spigot" from 26.1
    SPIGOT("CraftBukkit", "Spigot"),

    /**
     * Paper platform
     *
     * @since 2.0.10
     */
    PAPER("Paper");

    /**
     * Possible names of the platform returned by {@link Bukkit#getName()}
     *
     * @since 2.0.10
     */
    private final List<String> serverNames;

    Platform(@NotNull final String... serverNames) {
        this.serverNames = Arrays.asList(serverNames);
    }

    /**
     * Finds the platform from the server name
     *
     * @param serverName Name of the server, as {@link Bukkit#getName()} returns it, e.g., {@code Paper}
     *
     * @return The platform, or {@code null} if HealthBar does not support the server
     *
     * @since 2.0.10
     */
    @Nullable
    static Platform fromServerName(@NotNull final String serverName) {
        for (Platform platform : values()) {
            if (platform.serverNames.contains(serverName))
                return platform;
        }
        return null;
    }
}
