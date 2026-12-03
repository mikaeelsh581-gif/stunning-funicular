package ir.minestorm.knockback.listener;

import ir.minestorm.knockback.engine.CombatTracker;
import ir.minestorm.knockback.engine.PlayerCombatState;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerVelocityEvent;

public final class VelocityListener implements Listener {

    private final CombatTracker tracker;

    public VelocityListener(CombatTracker tracker) {
        this.tracker = tracker;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onVelocity(PlayerVelocityEvent e) {
        PlayerCombatState s = tracker.get(e.getPlayer());
        if (s.customVelocityTick) {
            e.setCancelled(true);
            s.customVelocityTick = false;
        }
    }
}
