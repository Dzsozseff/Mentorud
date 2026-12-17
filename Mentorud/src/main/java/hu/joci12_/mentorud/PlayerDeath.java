package hu.joci12_.mentorud;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerDeath implements Listener {

    private final Main plugin;
    private final Map<UUID, Location> pendingRespawnEffects = new HashMap<>();

    public PlayerDeath(Main plugin) {
        this.plugin = plugin;
    }

    private boolean isSaveRod(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(plugin.getSaveRodKey(), PersistentDataType.BYTE);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        PlayerInventory inventory = player.getInventory();

        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack current = inventory.getItem(slot);
            if (!isSaveRod(current)) {
                continue;
            }

            if (plugin.getConfig().getBoolean("settings.consume_on_death", true)) {
                if (current.getAmount() > 1) {
                    current.setAmount(current.getAmount() - 1);
                } else {
                    inventory.setItem(slot, null);
                }
            }

            if (plugin.getConfig().getBoolean("settings.keep_inventory", true)) {
                event.setKeepInventory(true);
                event.getDrops().clear();
            }

            if (plugin.getConfig().getBoolean("settings.keep_xp", true)) {
                event.setKeepLevel(true);
                event.setDroppedExp(0);
            }

            pendingRespawnEffects.put(player.getUniqueId(), player.getLocation().clone());
            return;
        }
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        Location deathLocation = pendingRespawnEffects.remove(player.getUniqueId());
        if (deathLocation == null) {
            return;
        }

        String chatMsg = plugin.getMessage("savemessage", "&aA Mentőrúd megmentette a tárgyaidat!");
        player.sendMessage(chatMsg);

        String actionBar = plugin.getConfig().getString("messages.actionbar", "");
        if (!actionBar.isBlank()) {
            player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(plugin.translateColor(actionBar)));
        }

        if (plugin.getConfig().getBoolean("messages.title.enabled", false)) {
            String header = plugin.translateColor(plugin.getConfig().getString("messages.title.header", ""));
            String subtitle = plugin.translateColor(plugin.getConfig().getString("messages.title.subtitle", ""));
            player.sendTitle(header, subtitle, 10, 40, 10);
        }

        if (plugin.getConfig().getBoolean("effects.sound.enabled", false)) {
            try {
                Sound sound = Sound.valueOf(plugin.getConfig().getString("effects.sound.type", "ITEM_TOTEM_USE").toUpperCase());
                float volume = (float) plugin.getConfig().getDouble("effects.sound.volume", 1.0);
                float pitch = (float) plugin.getConfig().getDouble("effects.sound.pitch", 1.0);
                player.playSound(player.getLocation(), sound, volume, pitch);
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Érvénytelen hangnév a config.yml-ben (effects.sound.type).");
            }
        }

        if (plugin.getConfig().getBoolean("effects.particles.enabled", false)) {
            try {
                Particle particle = Particle.valueOf(plugin.getConfig().getString("effects.particles.type", "TOTEM_OF_UNDYING").toUpperCase());
                int amount = plugin.getConfig().getInt("effects.particles.amount", 35);
                Location particleLoc = event.getRespawnLocation().clone().add(0, 1, 0);
                player.getWorld().spawnParticle(particle, particleLoc, amount, 0.5, 0.5, 0.5, 0.1);
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Érvénytelen részecskenév a config.yml-ben (effects.particles.type).");
            }
        }
    }
}
