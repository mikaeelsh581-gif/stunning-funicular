package ir.minestorm.knockback.engine;

import ir.minestorm.knockback.KnockbackSandbox;
import ir.minestorm.knockback.api.HitType;
import ir.minestorm.knockback.api.KnockbackProfile;
import ir.minestorm.knockback.config.ConfigManager;
import ir.minestorm.knockback.dummy.SparringDummy;
import ir.minestorm.knockback.telemetry.ActionBarTelemetry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.ItemStack;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

public final class KnockbackEngine {

    private static final double EPSILON = 1.0E-5D;

    private final KnockbackSandbox plugin;
    private final CombatTracker tracker;
    private final VelocityApplier velocity;
    private final ActionBarTelemetry telemetry;

    public KnockbackEngine(KnockbackSandbox plugin, CombatTracker tracker,
                           VelocityApplier velocity, ActionBarTelemetry telemetry) {
        this.plugin   = plugin;
        this.tracker  = tracker;
        this.velocity = velocity;
        this.telemetry = telemetry;
    }

    public void handle(Entity rawDamager, LivingEntity victim) {
        if (victim == null || victim.isDead()) return;

        ConfigManager cfg   = plugin.getConfigManager();
        KnockbackProfile prof = plugin.getProfileManager().getActiveProfile();
        if (prof == null) return;

        Player attacker = resolvePlayer(rawDamager);
        boolean isProjectile = rawDamager instanceof Projectile;

        // --- Classify hit and pick base values ---
        HitType type;
        double h, v;
        int extraStages = 0;  // how many times to apply the extra-KB stage

        if (isProjectile) {
            type = HitType.PROJECTILE;
            h    = cfg.projectileHorizontal();
            v    = cfg.projectileVertical();
            extraStages = getPunchLevel((Projectile) rawDamager);
        } else if (attacker != null) {
            type = classifyHit(attacker, cfg);

            switch (type) {
                case ZEST:
                    h = prof.zestHorizontal;
                    v = prof.zestVertical;
                    extraStages = 1;
                    break;
                case WTAP:
                    h = prof.wtapHorizontal;
                    v = prof.wtapVertical;
                    extraStages = 1;
                    break;
                case SPRINT:
                    h = prof.sprintHorizontal;
                    v = prof.sprintVertical;
                    extraStages = 1;
                    break;
                case AIR:
                    h = prof.airHorizontal;
                    v = prof.airVertical;
                    break;
                default: // NORMAL
                    h = prof.horizontal;
                    v = prof.vertical;
                    break;
            }

            // Knockback enchantment adds extra stages
            extraStages += getKnockbackLevel(attacker);

        } else {
            type = HitType.NORMAL;
            h    = prof.horizontal;
            v    = prof.vertical;
        }

        // Airborne victim override
        if (!victim.isOnGround() && type != HitType.PROJECTILE) {
            h = prof.airHorizontal;
            v = prof.airVertical;
            if (type == HitType.NORMAL) type = HitType.AIR;
        }

        // Altitude advantage multiplier
        if (attacker != null) {
            double dy = attacker.getLocation().getY() - victim.getLocation().getY();
            if (dy > cfg.heightLimitY()) {
                v *= cfg.heightVerticalMultiplier();
            }
        }

        // --- Direction ---
        Vector dir = computeDirection(attacker, rawDamager, victim);

        // --- Two-stage formula ---
        Vector current = victim.getVelocity();
        double friction = cfg.friction() <= 0.0D ? 2.0D : cfg.friction();

        // Stage 1: attenuate existing motion + add base displacement
        double rx = current.getX() / friction + dir.getX() * h;
        double ry = current.getY() / friction + v;
        double rz = current.getZ() / friction + dir.getZ() * h;
        ry = Math.min(ry, cfg.verticalCap());

        // Stage 2: extra per sprint-reset / enchant level
        for (int i = 0; i < extraStages; i++) {
            double eH = isProjectile ? cfg.punchPerLevel() : cfg.extraHorizontal();
            double eV = isProjectile ? 0.0D               : cfg.extraVertical();
            rx += dir.getX() * eH;
            rz += dir.getZ() * eH;
            ry += eV;
            ry = Math.min(ry, cfg.verticalCap());
        }

        Vector output = new Vector(rx, ry, rz);

        // Set hit cooldown
        victim.setNoDamageTicks(cfg.hitDelayTicks());

        // Apply and telemetry
        if (victim instanceof Player) {
            Player pVictim = (Player) victim;
            PlayerCombatState st = tracker.get(pVictim);
            st.customVelocityTick = cfg.cancelNativeVelocity();
            st.lastHitType = type;
            velocity.applyPlayer(pVictim, output);
            sendTelemetry(pVictim, type, output, attacker, cfg.hitDelayTicks());
        } else {
            // Server-side entity (test bot)
            velocity.applyEntity(victim, output);
            SparringDummy dummy = plugin.getDummyManager().findByEntity(victim);
            if (dummy != null) {
                sendTelemetry(dummy.getOwner(), type, output, attacker, cfg.hitDelayTicks());
            }
        }

        // Slow attacker on extra-KB hits (zest/wtap/sprint/enchant)
        if (attacker != null && extraStages > 0) {
            double damp = type == HitType.ZEST
                ? prof.zestAttackerDamping
                : cfg.attackerSlowdown();
            Vector av = attacker.getVelocity();
            attacker.setVelocity(new Vector(av.getX() * damp, av.getY(), av.getZ() * damp));
        }
    }

