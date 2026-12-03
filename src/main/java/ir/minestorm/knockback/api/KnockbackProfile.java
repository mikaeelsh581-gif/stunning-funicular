package ir.minestorm.knockback.api;

import org.bukkit.configuration.ConfigurationSection;

public final class KnockbackProfile {

    private String name;

    public double horizontal;
    public double vertical;
    public double sprintHorizontal;
    public double sprintVertical;
    public double wtapHorizontal;
    public double wtapVertical;
    public double zestHorizontal;
    public double zestVertical;
    public double zestAttackerDamping;
    public double airHorizontal;
    public double airVertical;

    public KnockbackProfile(String name) {
        this.name = name;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public static KnockbackProfile fromSection(String name, ConfigurationSection s) {
        KnockbackProfile p = new KnockbackProfile(name);
        p.horizontal           = s.getDouble("horizontal",            0.350);
        p.vertical             = s.getDouble("vertical",              0.350);
        p.sprintHorizontal     = s.getDouble("sprint-horizontal",     0.365);
        p.sprintVertical       = s.getDouble("sprint-vertical",       0.350);
        p.wtapHorizontal       = s.getDouble("wtap-horizontal",       0.385);
        p.wtapVertical         = s.getDouble("wtap-vertical",         0.355);
        p.zestHorizontal       = s.getDouble("zest-horizontal",       0.405);
        p.zestVertical         = s.getDouble("zest-vertical",         0.360);
        p.zestAttackerDamping  = s.getDouble("zest-attacker-damping", 0.600);
        p.airHorizontal        = s.getDouble("air-horizontal",        0.340);
        p.airVertical          = s.getDouble("air-vertical",          0.330);
        return p;
    }

    public void writeTo(ConfigurationSection s) {
        s.set("horizontal",            horizontal);
        s.set("vertical",              vertical);
        s.set("sprint-horizontal",     sprintHorizontal);
        s.set("sprint-vertical",       sprintVertical);
        s.set("wtap-horizontal",       wtapHorizontal);
        s.set("wtap-vertical",         wtapVertical);
        s.set("zest-horizontal",       zestHorizontal);
        s.set("zest-vertical",         zestVertical);
        s.set("zest-attacker-damping", zestAttackerDamping);
        s.set("air-horizontal",        airHorizontal);
        s.set("air-vertical",          airVertical);
    }
}
