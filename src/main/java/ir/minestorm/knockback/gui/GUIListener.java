package ir.minestorm.knockback.gui;

import ir.minestorm.knockback.KnockbackSandbox;
import ir.minestorm.knockback.api.KnockbackProfile;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;

public final class GUIListener implements Listener {

    private final KnockbackSandbox plugin;
    private final KnockbackGUI gui;

    public GUIListener(KnockbackSandbox plugin, KnockbackGUI gui) {
        this.plugin = plugin;
        this.gui    = gui;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (e.getView() == null || e.getView().getTitle() == null) return;
        if (!ChatColor.stripColor(e.getView().getTitle())
                .equals(ChatColor.stripColor(gui.title()))) return;

        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player)) return;

        Player p   = (Player) e.getWhoClicked();
        int slot   = e.getRawSlot();
        if (slot < 0 || slot >= KnockbackGUI.SIZE) return;

        // Profile switcher
        for (java.util.Map.Entry<String, Integer> pe : gui.getProfileSlots().entrySet()) {
            if (pe.getValue() == slot) {
                if (plugin.getProfileManager().setActive(pe.getKey())) {
                    p.sendMessage(ChatColor.GREEN + "[KB] Active profile: " + pe.getKey());
                    gui.open(p);
                }
                return;
            }
        }

        if (slot == 49) {
            plugin.getProfileManager().save();
            plugin.saveConfig();
            p.sendMessage(ChatColor.GREEN + "[KB] Saved.");
            return;
        }
        if (slot == 48) {
            plugin.reloadConfig();
            plugin.getProfileManager().load();
            p.sendMessage(ChatColor.YELLOW + "[KB] Reloaded.");
            gui.open(p);
            return;
        }
        if (slot == 50) {
            p.closeInventory();
            return;
        }

        // Field tile click
        String key = gui.getFieldSlots().get(slot);
        if (key == null) return;

        KnockbackProfile prof = plugin.getProfileManager().getActiveProfile();
        boolean shift = e.getClick() == ClickType.SHIFT_LEFT
                     || e.getClick() == ClickType.SHIFT_RIGHT;
        boolean inc   = e.getClick() == ClickType.LEFT
                     || e.getClick() == ClickType.SHIFT_LEFT;

        double step = gui.stepFor(key, shift);
        double next = gui.readField(prof, key) + (inc ? step : -step);
        gui.writeField(prof, key, next);
        gui.open(p);
    }
}
