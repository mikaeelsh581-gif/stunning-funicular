package ir.minestorm.knockback.config;

import ir.minestorm.knockback.KnockbackSandbox;
import org.bukkit.configuration.file.FileConfiguration;

public final class ConfigManager {

    private final KnockbackSandbox plugin;

    public ConfigManager(KnockbackSandbox plugin) {
        this.plugin = plugin;
    }

    private FileConfiguration c() { return plugin.getConfig(); }

    public boolean cancelNativeVelocity()       { return c().getBoolean("engine.cancel-native-velocity", true); }
    public int     hitDelayTicks()              { return c().getInt("engine.hit-delay-ticks", 10); }
    public double  friction()                   { return c().getDouble("engine.friction", 2.0); }
    public double  verticalCap()                { return c().getDouble("engine.vertical-cap", 0.40); }
    public double  extraHorizontal()            { return c().getDouble("engine.extra-horizontal", 0.425); }
    public double  extraVertical()              { return c().getDouble("engine.extra-vertical", 0.085); }
    public double  attackerSlowdown()           { return c().getDouble("engine.attacker-slowdown", 0.60); }
    public double  heightLimitY()               { return c().getDouble("engine.height-limit-y", 1.4); }
    public double  heightVerticalMultiplier()   { return c().getDouble("engine.height-vertical-multiplier", 1.08); }

    public long    sprintResetWindowMs()        { return c().getLong("detection.sprint-reset-window-ms", 300L); }
    public long    zestTapWindowMs()            { return c().getLong("detection.zest-tap-window-ms", 180L); }

    public double  projectileHorizontal()       { return c().getDouble("projectile.horizontal", 0.35); }
    public double  projectileVertical()         { return c().getDouble("projectile.vertical", 0.35); }
    public double  punchPerLevel()              { return c().getDouble("projectile.punch-per-level", 0.425); }
    public double  knockbackPerLevel()          { return c().getDouble("enchantments.knockback-per-level", 0.425); }

    public String  guiTitle()                   { return c().getString("gui.title", "&8KnockbackSandbox"); }
    public double  stepMain()                   { return c().getDouble("gui.step-main", 0.02); }
    public double  stepShift()                  { return c().getDouble("gui.step-shift", 0.005); }
    public int     stepTick()                   { return c().getInt("gui.step-tick", 1); }
    public int     stepMsMain()                 { return c().getInt("gui.step-ms-main", 10); }
    public int     stepMsShift()                { return c().getInt("gui.step-ms-shift", 5); }

    public void reload() { plugin.reloadConfig(); }
}
