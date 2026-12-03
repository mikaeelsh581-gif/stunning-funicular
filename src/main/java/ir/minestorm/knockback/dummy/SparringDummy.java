package ir.minestorm.knockback.dummy;

import ir.minestorm.knockback.KnockbackSandbox;
import net.minecraft.server.v1_8_R3.EntityVillager;
import net.minecraft.server.v1_8_R3.WorldServer;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.util.Vector;

import java.util.UUID;

public final class SparringDummy {

    private final KnockbackSandbox plugin;
    private final Player owner;
    private final DummyMode mode;

    private EntityVillager handle;
    private UUID entityUUID;
    private Location centre;
    private int ticks;
    private int strafeSign = 1;

    public SparringDummy(KnockbackSandbox plugin, Player owner, DummyMode mode) {
        this.plugin = plugin;
        this.owner  = owner;
        this.mode   = mode;
    }

    public void spawn() {
        Location loc = owner.getLocation().clone()
            .add(owner.getLocation().getDirection().setY(0).normalize().multiply(3.0));
        loc.setYaw(faceYaw(loc, owner.getLocation()));
        loc.setPitch(0.0F);

        WorldServer nmsWorld = ((CraftWorld) loc.getWorld()).getHandle();

        handle = new EntityVillager(nmsWorld);
        handle.setPositionRotation(
            loc.getX(), loc.getY(), loc.getZ(),
            loc.getYaw(), loc.getPitch()
        );

        // addEntity with CUSTOM reason registers entity ID in world lookup tables.
        // This is what makes it hittable — packet-only entities lack this registration.
        boolean added = nmsWorld.addEntity(handle, CreatureSpawnEvent.SpawnReason.CUSTOM);

        if (!added || handle.dead) {
            handle = null;
            throw new IllegalStateException(
                "addEntity was rejected (another plugin may have cancelled the spawn event)");
        }

        // Configure via Bukkit API after the entity is in the world
        LivingEntity bukkit = getEntity();
        if (bukkit == null) throw new IllegalStateException("Bukkit entity is null after spawn");

        bukkit.setCustomName(ChatColor.AQUA + "KB Bot " + ChatColor.GRAY
            + "(" + mode.name() + ")");
        bukkit.setCustomNameVisible(true);
        bukkit.setMaxHealth(500.0D);
        bukkit.setHealth(500.0D);
        bukkit.setRemoveWhenFarAway(false);
        bukkit.setCanPickupItems(false);

        // Disable all AI goal selectors via NMS (setAI does not exist in 1.8 Bukkit API)
        handle.goalSelector.a.clear();
        handle.goalSelector.b.clear();
        handle.targetSelector.a.clear();
        handle.targetSelector.b.clear();

        entityUUID = bukkit.getUniqueId();
        centre     = loc.clone();
    }

    public void despawn() {
        if (handle == null) return;
        handle.die();
        handle     = null;
        entityUUID = null;
        centre     = null;
    }

    public void tick() {
        if (handle == null || handle.dead) return;

        LivingEntity entity = getEntity();
        if (entity == null) return;

        // Always reset invincibility ticks so the bot can be hit every tick
        handle.noDamageTicks = 0;

        // Restore health
        if (entity.getHealth() < entity.getMaxHealth()) {
            entity.setHealth(entity.getMaxHealth());
        }

        ticks++;

        if (mode == DummyMode.STATIC) {
            // Drift back to spawn point gently after KB settles
            if (ticks % 60 == 0
                    && entity.isOnGround()
                    && entity.getVelocity().lengthSquared() < 0.003D
                    && entity.getLocation().distanceSquared(centre) > 4.0D) {
                entity.teleport(centre);
                entity.setVelocity(new Vector());
            }
            return;
        }

        // STRAFE_AND_TRADE: lateral movement to simulate a real opponent
        if (ticks % 12 == 0) {
            strafeSign = -strafeSign;
        }

        Location botLoc = entity.getLocation();
        Vector toOwner  = owner.getLocation().toVector().subtract(botLoc.toVector()).setY(0);

        if (toOwner.lengthSquared() > 0.001D) {
            toOwner.normalize();
            Vector right = new Vector(-toOwner.getZ(), 0, toOwner.getX());
            Vector move  = right.multiply(0.14D * strafeSign);

            // Drift back toward centre if too far
            Vector toCentre = centre.toVector().subtract(botLoc.toVector()).setY(0);
            if (toCentre.lengthSquared() > 9.0D) {
                move.add(toCentre.normalize().multiply(0.08D));
            }

            entity.setVelocity(new Vector(
                move.getX(),
                entity.getVelocity().getY(),
                move.getZ()
            ));

            // Face owner
            handle.yaw = faceYaw(botLoc, owner.getLocation());
            handle.aK  = handle.yaw;
            handle.aI  = handle.yaw;
        }
    }

    private float faceYaw(Location from, Location to) {
        double dx = to.getX() - from.getX();
        double dz = to.getZ() - from.getZ();
        return (float) Math.toDegrees(Math.atan2(-dx, dz));
    }

    public LivingEntity getEntity() {
        if (handle == null || handle.dead) return null;
        org.bukkit.entity.Entity bukkit = handle.getBukkitEntity();
        return bukkit instanceof LivingEntity ? (LivingEntity) bukkit : null;
    }

    public boolean isEntity(Entity e) {
        return e != null && entityUUID != null && entityUUID.equals(e.getUniqueId());
    }

    public Player getOwner()  { return owner; }
    public DummyMode getMode(){ return mode;  }
}
