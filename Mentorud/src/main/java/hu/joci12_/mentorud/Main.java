package hu.joci12_.mentorud;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Main extends JavaPlugin implements TabCompleter {

    private NamespacedKey saveRodKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.saveRodKey = new NamespacedKey(this, "mentorud_item");

        if (getCommand("mento") != null) {
            getCommand("mento").setTabCompleter(this);
        }
        getServer().getPluginManager().registerEvents(new PlayerDeath(this), this);
        getServer().getConsoleSender().sendMessage(translateColor("&a[Mentőrúd] Betöltve!"));
    }

    public NamespacedKey getSaveRodKey() {
        return saveRodKey;
    }

    public String translateColor(String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }

    public String getMessage(String path, String fallback) {
        String prefix = getConfig().getString("messages.prefix", "");
        String msg = getConfig().getString("messages." + path, fallback);
        return translateColor(prefix + msg);
    }

    public String formatAmountMessage(String message, int amount) {
        return message.replace("{amount}", String.valueOf(amount))
                      .replace("<mennyiség>", String.valueOf(amount))
                      .replace("<menyiseg>", String.valueOf(amount));
    }

    public int getMaxGiveAmount() {
        return Math.max(1, getConfig().getInt("settings.max_give_amount", 64));
    }

    public ItemStack createSaveRod(String customName, String customLore, int amount) {
        String materialName = getConfig().getString("saverod_item", "BLAZE_ROD");
        Material material = Material.matchMaterial(materialName);
        if (material == null) {
            material = Material.BLAZE_ROD;
        }

        String rawName = (customName != null && !customName.isBlank())
                ? customName
                : getConfig().getString("item.name", "&6&lMentőrúd");

        String rawLore = (customLore != null && !customLore.isBlank())
                ? customLore
                : getConfig().getString("item.lore", "&7Megment a tárgyaid elvesztésétől halálnál.");

        int maxAmount = getMaxGiveAmount();
        int safeAmount = Math.max(1, Math.min(maxAmount, amount));
        ItemStack item = new ItemStack(material, safeAmount);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(translateColor(rawName));
            meta.setLore(Arrays.asList(translateColor(rawLore).split("\\\\n|\\n")));

            if (getConfig().getBoolean("item.glow", false)) {
                meta.addEnchant(Enchantment.UNBREAKING, 1, true);
                meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            }

            int cmd = getConfig().getInt("item.custom_model_data", 0);
            if (cmd > 0) {
                meta.setCustomModelData(cmd);
            }

            meta.getPersistentDataContainer().set(saveRodKey, PersistentDataType.BYTE, (byte) 1);

            item.setItemMeta(meta);
        }
        return item;
    }

    private void giveSaveRods(Player target, int amount, String customName, String customLore) {
        int maxChunk = getMaxGiveAmount();
        int remaining = Math.max(1, amount);
        while (remaining > 0) {
            int chunk = Math.min(maxChunk, remaining);
            target.getInventory().addItem(createSaveRod(customName, customLore, chunk));
            remaining -= chunk;
        }
    }

    private Integer parseNumberArgument(CommandSender sender, String[] args, int startIndex) {
        if (args.length <= startIndex || !args[startIndex].equalsIgnoreCase("number")) {
            return null;
        }
        if (args.length < startIndex + 2) {
            sender.sendMessage(translateColor(getConfig().getString("messages.prefix", "") + "&cAdj meg egy számot a 'number' után!"));
            return -1;
        }
        try {
            int value = Integer.parseInt(args[startIndex + 1]);
            if (value < 1) {
                sender.sendMessage(translateColor(getConfig().getString("messages.prefix", "") + "&cA mennyiség legalább 1 legyen!"));
                return -1;
            }
            return value;
        } catch (NumberFormatException ex) {
            sender.sendMessage(translateColor(getConfig().getString("messages.prefix", "") + "&cÉrvénytelen szám: &e" + args[startIndex + 1]));
            return -1;
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("mento")) {
            return false;
        }

        if (args.length >= 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("mentorud.reload") && !sender.hasPermission("mentorud.getrod")) {
                sender.sendMessage(getMessage("no_permission", "&cNincs jogosultságod ehhez a parancshoz!"));
                return true;
            }

            reloadConfig();
            sender.sendMessage(getMessage("reload", "&aA config.yml sikeresen újratöltve!"));
            return true;
        }

        if (args.length >= 1 && args[0].equalsIgnoreCase("give")) {
            if (!sender.hasPermission("mentorud.give") && !sender.hasPermission("mentorud.getrod")) {
                sender.sendMessage(getMessage("no_permission", "&cNincs jogosultságod ehhez a parancshoz!"));
                return true;
            }

            if (args.length < 2) {
                sender.sendMessage(translateColor(getConfig().getString("messages.prefix", "") + "&cHasználat: /mento give <játékosnév> [number <szám>]"));
                return true;
            }

            Player target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage(translateColor(getConfig().getString("messages.prefix", "") + "&cA megadott játékos nem érhető el!"));
                return true;
            }

            int amount = 1;
            int nextIndex = 2;

            Integer parsedAmount = parseNumberArgument(sender, args, 2);
            if (parsedAmount != null) {
                if (parsedAmount < 0) {
                    return true;
                }
                amount = parsedAmount;
                nextIndex = 4;
            }

            String name = args.length > nextIndex ? args[nextIndex] : null;
            String lore = args.length > nextIndex + 1 ? String.join(" ", Arrays.copyOfRange(args, nextIndex + 1, args.length)) : null;

            giveSaveRods(target, amount, name, lore);
            target.sendMessage(formatAmountMessage(getMessage("received", "&aKaptál {amount} mentorudat"), amount));
            if (!sender.equals(target)) {
                sender.sendMessage(translateColor(getConfig().getString("messages.prefix", "") + "&aAdtál &e" + amount + " db &aMentőrudat &e" + target.getName() + " &ajátékosnak!"));
            }
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(getMessage("player_only", "&cEzt a parancsot csak játékos tudja használni."));
            return true;
        }

        if (!player.hasPermission("mentorud.getrod")) {
            player.sendMessage(getMessage("no_permission", "&cNincs jogosultságod ehhez a parancshoz!"));
            return true;
        }

        int amount = 1;
        int nextIndex = 0;

        Integer parsedAmount = parseNumberArgument(sender, args, 0);
        if (parsedAmount != null) {
            if (parsedAmount < 0) {
                return true;
            }
            amount = parsedAmount;
            nextIndex = 2;
        }

        String name = args.length > nextIndex ? args[nextIndex] : null;
        String lore = args.length > nextIndex + 1 ? String.join(" ", Arrays.copyOfRange(args, nextIndex + 1, args.length)) : null;

        giveSaveRods(player, amount, name, lore);
        player.sendMessage(formatAmountMessage(getMessage("received", "&aKaptál {amount} mentorudat"), amount));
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
            if (sender.hasPermission("mentorud.give") || sender.hasPermission("mentorud.getrod")) {
                suggestions.add("give");
            }
            if (sender.hasPermission("mentorud.getrod")) {
                suggestions.add("number");
                suggestions.add("<egyedi_név>");
            }
            return StringUtil.copyPartialMatches(args[0], suggestions, new ArrayList<>());
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("give") && (sender.hasPermission("mentorud.give") || sender.hasPermission("mentorud.getrod"))) {
            List<String> playerNames = new ArrayList<>();
            for (Player online : Bukkit.getOnlinePlayers()) {
                playerNames.add(online.getName());
            }
            return StringUtil.copyPartialMatches(args[1], playerNames, new ArrayList<>());
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("number") && sender.hasPermission("mentorud.getrod")) {
            return StringUtil.copyPartialMatches(args[1], List.of("1", "16", "32", "64"), new ArrayList<>());
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("give") && (sender.hasPermission("mentorud.give") || sender.hasPermission("mentorud.getrod"))) {
            return StringUtil.copyPartialMatches(args[2], List.of("number", "<egyedi_név>"), new ArrayList<>());
        }

        if (args.length == 4 && args[0].equalsIgnoreCase("give") && args[2].equalsIgnoreCase("number") && (sender.hasPermission("mentorud.give") || sender.hasPermission("mentorud.getrod"))) {
            return StringUtil.copyPartialMatches(args[3], List.of("1", "16", "32", "64"), new ArrayList<>());
        }

        return Collections.emptyList();
    }
}
