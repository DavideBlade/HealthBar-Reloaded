package com.gmail.davideblade99.healthbar.api.internal;

import com.gmail.davideblade99.healthbar.api.HealthBarAPI;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Implementation of the methods of {@link HealthBarAPI}, provided by the HealthBar plugin: the API module holds only
 * this class, so that other plugins compile against the API without the plugin's classes.
 * <p>
 * A subclass implements each abstract method with the contract of the {@link HealthBarAPI} method of the same name.
 * One implementation is set with {@link #setImplementation(BackendAPI)}, and it cannot be replaced. Other plugins use
 * {@link HealthBarAPI}, not this class.
 *
 * @since 2.0
 */
public abstract class BackendAPI {
    /**
     * Implementation of the methods of {@link HealthBarAPI}, set with {@link #setImplementation(BackendAPI)}, or
     * {@code null} before it is set
     */
    private static BackendAPI implementation;

    /**
     * Constructor for subclasses
     *
     * @since 2.0.10
     */
    protected BackendAPI() {
    }

    /**
     * Sets the implementation that {@link HealthBarAPI} calls
     *
     * @param implementation Implementation provided by the HealthBar plugin
     *
     * @throws IllegalStateException if an implementation has already been set
     *
     * @since 2.0
     */
    public static void setImplementation(@NotNull final BackendAPI implementation) {
        if (BackendAPI.implementation != null)
            throw new IllegalStateException("Implementation already set");

        BackendAPI.implementation = implementation;
    }

    /**
     * Gets the implementation set with {@link #setImplementation(BackendAPI)}
     *
     * @return The implementation that {@link HealthBarAPI} calls
     *
     * @throws IllegalStateException if no implementation has been set yet
     *
     * @since 2.0
     */
    @NotNull
    public static BackendAPI getImplementation() {
        if (BackendAPI.implementation == null)
            throw new IllegalStateException("No implementation set");

        return implementation;
    }

    /**
     * Implements {@link HealthBarAPI#hasBar(LivingEntity)}
     *
     * @param entity Entity to check
     *
     * @return True if the entity has a health bar, otherwise false
     *
     * @since 2.0
     */
    public abstract boolean hasBar(@NotNull final LivingEntity entity);

    /**
     * Implements {@link HealthBarAPI#mobRemoveBar(LivingEntity)}
     *
     * @param mob Mob whose health bar must be removed
     *
     * @since 2.0.8
     */
    public abstract void mobRemoveBar(@NotNull final LivingEntity mob);

    /**
     * Implements {@link HealthBarAPI#getMobName(LivingEntity)}
     *
     * @param mob Mob whose name is being searched
     *
     * @return The name of the mob or {@code null} if it has no name
     *
     * @since 2.0
     */
    @Nullable
    public abstract String getMobName(@NotNull final LivingEntity mob);
}
