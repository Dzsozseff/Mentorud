package hu.joci12_.mentorud;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Main extends JavaPlugin implements TabCompleter {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (getCommand("mento") != null) {
            getCommand("mento").setTabCompleter(this);
        }
        getServer().getPluginManager().registerEvents(new PlayerDeath(this), this);
        getServer().getConsoleSender().sendMessage(translateColor("&a[Mentőrúd] Betöltve!"));
    }

    public String translateColor(String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }

    public ItemStack createSaveRod(String customName, String customLore) {
        String materialName = getConfig().getString("saverod_item", "BLAZE_ROD");
        Material material = Material.matchMaterial(materialName);
        if (material == null) {
            material = Material.BLAZE_ROD;
        }

        String rawName = (customName != null && !customName.isBlank())
                ? customName
                : getConfig().getString("item.name", "&6Mentőrúd");

        String rawLore = (customLore != null && !customLore.isBlank())
                ? customLore
                : getConfig().getString("item.lore", "&7Megment a tárgyaid elvesztésétől halálnál.");

        ItemStack item = new ItemStack(material, 1);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(translateColor(rawName));
            meta.setLore(Arrays.asList(translateColor(rawLore).split("\\n")));
            item.setItemMeta(meta);
        }
        return item;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("mento")) {
            return false;
        }

        if (args.length >= 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("mentorud.reload") && !sender.hasPermission("mentorud.getrod")) {
                sender.sendMessage(translateColor("&cNincs jogosultságod ehhez a parancshoz!"));
                return true;
            }

            reloadConfig();
            sender.sendMessage(translateColor("&a[Mentőrúd] A config.yml sikeresen újratöltve!"));
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Ezt a parancsot csak játékos tudja használni.");
            return true;
        }

        if (!player.hasPermission("mentorud.getrod")) {
            player.sendMessage(translateColor("&cNincs jogosultságod ehhez a parancshoz!"));
            return true;
        }

        String name = args.length >= 1 ? args[0] : null;
        String lore = args.length >= 2 ? String.join(" ", Arrays.copyOfRange(args, 1, args.length)) : null;

        player.getInventory().addItem(createSaveRod(name, lore));
        player.sendMessage(translateColor("&aKaptál egy Mentőrudat!"));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!command.getName().equalsIgnoreCase("mento")) {
            return Collections.emptyList();
        }

        if (args.length == 1) {
            List<String> suggestions = new ArrayList<>();
            if (sender.hasPermission("mentorud.reload") || sender.hasPermission("mentorud.getrod")) {
                suggestions.add("reload");
            }
            if (sender.hasPermission("mentorud.getrod")) {
                suggestions.add("<egyedi_név>");
            }
            return StringUtil.copyPartialMatches(args[0], suggestions, new ArrayList<>());
        }

        if (args.length == 2 && !args[0].equalsIgnoreCase("reload") && sender.hasPermission("mentorud.getrod")) {
            return StringUtil.copyPartialMatches(args[1], List.of("<egyedi_lore>"), new ArrayList<>());
        }

        return Collections.emptyList();
    }
}