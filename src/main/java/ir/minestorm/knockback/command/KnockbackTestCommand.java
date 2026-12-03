package ir.minestorm.knockback.command;

import ir.minestorm.knockback.KnockbackSandbox;
import ir.minestorm.knockback.dummy.DummyManager;
import ir.minestorm.knockback.dummy.DummyMode;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class KnockbackTestCommand implements CommandExecutor {

    private final KnockbackSandbox plugin;
    private final DummyManager dummies;

    public KnockbackTestCommand(KnockbackSandbox plugin, DummyManager dummies) {
        this.plugin  = plugin;
        this.dummies = dummies;
    }

    @Override
    public boolean onCommand(CommandSender s, Command cmd, String label, String[] args) {
        if (!(s instanceof Player)) { s.sendMessage("Players only."); return true; }
        if (!s.hasPermission("kbsandbox.test")) {
            s.sendMessage(ChatColor.RED + "No permission."); return true;
        }

        Player p = (Player) s;

        if (args.length == 0) {
            p.sendMessage(ChatColor.YELLOW + "/kbtest <static | strafe | clear>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "static":
                dummies.spawn(p, DummyMode.STATIC);
                break;
            case "strafe":
                dummies.spawn(p, DummyMode.STRAFE_AND_TRADE);
                break;
            case "clear":
                dummies.remove(p);
                p.sendMessage(ChatColor.GREEN + "[KB] Bot removed.");
                break;
            default:
                p.sendMessage(ChatColor.YELLOW + "/kbtest <static | strafe | clear>");
        }
        return true;
    }
}
