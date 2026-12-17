package hu.joci12_.mentorud;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class PlayerDeath implements Listener {

    private final Main plugin;

    public PlayerDeath(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        PlayerInventory inventory = player.getInventory();
        ItemStack template = plugin.createSaveRod(null, null);

        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack current = inventory.getItem(slot);
            if (current != null && current.isSimilar(template)) {
                if (current.getAmount() > 1) {
                    current.setAmount(current.getAmount() - 1);
                } else {
                    inventory.setItem(slot, null);
                }

                event.setKeepInventory(true);
                event.getDrops().clear();
                event.setKeepLevel(true);
                event.setDroppedExp(0);

                String message = plugin.getConfig().getString("savemessage", "&aA mentőrúd megmentette a tárgyaidat!");
                player.sendMessage(plugin.translateColor(message));
                return;
            }
        }
    }
}