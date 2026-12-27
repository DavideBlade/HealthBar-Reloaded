package com.gmail.davideblade99.healthbar.api;

import org.bukkit.OfflinePlayer;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Event fired when the health bar after the name of a player is hidden
 */
public class BarHideEvent extends Event {

    /**
     * Listeners of the event, as Bukkit requires
     */
    private static final HandlerList handlers = new HandlerList();

    /**
     * Player whose health bar has been hidden
     *
     * @since 2.0
     */
    private final OfflinePlayer player;

    /**
     * Creates a new instance of the event
     *
     * @param player Player whose health bar has been hidden
     */
    public BarHideEvent(@NotNull final OfflinePlayer player) {
        super(false);

        this.player = player;
    }

    /**
     * Gets the player whose health bar has been hidden.
     *
     * @return The affected player
     */
    @NotNull
    public OfflinePlayer getOfflinePlayer() {
        return player;
    }

    @NotNull
    @Override
    public final HandlerList getHandlers() {
        return handlers;
    }

    /**
     * Gets the handlers registered for {@link BarHideEvent}, as Bukkit requires of every event.
     *
     * @return List of event handlers
     *
     * @see Event
     * @see <a href="https://bukkit.fandom.com/wiki/Event_API_Reference#Creating_Custom_Events">wiki</a>
     */
    @NotNull
    public static HandlerList getHandlerList() {
        return handlers;
    }

    /**
     * {@inheritDoc}
     */
    @NotNull
    @Override
    public final String getEventName() {
        return getClass().getSimpleName();
    }
}
