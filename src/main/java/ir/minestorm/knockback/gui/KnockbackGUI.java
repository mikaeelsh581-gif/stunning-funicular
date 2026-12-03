package ir.minestorm.knockback.gui;

import ir.minestorm.knockback.KnockbackSandbox;
import ir.minestorm.knockback.api.KnockbackProfile;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public final class KnockbackGUI {

    public static final int SIZE = 54;

    private final KnockbackSandbox plugin;
    // slot -> config key
    private final LinkedHashMap<Integer, String> fieldSlots = new LinkedHashMap<>();
    // profile name -> slot
    private final LinkedHashMap<String, Integer> profileSlots = new LinkedHashMap<>();

    public KnockbackGUI(KnockbackSandbox plugin) {
        this.plugin = plugin;

        fieldSlots.put(10, "horizontal");
        fieldSlots.put(11, "vertical");
        fieldSlots.put(12, "sprint-horizontal");
        fieldSlots.put(13, "sprint-vertical");
        fieldSlots.put(14, "wtap-horizontal");
        fieldSlots.put(15, "wtap-vertical");
        fieldSlots.put(16, "zest-horizontal");
        fieldSlots.put(19, "zest-vertical");
        fieldSlots.put(20, "zest-attacker-damping");
        fieldSlots.put(21, "air-horizontal");
        fieldSlots.put(22, "air-vertical");
        fieldSlots.put(23, "friction");
        fieldSlots.put(24, "vertical-cap");
        fieldSlots.put(25, "extra-horizontal");
        fieldSlots.put(28, "extra-vertical");
        fieldSlots.put(29, "height-limit-y");
        fieldSlots.put(30, "height-vertical-multiplier");
        fieldSlots.put(31, "hit-delay-ticks");
        fieldSlots.put(32, "sprint-reset-window-ms");
        fieldSlots.put(33, "zest-tap-window-ms");
    }

    public String title() {
        return ChatColor.translateAlternateColorCodes('&', plugin.getConfigManager().guiTitle());
    }

    public void open(Player p) {
        Inventory inv = Bukkit.createInventory(null, SIZE, title());
        KnockbackProfile prof = plugin.getProfileManager().getActiveProfile();

        // Row 0: profile switcher
        profileSlots.clear();
        int col = 0;
        for (String name : plugin.getProfileManager().names()) {
            if (col > 8) break;
            boolean active = name.equals(plugin.getProfileManager().getActiveProfileName());
            inv.setItem(col, item(
                active ? Material.EMERALD_BLOCK : Material.BOOK,
                (active ? ChatColor.GREEN : ChatColor.YELLOW) + name,
                ChatColor.GRAY + "Click to activate"
            ));
            profileSlots.put(name, col++);
        }

        // Field tiles
        for (Map.Entry<Integer, String> e : fieldSlots.entrySet()) {
            String key = e.getValue();
            double val = readField(prof, key);
            inv.setItem(e.getKey(), item(
                iconFor(key),
                ChatColor.AQUA + key,
                ChatColor.GRAY + "Value: " + ChatColor.WHITE + fmt(key, val),
                ChatColor.DARK_GRAY + "Left +  Right -  Shift=fine"
            ));
        }

        // Bottom row controls
        inv.setItem(49, item(Material.ANVIL,   ChatColor.GREEN  + "Save",   ChatColor.GRAY + "Write to profiles.yml"));
        inv.setItem(48, item(Material.PAPER,   ChatColor.YELLOW + "Reload", ChatColor.GRAY + "Reload all config"));
        inv.setItem(50, item(Material.BARRIER, ChatColor.RED    + "Close"));

        p.openInventory(inv);
    }

    public Map<Integer, String> getFieldSlots()     { return fieldSlots;   }
    public Map<String, Integer> getProfileSlots()   { return profileSlots; }

    public double readField(KnockbackProfile prof, String key) {
        switch (key) {
            case "horizontal":               return prof.horizontal;
            case "vertical":                 return prof.vertical;
            case "sprint-horizontal":        return prof.sprintHorizontal;
            case "sprint-vertical":          return prof.sprintVertical;
            case "wtap-horizontal":          return prof.wtapHorizontal;
            case "wtap-vertical":            return prof.wtapVertical;
            case "zest-horizontal":          return prof.zestHorizontal;
            case "zest-vertical":            return prof.zestVertical;
            case "zest-attacker-damping":    return prof.zestAttackerDamping;
            case "air-horizontal":           return prof.airHorizontal;
            case "air-vertical":             return prof.airVertical;
            case "friction":                 return plugin.getConfig().getDouble("engine.friction");
            case "vertical-cap":             return plugin.getConfig().getDouble("engine.vertical-cap");
            case "extra-horizontal":         return plugin.getConfig().getDouble("engine.extra-horizontal");
            case "extra-vertical":           return plugin.getConfig().getDouble("engine.extra-vertical");
            case "height-limit-y":           return plugin.getConfig().getDouble("engine.height-limit-y");
            case "height-vertical-multiplier":return plugin.getConfig().getDouble("engine.height-vertical-multiplier");
            case "hit-delay-ticks":          return plugin.getConfig().getInt("engine.hit-delay-ticks");
            case "sprint-reset-window-ms":   return plugin.getConfig().getLong("detection.sprint-reset-window-ms");
            case "zest-tap-window-ms":       return plugin.getConfig().getLong("detection.zest-tap-window-ms");
            default: return 0;
        }
    }

    public void writeField(KnockbackProfile prof, String key, double val) {
        switch (key) {
            case "horizontal":               prof.horizontal = val; break;
            case "vertical":                 prof.vertical = val; break;
            case "sprint-horizontal":        prof.sprintHorizontal = val; break;
            case "sprint-vertical":          prof.sprintVertical = val; break;
            case "wtap-horizontal":          prof.wtapHorizontal = val; break;
            case "wtap-vertical":            prof.wtapVertical = val; break;
            case "zest-horizontal":          prof.zestHorizontal = val; break;
            case "zest-vertical":            prof.zestVertical = val; break;
            case "zest-attacker-damping":    prof.zestAttackerDamping = val; break;
            case "air-horizontal":           prof.airHorizontal = val; break;
            case "air-vertical":             prof.airVertical = val; break;
            case "friction":                 plugin.getConfig().set("engine.friction", val); break;
            case "vertical-cap":             plugin.getConfig().set("engine.vertical-cap", val); break;
            case "extra-horizontal":         plugin.getConfig().set("engine.extra-horizontal", val); break;
            case "extra-vertical":           plugin.getConfig().set("engine.extra-vertical", val); break;
            case "height-limit-y":           plugin.getConfig().set("engine.height-limit-y", val); break;
            case "height-vertical-multiplier":plugin.getConfig().set("engine.height-vertical-multiplier", val); break;
            case "hit-delay-ticks":          plugin.getConfig().set("engine.hit-delay-ticks", (int) Math.max(0, val)); break;
            case "sprint-reset-window-ms":   plugin.getConfig().set("detection.sprint-reset-window-ms", (long) Math.max(0, val)); break;
            case "zest-tap-window-ms":       plugin.getConfig().set("detection.zest-tap-window-ms", (long) Math.max(0, val)); break;
        }
    }

    public double stepFor(String key, boolean shift) {
        if (key.endsWith("-ms"))    return shift ? plugin.getConfigManager().stepMsShift() : plugin.getConfigManager().stepMsMain();
        if (key.endsWith("-ticks")) return plugin.getConfigManager().stepTick();
        return shift ? plugin.getConfigManager().stepShift() : plugin.getConfigManager().stepMain();
    }

    public String fmt(String key, double val) {
        if (key.endsWith("-ms") || key.endsWith("-ticks")) return String.valueOf((long) val);
        return String.format("%.3f", val);
    }

    private Material iconFor(String key) {
        if (key.startsWith("zest"))            return Material.BLAZE_POWDER;
        if (key.startsWith("wtap"))            return Material.FEATHER;
        if (key.startsWith("sprint"))          return Material.SUGAR;
        if (key.startsWith("air"))             return Material.GHAST_TEAR;
        if (key.contains("height") || key.equals("vertical-cap")) return Material.LADDER;
        if (key.endsWith("-ms") || key.endsWith("-ticks")) return Material.WATCH;
        if (key.equals("friction"))            return Material.ICE;
        if (key.startsWith("extra"))           return Material.NETHER_STAR;
        return Material.IRON_SWORD;
    }

    private ItemStack item(Material mat, String name, String... lore) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        meta.setDisplayName(name);
        if (lore.length > 0) meta.setLore(Arrays.asList(lore));
        it.setItemMeta(meta);
        return it;
    }
}
