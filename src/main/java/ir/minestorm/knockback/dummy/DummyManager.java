package ir.minestorm.knockback.dummy;

import ir.minestorm.knockback.KnockbackSandbox;
import org.bukkit.ChatColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class DummyManager {

    private final KnockbackSandbox plugin;
    private final Map<UUID, SparringDummy> dummies = new HashMap<>();

    public DummyManager(KnockbackSandbox plugin) {
        this.plugin = plugin;

        new BukkitRunnable() {
            @Override public void run() {
                Iterator<Map.Entry<UUID, SparringDummy>> it = dummies.entrySet().iterator();
                while (it.hasNext()) {
                    Map.Entry<UUID, SparringDummy> entry = it.next();
                    SparringDummy d = entry.getValue();

                    if (!d.getOwner().isOnline()) {
                        d.despawn();
                        it.remove();
                        continue;
                    }
                    d.tick();
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    public void spawn(Player owner, DummyMode mode) {
        remove(owner);
        try {
            SparringDummy d = new SparringDummy(plugin, owner, mode);
            d.spawn();
            dummies.put(owner.getUniqueId(), d);
            owner.sendMessage(ChatColor.GREEN + "[KB] Hittable test bot spawned — "
                + ChatColor.WHITE + (mode == DummyMode.STATIC ? "Static" : "Strafe & Trade"));
        } catch (Throwable t) {
            owner.sendMessage(ChatColor.RED + "[KB] Bot spawn failed: " + t.getMessage());
            plugin.getLogger().severe("Dummy spawn error: " + t);
        }
    }

    public void remove(Player owner) {
        SparringDummy d = dummies.remove(owner.getUniqueId());
        if (d != null) d.despawn();
    }

    public void removeAll() {
        for (SparringDummy d : dummies.values()) d.despawn();
        dummies.clear();
    }

    public SparringDummy get(Player owner) {
        return dummies.get(owner.getUniqueId());
    }

    public SparringDummy findByEntity(Entity entity) {
        for (SparringDummy d : dummies.values()) {
            if (d.isEntity(entity)) return d;
        }
        return null;
    }
}
