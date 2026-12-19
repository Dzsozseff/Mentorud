package joci12_;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

public class BrandJoinPlugin extends JavaPlugin implements Listener {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();
    private static final Map<String, String> KNOWN_CLIENTS = new LinkedHashMap<>();
    private static final Pattern SAFE_BRAND_PATTERN = Pattern.compile("^[a-zA-Z0-9._:/+,\\- ]{2,64}$");

    static {
        KNOWN_CLIENTS.put("lunar", "Lunar Client");
        KNOWN_CLIENTS.put("badlion", "Badlion Client");
        KNOWN_CLIENTS.put("feather", "Feather Client");
        KNOWN_CLIENTS.put("labymod", "LabyMod");
        KNOWN_CLIENTS.put("laby", "LabyMod");
        KNOWN_CLIENTS.put("salwyrr", "Salwyrr Client");
        KNOWN_CLIENTS.put("cheatbreaker", "CheatBreaker");
        KNOWN_CLIENTS.put("pvplounge", "PvPLounge Client");
        KNOWN_CLIENTS.put("cmclient", "CMClient");
        KNOWN_CLIENTS.put("dawnclient", "Dawn Client");
        KNOWN_CLIENTS.put("blc", "Badlion Client");
        KNOWN_CLIENTS.put("cosmic", "Cosmic Client");
        KNOWN_CLIENTS.put("modrinth", "Modrinth App");
        KNOWN_CLIENTS.put("prism", "Prism Launcher");
        KNOWN_CLIENTS.put("technic", "Technic Launcher");
        KNOWN_CLIENTS.put("curseforge", "CurseForge");
        KNOWN_CLIENTS.put("meteor", "Meteor Client");
        KNOWN_CLIENTS.put("cloud", "CloudClient");
        KNOWN_CLIENTS.put("wurst", "Wurst Client");
        KNOWN_CLIENTS.put("impact", "Impact Client");
        KNOWN_CLIENTS.put("liquidbounce", "LiquidBounce");
        KNOWN_CLIENTS.put("aristois", "Aristois");
        KNOWN_CLIENTS.put("inertia", "Inertia Client");
        KNOWN_CLIENTS.put("rusherhack", "RusherHack");
        KNOWN_CLIENTS.put("future", "Future Client");
        KNOWN_CLIENTS.put("konas", "Konas Client");
        KNOWN_CLIENTS.put("boze", "Boze Client");
        KNOWN_CLIENTS.put("mio", "Mio Client");
        KNOWN_CLIENTS.put("thunderhack", "ThunderHack");
        KNOWN_CLIENTS.put("shoreline", "Shoreline Client");
        KNOWN_CLIENTS.put("phobos", "Phobos");
        KNOWN_CLIENTS.put("salhack", "SalHack");
        KNOWN_CLIENTS.put("kami", "KAMI Blue");
        KNOWN_CLIENTS.put("lambda", "Lambda Client");
        KNOWN_CLIENTS.put("sigma", "Sigma Client");
        KNOWN_CLIENTS.put("novoline", "Novoline");
        KNOWN_CLIENTS.put("rise", "Rise Client");
        KNOWN_CLIENTS.put("tenacity", "Tenacity");
        KNOWN_CLIENTS.put("vape", "Vape Client");
        KNOWN_CLIENTS.put("entropy", "Entropy");
        KNOWN_CLIENTS.put("doomsday", "Doomsday Client");
        KNOWN_CLIENTS.put("baritone", "Baritone");
        KNOWN_CLIENTS.put("neoforge", "NeoForge");
        KNOWN_CLIENTS.put("fabric", "Fabric");
        KNOWN_CLIENTS.put("quilt", "Quilt");
        KNOWN_CLIENTS.put("forge", "Forge");
        KNOWN_CLIENTS.put("fml", "Forge");
        KNOWN_CLIENTS.put("optifine", "OptiFine");
        KNOWN_CLIENTS.put("geyser", "Geyser (Bedrock)");
        KNOWN_CLIENTS.put("floodgate", "Floodgate (Bedrock)");
        KNOWN_CLIENTS.put("essential", "Essential Mod");
        KNOWN_CLIENTS.put("replaymod", "Replay Mod");
    }

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("BrandJoin plugin elindult!");
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        Bukkit.getScheduler().runTaskLater(this, () -> {
            if (!player.isOnline()) {
                return;
            }

            String rawBrand = player.getClientBrandName();
            if (rawBrand == null || rawBrand.isBlank()) {
                rawBrand = "Ismeretlen";
            }

            String detectedClient = identifyClient(rawBrand);
            boolean spoofed = isLikelySpoofed(rawBrand);

            Component msg1 = formatLine("Játékos", player.getName());
            Component msg2 = formatLine("Client", detectedClient);
            Component msg3 = formatLine("Brand", rawBrand);
            Component spoofMsg = LEGACY.deserialize("&c" + player.getName() + " " + rawBrand + " valszeg spoofolt");

            getLogger().info(player.getName() + " csatlakozott | Client: " + detectedClient + " | Brand: " + rawBrand + (spoofed ? " | " + player.getName() + " " + rawBrand + " valszeg spoofolt" : ""));

            for (Player staff : Bukkit.getOnlinePlayers()) {
                if (staff.hasPermission("brandjoin.notify")) {
                    staff.sendMessage(msg1);
                    staff.sendMessage(msg2);
                    staff.sendMessage(msg3);
                    if (spoofed) {
                        staff.sendMessage(spoofMsg);
                    }
                }
            }
        }, 10L);
    }

    private String identifyClient(String rawBrand) {
        if (rawBrand.equals("Ismeretlen")) {
            return "Ismeretlen";
        }

        String lower = rawBrand.toLowerCase(Locale.ROOT);
        if (lower.equals("vanilla")) {
            return "Vanilla";
        }

        for (Map.Entry<String, String> entry : KNOWN_CLIENTS.entrySet()) {
            if (lower.contains(entry.getKey())) {
                return entry.getValue();
            }
        }

        return "Ismeretlen / Egyéb (" + rawBrand + ")";
    }

    private boolean isLikelySpoofed(String rawBrand) {
        if (rawBrand.equals("Ismeretlen")) {
            return false;
        }

        String lower = rawBrand.toLowerCase(Locale.ROOT).trim();
        if (lower.equals("vanilla")) {
            return false;
        }

        for (String knownKey : KNOWN_CLIENTS.keySet()) {
            if (lower.contains(knownKey)) {
                return false;
            }
        }

        if (!SAFE_BRAND_PATTERN.matcher(rawBrand).matches()) {
            return true;
        }

        if (Character.isDigit(rawBrand.charAt(0))) {
            return true;
        }

        if (lower.contains("spoof") || lower.contains("fake") || lower.contains("crack") || lower.contains("nigga")) {
            return true;
        }

        return true;
    }

    private Component formatLine(String label, String value) {
        return LEGACY.deserialize("&6" + label + "&6&7››&7 &f" + value);
    }
}