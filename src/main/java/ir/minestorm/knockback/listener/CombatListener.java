package ir.minestorm.knockback.listener;

import ir.minestorm.knockback.engine.KnockbackEngine;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class CombatListener implements Listener {

    private final KnockbackEngine engine;

    public CombatListener(KnockbackEngine engine) {
        this.engine = engine;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof LivingEntity)) return;
        engine.handle(e.getDamager(), (LivingEntity) e.getEntity());
    }
}
