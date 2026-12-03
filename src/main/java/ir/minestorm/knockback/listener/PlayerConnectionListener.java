package ir.minestorm.knockback.listener;

import ir.minestorm.knockback.engine.CombatTracker;
import ir.minestorm.knockback.net.PacketInterceptor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class PlayerConnectionListener implements Listener {

    private final PacketInterceptor interceptor;
    private final CombatTracker tracker;

    public PlayerConnectionListener(PacketInterceptor interceptor, CombatTracker tracker) {
        this.interceptor = interceptor;
        this.tracker     = tracker;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent e) {
        interceptor.inject(e.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent e) {
        interceptor.uninject(e.getPlayer());
        tracker.remove(e.getPlayer());
    }
}
