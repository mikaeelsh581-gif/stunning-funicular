package ir.minestorm.knockback.engine;

import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityVelocity;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public final class VelocityApplier {

    /**
     * For player victims: set NMS motion, send the packet immediately,
     * then clear velocityChanged so the server does not send a second packet
     * on its own update cycle. The server motion is left as-is so gravity
     * and ground collision continue normally server-side. This is the
     * established technique for eliminating the relog-KB desync.
     */
    public void applyPlayer(Player player, Vector vel) {
        Vector safe = sanitize(vel);
        EntityPlayer nms = ((CraftPlayer) player).getHandle();

        // Store current server motion
        double prevX = nms.motX;
        double prevY = nms.motY;
        double prevZ = nms.motZ;

        // Write desired velocity into NMS fields so the packet reads from them
        nms.motX = safe.getX();
        nms.motY = safe.getY();
        nms.motZ = safe.getZ();

        if (nms.motY > 0.0D) nms.fallDistance = 0.0F;

        // Send packet now
        nms.playerConnection.sendPacket(new PacketPlayOutEntityVelocity(nms));

        // Prevent the server from sending a duplicate packet this tick
        nms.velocityChanged = false;

        // Restore server-side motion
        nms.motX = prevX;
        nms.motY = prevY;
        nms.motZ = prevZ;
    }

    /**
     * For non-player entities (test bot, projectiles, etc.)
     * the server controls their motion directly — just set it.
     */
    public void applyEntity(LivingEntity entity, Vector vel) {
        entity.setVelocity(sanitize(vel));
    }

    private Vector sanitize(Vector v) {
        return new Vector(
            clamp(v.getX()),
            clamp(v.getY()),
            clamp(v.getZ())
        );
    }

    private double clamp(double d) {
        if (Double.isNaN(d) || Double.isInfinite(d)) return 0.0D;
        return Math.max(-3.9D, Math.min(3.9D, d));
    }
}
