package ir.minestorm.knockback;

import ir.minestorm.knockback.command.KnockbackCommand;
import ir.minestorm.knockback.command.KnockbackTestCommand;
import ir.minestorm.knockback.config.ConfigManager;
import ir.minestorm.knockback.config.ProfileManager;
import ir.minestorm.knockback.dummy.DummyManager;
import ir.minestorm.knockback.engine.CombatTracker;
import ir.minestorm.knockback.engine.KnockbackEngine;
import ir.minestorm.knockback.engine.VelocityApplier;
import ir.minestorm.knockback.gui.GUIListener;
import ir.minestorm.knockback.gui.KnockbackGUI;
import ir.minestorm.knockback.listener.CombatListener;
import ir.minestorm.knockback.listener.PlayerConnectionListener;
import ir.minestorm.knockback.listener.VelocityListener;
import ir.minestorm.knockback.net.PacketInterceptor;
import ir.minestorm.knockback.telemetry.ActionBarTelemetry;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class KnockbackSandbox extends JavaPlugin {

    private static KnockbackSandbox instance;

    private ConfigManager       configManager;
    private ProfileManager      profileManager;
    private CombatTracker       combatTracker;
    private VelocityApplier     velocityApplier;
    private KnockbackEngine     engine;
    private PacketInterceptor   packetInterceptor;
    private DummyManager        dummyManager;
    private ActionBarTelemetry  telemetry;
    private KnockbackGUI        gui;
    private KnockbackSandboxAPI api;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        configManager   = new ConfigManager(this);
        profileManager  = new ProfileManager(this);
        profileManager.load();

        combatTracker   = new CombatTracker();
        velocityApplier = new VelocityApplier();
        telemetry       = new ActionBarTelemetry();
        engine          = new KnockbackEngine(this, combatTracker, velocityApplier, telemetry);
        packetInterceptor = new PacketInterceptor(this, combatTracker);
        dummyManager    = new DummyManager(this);
        gui             = new KnockbackGUI(this);
        api             = new KnockbackSandboxAPI(this);

        Bukkit.getPluginManager().registerEvents(new CombatListener(engine),                        this);
        Bukkit.getPluginManager().registerEvents(new VelocityListener(combatTracker),               this);
        Bukkit.getPluginManager().registerEvents(new PlayerConnectionListener(packetInterceptor,
                                                     combatTracker),                                this);
        Bukkit.getPluginManager().registerEvents(new GUIListener(this, gui),                              this);

        getCommand("kb").setExecutor(new KnockbackCommand(this, gui));
        getCommand("kbtest").setExecutor(new KnockbackTestCommand(this, dummyManager));

        // Reload-safe: inject players who are already online.
        for (Player player : Bukkit.getOnlinePlayers()) {
            packetInterceptor.inject(player);
        }

        getLogger().info(
            "KnockbackSandbox enabled. Active profile: "
            + profileManager.getActiveProfileName()
        );
    }

    @Override
    public void onDisable() {
        if (packetInterceptor != null) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                packetInterceptor.uninject(player);
            }
        }

        if (dummyManager != null) {
            dummyManager.removeAll();
        }

        instance = null;
    }

    public static KnockbackSandbox get() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public ProfileManager getProfileManager() {
        return profileManager;
    }

    public CombatTracker getCombatTracker() {
        return combatTracker;
    }

    public VelocityApplier getVelocityApplier() {
        return velocityApplier;
    }

    public KnockbackEngine getEngine() {
        return engine;
    }

    public PacketInterceptor getPacketInterceptor() {
        return packetInterceptor;
    }

    public DummyManager getDummyManager() {
        return dummyManager;
    }

    public ActionBarTelemetry getTelemetry() {
        return telemetry;
    }

    public KnockbackGUI getGui() {
        return gui;
    }

    public KnockbackSandboxAPI getApi() {
        return api;
    }
}
