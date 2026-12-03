package ir.minestorm.knockback.net;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import ir.minestorm.knockback.KnockbackSandbox;
import ir.minestorm.knockback.engine.CombatTracker;
import ir.minestorm.knockback.engine.PlayerCombatState;
import net.minecraft.server.v1_8_R3.PacketPlayInEntityAction;
import net.minecraft.server.v1_8_R3.PacketPlayInFlying;
import net.minecraft.server.v1_8_R3.PacketPlayInUseEntity;
import org.bukkit.entity.Player;

public final class PacketChannelHandler extends ChannelDuplexHandler {

    private final KnockbackSandbox plugin;
    private final CombatTracker tracker;
    private final Player player;

    // Position tracking for strafe-flip detection
    private double lastX = Double.NaN;
    private double lastZ = Double.NaN;
    private double prevDx = 0.0D;
    private double prevDz = 0.0D;

    public PacketChannelHandler(KnockbackSandbox plugin, CombatTracker tracker, Player player) {
        this.plugin  = plugin;
        this.tracker = tracker;
        this.player  = player;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        try {
            if (msg instanceof PacketPlayInEntityAction) {
                handleAction((PacketPlayInEntityAction) msg);
            } else if (msg instanceof PacketPlayInFlying) {
                handleFlying((PacketPlayInFlying) msg);
            } else if (msg instanceof PacketPlayInUseEntity) {
                handleUseEntity((PacketPlayInUseEntity) msg);
            }
        } catch (Throwable t) {
            plugin.getLogger().fine("PacketChannelHandler error [" + player.getName() + "]: " + t.getMessage());
        }
        super.channelRead(ctx, msg);
    }

    private void handleAction(PacketPlayInEntityAction pkt) {
        PacketPlayInEntityAction.EnumPlayerAction action = pkt.b();
        if (action == null) return;

        PlayerCombatState s = tracker.get(player);
        long now = System.currentTimeMillis();

        switch (action) {
            case START_SPRINTING:
                if (!s.sprinting) {
                    s.sprinting = true;
                    s.lastSprintStartMs = now;
                }
                break;
            case STOP_SPRINTING:
                if (s.sprinting) {
                    s.sprinting = false;
                    s.lastSprintStopMs = now;
                }
                break;
            default:
                break;
        }
    }

    private void handleUseEntity(PacketPlayInUseEntity pkt) {
        // Record attack timestamp for window calculations; actual damage stays on main thread
        if (pkt.a() == PacketPlayInUseEntity.EnumEntityUseAction.ATTACK) {
            tracker.get(player).lastAttackMs = System.currentTimeMillis();
        }
    }

    private void handleFlying(PacketPlayInFlying pkt) {
        // g() = hasPos flag in 1.8.8 R3
        if (!pkt.g()) return;

        double x = pkt.a();
        double z = pkt.c();

        if (Double.isNaN(lastX)) {
            lastX = x;
            lastZ = z;
            return;
        }

        double dx = x - lastX;
        double dz = z - lastZ;
        lastX = x;
        lastZ = z;

        // Ignore sub-threshold jitter
        double moveSq = dx * dx + dz * dz;
        if (moveSq < 0.000225D) return;

        // Detect lateral direction reversal via 2D cross product
        // cross(prev, curr) = prevDx*dz - prevDz*dx
        // A sign flip means the player changed lateral direction
        if (prevDx != 0.0D || prevDz != 0.0D) {
            double cross = prevDx * dz - prevDz * dx;
            double prevCross = prevDx * prevDz; // used only for sign; computed fresh below
            // Simpler: compare sign of current cross with same formula one step back
            // We store the previous cross value to compare
        }

        // Compute cross product of consecutive movement vectors
        double cross = prevDx * dz - prevDz * dx;

        if ((prevDx != 0.0D || prevDz != 0.0D) && Math.abs(cross) > 0.0004D) {
            // Positive cross = counter-clockwise turn, negative = clockwise
            // A sign change compared to the previous cross indicates reversal
            PlayerCombatState s = tracker.get(player);
            byte newSign = (byte) (cross > 0.0D ? 1 : -1);
            if (s.lastStrafeSign != 0 && newSign != s.lastStrafeSign) {
                s.lastStrafeFlipMs = System.currentTimeMillis();
            }
            s.lastStrafeSign = newSign;
        }

        prevDx = dx;
        prevDz = dz;
    }
}