    // -------------------------------------------------------------------------

    private HitType classifyHit(Player attacker, ConfigManager cfg) {
        PlayerCombatState s = tracker.get(attacker);
        long now = System.currentTimeMillis();

        long sprintResetAge = now - s.lastSprintStopMs;
        long strafeFlipAge  = now - s.lastStrafeFlipMs;

        boolean freshSprintReset =
            s.lastSprintStopMs > 0L
            && sprintResetAge >= 0L
            && sprintResetAge <= cfg.sprintResetWindowMs();

        boolean freshStrafeFlip =
            s.lastStrafeFlipMs > 0L
            && strafeFlipAge >= 0L
            && strafeFlipAge <= cfg.zestTapWindowMs();

        s.lastAttackMs = now;

        if (freshSprintReset && freshStrafeFlip && sprintResetAge <= cfg.zestTapWindowMs()) {
            return HitType.ZEST;
        }
        if (freshSprintReset) {
            return HitType.WTAP;
        }
        // Also check Bukkit-side isSprinting as fallback for server-authoritative sprint
        if (s.sprinting || attacker.isSprinting()) {
            return HitType.SPRINT;
        }
        if (!attacker.isOnGround()) {
            return HitType.AIR;
        }
        return HitType.NORMAL;
    }

    private Vector computeDirection(Player attacker, Entity rawDamager, LivingEntity victim) {
        double dx, dz;

        if (attacker != null) {
            // Blend 50% displacement + 50% attacker look direction
            double dispX = victim.getLocation().getX() - attacker.getLocation().getX();
            double dispZ = victim.getLocation().getZ() - attacker.getLocation().getZ();

            double mag = Math.sqrt(dispX * dispX + dispZ * dispZ);
            if (mag > EPSILON) { dispX /= mag; dispZ /= mag; }

            double yaw = Math.toRadians(attacker.getLocation().getYaw());
            double lookX = -Math.sin(yaw);
            double lookZ =  Math.cos(yaw);

            dx = dispX * 0.5D + lookX * 0.5D;
            dz = dispZ * 0.5D + lookZ * 0.5D;
        } else if (rawDamager instanceof Projectile) {
            Vector pv = rawDamager.getVelocity();
            dx = pv.getX();
            dz = pv.getZ();
        } else {
            Vector fd = victim.getLocation().getDirection();
            dx = fd.getX();
            dz = fd.getZ();
        }

        double m = Math.sqrt(dx * dx + dz * dz);
        if (m < EPSILON) return new Vector(0, 0, 1);
        return new Vector(dx / m, 0.0D, dz / m);
    }

    private Player resolvePlayer(Entity e) {
        if (e instanceof Player) return (Player) e;
        if (e instanceof Projectile) {
            ProjectileSource src = ((Projectile) e).getShooter();
            if (src instanceof Player) return (Player) src;
        }
        return null;
    }

    private int getKnockbackLevel(Player p) {
        ItemStack item = p.getItemInHand();
        return item == null ? 0 : item.getEnchantmentLevel(Enchantment.KNOCKBACK);
    }

    private int getPunchLevel(Projectile proj) {
        ProjectileSource src = proj.getShooter();
        if (!(src instanceof Player)) return 0;
        ItemStack bow = ((Player) src).getItemInHand();
        return bow == null ? 0 : bow.getEnchantmentLevel(Enchantment.ARROW_KNOCKBACK);
    }

    private void sendTelemetry(Player viewer, HitType type, Vector output,
                               Player attacker, int delay) {
        double hVel = Math.sqrt(output.getX() * output.getX() + output.getZ() * output.getZ());
        int windowMs = 0;
        if (attacker != null) {
            PlayerCombatState s = tracker.get(attacker);
            if (s.lastSprintStopMs > 0L) {
                windowMs = (int) Math.max(0L, System.currentTimeMillis() - s.lastSprintStopMs);
            }
        }
        telemetry.record(viewer, type, hVel, output.getY(), windowMs, delay);
    }
}
