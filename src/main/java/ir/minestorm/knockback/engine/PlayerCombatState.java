package ir.minestorm.knockback.engine;

import ir.minestorm.knockback.api.HitType;

public final class PlayerCombatState {

    public volatile boolean sprinting         = false;
    public volatile long    lastSprintStartMs = 0L;
    public volatile long    lastSprintStopMs  = 0L;
    public volatile long    lastStrafeFlipMs  = 0L;
    public volatile byte    lastStrafeSign    = 0;
    public volatile long    lastAttackMs      = 0L;
    public volatile boolean customVelocityTick= false;
    public volatile HitType lastHitType       = HitType.NORMAL;
}
