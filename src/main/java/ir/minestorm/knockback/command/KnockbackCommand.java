package ir.minestorm.knockback.command;

import ir.minestorm.knockback.KnockbackSandbox;
import ir.minestorm.knockback.gui.KnockbackGUI;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class KnockbackCommand implements CommandExecutor {

    private final KnockbackSandbox plugin;
    private final KnockbackGUI gui;

    public KnockbackCommand(KnockbackSandbox plugin, KnockbackGUI gui) {
        this.plugin = plugin;
        this.gui    = gui;
    }

    @Override
    public boolean onCommand(CommandSender s, Command cmd, String label, String[] args) {
        if (!s.hasPermission("kbsandbox.admin")) {
            s.sendMessage(ChatColor.RED + "No permission."); return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("gui")) {
            if (!(s instanceof Player)) { s.sendMessage("Players only."); return true; }
            gui.open((Player) s);
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            plugin.getProfileManager().load();
            s.sendMessage(ChatColor.GREEN + "[KB] Reloaded config and profiles.");
            return true;
        }

        if (args[0].equalsIgnoreCase("profile") && args.length >= 2) {
            if (plugin.getProfileManager().setActive(args[1])) {
                s.sendMessage(ChatColor.GREEN + "[KB] Profile set: " + args[1]);
            } else {
                s.sendMessage(ChatColor.RED + "Unknown profile. Available: "
                    + plugin.getProfileManager().names());
            }
            return true;
        }

        s.sendMessage(ChatColor.YELLOW + "Usage: /kb [gui | profile <name> | reload]");
        return true;
    }
}
