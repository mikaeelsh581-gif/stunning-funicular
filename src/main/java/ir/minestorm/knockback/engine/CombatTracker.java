package ir.minestorm.knockback.engine;

import ir.minestorm.knockback.api.HitType;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class CombatTracker {

    private final Map<UUID, PlayerCombatState> states = new HashMap<>();

    public PlayerCombatState get(Player p) {
        return states.computeIfAbsent(p.getUniqueId(), id -> new PlayerCombatState());
    }

    public void remove(Player p) {
        states.remove(p.getUniqueId());
    }

    public HitType getLastHitType(Player p) {
        PlayerCombatState s = states.get(p.getUniqueId());
        return s == null ? HitType.NORMAL : s.lastHitType;
    }
}
