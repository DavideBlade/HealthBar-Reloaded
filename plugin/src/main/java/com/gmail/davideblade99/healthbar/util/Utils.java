package com.gmail.davideblade99.healthbar.util;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public final class Utils {

    /** Enforce non-instantiability with a private constructor */
    private Utils() {
        throw new IllegalAccessError();
    }

    /**
     * Replace symbols used for the health bars
     *
     * @param input String in which to replace symbols
     *
     * @return String with replaced symbols and colors or {@code null} if input is {@code null}
     */
    @Contract("null -> null; !null -> !null")
    @Nullable
    public static String replaceSymbols(@Nullable final String input) {
        if (input == null || input.isEmpty())
            return input;

        // Replace colors and symbols
        return ChatColor.translateAlternateColorCodes('&', input)
                .replace("<3", "\u2764")
                .replace("[x]", "\u2588")
                .replace("[/]", "\u258c")
                .replace("[*]", "\u2605")
                .replace("[p]", "\u25CF")
                .replace("[+]", "\u25C6")
                .replace("[++]", "\u2726");

    }

    /**
     * If it does not exist, create the specified file by copying it from the .jar and then load it
     *
     * @param plugin Plugin instance
     * @param path   File path within the plugin folder
     *
     * @return {@link FileConfiguration} of the file or {@code null} in case of error
     */
    @Nullable
    public static FileConfiguration loadYamlFile(@NotNull String path, @NotNull final Plugin plugin) {
        if (!path.endsWith(".yml"))
            path += ".yml";

        final File file = new File(plugin.getDataFolder(), path);
        if (!file.exists()) {
            try {
                plugin.saveResource(path, false);
            } catch (final Exception e) {
                e.printStackTrace();

                final ConsoleCommandSender console = Bukkit.getConsoleSender();
                console.sendMessage("§c-------------------------------------------------");
                console.sendMessage("§c[HealthBar] Cannot copy " + path + " to disk!");
                console.sendMessage("§c-------------------------------------------------");
                return null;
            }
        }

        return YamlConfiguration.loadConfiguration(file);
    }

    /**
     * Create the locale.yml file by copying it from the .jar if it does not exist and then load it
     *
     * @param plugin Plugin instance
     *
     * @return A map that associates the entity name with the translated name
     */
    @NotNull
    public static Map<String, String> getTranslationMap(@NotNull final Plugin plugin) {
        final Map<String, String> localeMap = new HashMap<>();

        FileConfiguration config = loadYamlFile("locale.yml", plugin);
        if (config == null)
            config = new YamlConfiguration();

        for (EntityType entityType : EntityType.values()) {
            if (entityType.isAlive() && !entityType.equals(EntityType.PLAYER)) {
                final String name = entityType.toString();

                if (config.isSet(name))
                    localeMap.put(name, config.getString(name));
                else {
                    config.set(name, capitalizeFully(name.replace("_", " ")));
                    localeMap.put(name, capitalizeFully(name.replace("_", " ")));
                }
            }
        }

        try {
            config.save(new File(plugin.getDataFolder(), "locale.yml"));
        } catch (final IOException e) {
            e.printStackTrace();

            final ConsoleCommandSender console = Bukkit.getConsoleSender();
            console.sendMessage("§c-------------------------------------------------");
            console.sendMessage("§c[HealthBar] Cannot save locale.yml to disk!");
            console.sendMessage("§c-------------------------------------------------");
        }

        return localeMap;
    }

    /**
     * Parse the string to identify a list of entity types
     *
     * @param input String to parse
     *
     * @return A list of all {@link EntityType} found
     */
    @NotNull
    public static List<EntityType> getTypesFromString(@Nullable final String input) {
        final List<EntityType> list = new ArrayList<>();
        if (input == null || input.isEmpty())
            return list;

        for (String s : input.split(",")) {
            final EntityType type = getTypeFromString(s);
            if (type == null)
                Bukkit.getConsoleSender().sendMessage("§cCannot find entity type: '" + s + "'. Valid types are listed in locale.yml (The uppercase names, with the underscore)");
            else
                list.add(type);
        }

        return list;
    }

    /**
     * Attempts to match the {@link EntityType} to the string given as input
     *
     * @param str String to parse
     *
     * @return {@link EntityType} if found, otherwise null
     */
    @Nullable
    public static EntityType getTypeFromString(@NotNull final String str) {
        for (EntityType type : EntityType.values())
            if (str.replace(" ", "").replace("_", "").equalsIgnoreCase(type.toString().replace("_", "")))
                return type;

        return null;
    }

    /**
     * @param d Number to round up
     *
     * @return The number passed as parameter rounded up if it is positive. Returns 0 if it is negative.
     */
    public static int roundUpPositive(final double d) {
        int i = (int) d;
        final double remainder = d - i;
        if (remainder > 0.0)
            i++;

        return Math.max(i, 0);
    }

    /**
     * @param d   Number to round up
     * @param max Upper limit
     *
     * @return {@code max} if the number passed as parameter exceeds the maximum while it returns 0 if it is negative. If
     * {@literal d > 0} and {@literal d <= max} then the number is rounded up and returned.
     * @see #roundUpPositive(double)
     */
    public static int roundUpPositiveWithMax(final double d, final int max) {
        return d > max ? max : roundUpPositive(d);
    }

    /**
     * Formats a health value for display in text mode.
     * <p>
     * When {@code decimalPlaces <= 0}, the value is rounded up to a non-negative integer using
     * {@link #roundUpPositive(double)}. When {@code decimalPlaces > 0}, the value is rounded half-up to the requested
     * number of decimal places using a dot ({@code .}) as the decimal separator regardless of the JVM default locale;
     * positive values that would otherwise round to zero are raised to the smallest positive unit for that precision
     * (e.g. {@code 0.1} for 1 decimal place) so that living entities never display zero health.
     *
     * @param health        Health value to format
     * @param decimalPlaces Number of decimal places to display ({@code <= 0} for whole numbers)
     *
     * @return The formatted health value
     */
    @NotNull
    public static String formatHealth(final double health, final int decimalPlaces) {
        if (decimalPlaces <= 0)
            return String.valueOf(roundUpPositive(health));

        if (!Double.isFinite(health) || health <= 0.0)
            return BigDecimal.ZERO.setScale(decimalPlaces, RoundingMode.UNNECESSARY).toPlainString();

        BigDecimal scaled = BigDecimal.valueOf(health).setScale(decimalPlaces, RoundingMode.HALF_UP);
        if (scaled.signum() == 0)
            scaled = BigDecimal.ONE.movePointLeft(decimalPlaces);

        return scaled.toPlainString();
    }

    /**
     * Upper-cases the first character, leaving the rest as it is (e.g. "iron_golem" → "Iron_golem")
     *
     * @param text Text to capitalize
     *
     * @return The capitalized text
     *
     * @since 2.0.7
     */
    @NotNull
    public static String capitalize(@NotNull final String text) {
        if (text.isEmpty())
            return text;

        return Character.toTitleCase(text.charAt(0)) + text.substring(1);
    }

    /**
     * Upper-cases the first character of every word and lower-cases the others (e.g. "IRON GOLEM" → "Iron Golem"). Words
     * are separated by whitespace.
     *
     * @param text Text to capitalize
     *
     * @return The capitalized text
     *
     * @since 2.0.7
     */
    @NotNull
    public static String capitalizeFully(@NotNull final String text) {
        final char[] chars = text.toLowerCase(Locale.ROOT).toCharArray();
        boolean wordStart = true;
        for (int i = 0; i < chars.length; i++) {
            if (Character.isWhitespace(chars[i]))
                wordStart = true;
            else if (wordStart) {
                chars[i] = Character.toTitleCase(chars[i]);
                wordStart = false;
            }
        }

        return new String(chars);
    }

    /**
     * Splits a version into its numbers, ignoring everything from the first space, {@code -}, {@code _} or dot
     * followed by a letter
     *
     * @param version Version made of numbers separated by dots, e.g., {@code 2.0.10}, {@code 1.21.11-R0.1-SNAPSHOT} or
     *                {@code 26.4.1.build.93-beta}
     *
     * @return The numbers of the version, from the left, or {@code null} if it is not made of numbers separated by dots
     *
     * @since 2.0.10
     */
    @Nullable
    public static int[] parseVersion(@NotNull final String version) {
        // Keeps the text before the first space, -, _ or dot followed by a letter, then splits it at every dot
        final String[] versionParts = version.trim().split("[ _-]|\\.(?=\\p{Alpha})", 2)[0].split("\\.", -1);

        final int[] numbers = new int[versionParts.length];
        try {
            for (int i = 0; i < versionParts.length; i++)
                numbers[i] = Integer.parseInt(versionParts[i]);
        } catch (final NumberFormatException e) {
            return null;
        }

        return numbers;
    }

    /**
     * Compares two versions number by number, from the left; a missing number counts as 0, so {@code 1.18} and
     * {@code 1.18.0} are the same version
     *
     * @param first  Numbers of the first version, as {@link #parseVersion(String)} returns them
     * @param second Numbers of the second version, as {@link #parseVersion(String)} returns them
     *
     * @return A negative number, zero or a positive number if {@code first} is older than, the same as or newer than
     * {@code second}
     *
     * @since 2.0.10
     */
    public static int compareVersions(@NotNull final int[] first, @NotNull final int[] second) {
        final int length = Math.max(first.length, second.length);
        for (int i = 0; i < length; i++) {
            final int firstPart = i < first.length ? first[i] : 0;
            final int secondPart = i < second.length ? second[i] : 0;

            if (firstPart != secondPart)
                return Integer.compare(firstPart, secondPart);
        }

        return 0;
    }
}
