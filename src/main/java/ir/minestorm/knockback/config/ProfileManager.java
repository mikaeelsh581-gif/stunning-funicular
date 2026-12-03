package ir.minestorm.knockback.config;

import ir.minestorm.knockback.KnockbackSandbox;
import ir.minestorm.knockback.api.KnockbackProfile;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class ProfileManager {

    private final KnockbackSandbox plugin;
    private final File file;
    private FileConfiguration yaml;
    private final Map<String, KnockbackProfile> profiles = new LinkedHashMap<>();
    private String activeName;

    public ProfileManager(KnockbackSandbox plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "profiles.yml");
    }

    public void load() {
        if (!file.exists()) {
            plugin.saveResource("profiles.yml", false);
        }
        yaml = YamlConfiguration.loadConfiguration(file);
        profiles.clear();

        ConfigurationSection root = yaml.getConfigurationSection("profiles");
        if (root != null) {
            for (String key : root.getKeys(false)) {
                ConfigurationSection s = root.getConfigurationSection(key);
                if (s != null) profiles.put(key, KnockbackProfile.fromSection(key, s));
            }
        }

        activeName = plugin.getConfig().getString("active-profile", "carbon-pvp");
        if (!profiles.containsKey(activeName) && !profiles.isEmpty()) {
            activeName = profiles.keySet().iterator().next();
        }
    }

    public void save() {
        yaml.set("profiles", null);
        ConfigurationSection root = yaml.createSection("profiles");
        for (Map.Entry<String, KnockbackProfile> e : profiles.entrySet()) {
            e.getValue().writeTo(root.createSection(e.getKey()));
        }
        try {
            yaml.save(file);
        } catch (IOException ex) {
            plugin.getLogger().severe("Failed to save profiles.yml: " + ex.getMessage());
        }
    }

    public KnockbackProfile getActiveProfile()   { return profiles.get(activeName); }
    public String          getActiveProfileName(){ return activeName; }
    public Set<String>     names()               { return profiles.keySet(); }
    public KnockbackProfile get(String n)         { return profiles.get(n); }

    public boolean setActive(String name) {
        if (!profiles.containsKey(name)) return false;
        activeName = name;
        plugin.getConfig().set("active-profile", name);
        plugin.saveConfig();
        return true;
    }
}
