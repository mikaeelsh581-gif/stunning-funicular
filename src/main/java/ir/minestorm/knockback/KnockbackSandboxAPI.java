package ir.minestorm.knockback;

import ir.minestorm.knockback.api.HitType;
import ir.minestorm.knockback.api.KnockbackProfile;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

/**
 * Obtain via: KnockbackSandbox.get().getApi()
 */
public final class KnockbackSandboxAPI {

    private final KnockbackSandbox plugin;

    public KnockbackSandboxAPI(KnockbackSandbox plugin) {
        this.plugin = plugin;
    }

    public KnockbackProfile getActiveProfile() {
        return plugin.getProfileManager().getActiveProfile();
    }

    public void setActiveProfile(String name) {
        plugin.getProfileManager().setActive(name);
    }

    public HitType getLastHitType(Player player) {
        return plugin.getCombatTracker().getLastHitType(player);
    }

    public void applyVelocityToPlayer(Player target, Vector vel) {
        plugin.getVelocityApplier().applyPlayer(target, vel);
    }

    public void applyVelocityToEntity(LivingEntity target, Vector vel) {
        plugin.getVelocityApplier().applyEntity(target, vel);
    }
}
