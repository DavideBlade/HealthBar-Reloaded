package com.gmail.davideblade99.healthbar;

import com.gmail.davideblade99.healthbar.api.internal.BackendAPI;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Default API implementation
 */
public class DefaultBackendAPI extends BackendAPI {

    private final HealthBar plugin;

    public DefaultBackendAPI(@NotNull final HealthBar plugin) {
        this.plugin = plugin;
    }

    /**
     * @see BackendAPI#hasBar(LivingEntity)
     */
    @Override
    public boolean hasBar(@NotNull final LivingEntity entity) {
        return plugin.getEntityTrackerManager().hasBar(entity);
    }

    /**
     * @see BackendAPI#mobRemoveBar(LivingEntity)
     *
     * @since 2.0.8
     */
    @Override
    public void mobRemoveBar(@NotNull final LivingEntity mob) {
        plugin.getEntityTrackerManager().removeMobBar(mob);
    }

    /**
     * @see BackendAPI#getMobName(LivingEntity)
     */
    @Nullable
    @Override
    public String getMobName(@NotNull final LivingEntity mob) {
        return plugin.getEntityTrackerManager().getNameWhileHavingBar(mob);
    }
}
