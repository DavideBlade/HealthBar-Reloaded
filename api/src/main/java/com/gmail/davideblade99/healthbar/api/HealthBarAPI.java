package com.gmail.davideblade99.healthbar.api;

import com.gmail.davideblade99.healthbar.api.internal.BackendAPI;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The main entry point for the HealthBar API
 */
public final class HealthBarAPI {

    /**
     * Enforces non-instantiability with a private constructor
     */
    private HealthBarAPI() {
        throw new IllegalAccessError();
    }

    /**
     * Checks if an entity has its health bar shown
     *
     * @param entity Entity to check
     *
     * @return True if the entity has a health bar, otherwise false
     */
    public static boolean hasBar(@NotNull final LivingEntity entity) {
        return BackendAPI.getImplementation().hasBar(entity);
    }

    /**
     * Removes the health bar of the mob and restores its custom name.
     *
     * @param mob mob whose health bar is removed
     *
     * @deprecated replaced by {@link #mobRemoveBar(LivingEntity)}, which does the same; this method will be removed
     *
     * @since 2.0
     */
    @Deprecated(since = "2.0.8", forRemoval = true)
    public static void mobHideBar(@NotNull final LivingEntity mob) {
        mobRemoveBar(mob);
    }

    /**
     * Removes the health bar restoring the custom name
     *
     * @param mob Mob whose health bar must be removed
     *
     * @since 2.0.8
     */
    public static void mobRemoveBar(@NotNull final LivingEntity mob) {
        BackendAPI.getImplementation().mobRemoveBar(mob);
    }

    /**
     * Gets the real name of the mob, even if it doesn't have the health bar
     *
     * @param mob Mob whose name is being searched
     *
     * @return The name of the mob or {@code null} if it has no name
     */
    @Nullable
    public static String getMobName(@NotNull final LivingEntity mob) {
        return BackendAPI.getImplementation().getMobName(mob);
    }
}
