package top.miaomc.loongpur;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

/** Server-specific settings. Paper/Purpur retain ownership of their existing settings and APIs. */
public final class LoongPurConfig {
    public static final String COPYRIGHT = "LoongPur · MiaoMC / CaterMaoZi © 2026 · Based on Paper & Purpur";
    private static Set<String> technicalWorlds = Set.of();
    private static List<String> technicalPrefixes = List.of();
    private static List<String> resourcePrefixes = List.of();
    private static List<String> excludedPrefixes = List.of();
    private static double normalOreBonus;
    private static double redstoneOreBonus;
    private static double surfaceOreBonus;
    private static double oreHeightExpansion;

    private LoongPurConfig() {}

    public static void init() throws IOException, InvalidConfigurationException {
        File file = new File("loongpur.yml");
        YamlConfiguration config = new YamlConfiguration();
        if (file.exists()) config.load(file);
        config.options().setHeader(List.of(
                COPYRIGHT,
                "Only LoongPur-specific options belong here. Restart after editing.",
                "Ore bonuses apply to new resource chunks; redstone does not stack with normal ores.",
                "Existing -Dloongpur.vanillaTechWorlds is imported only when vanilla-tech.worlds is absent."));
        config.addDefault("config-version", 1);
        if (!config.contains("vanilla-tech.worlds")) {
            config.set("vanilla-tech.worlds", Arrays.stream(System.getProperty("loongpur.vanillaTechWorlds", "").split(","))
                    .map(String::trim).filter(name -> !name.isEmpty()).toList());
        }
        config.addDefault("vanilla-tech.world-prefixes", List.of());
        config.addDefault("resource-ores.world-prefixes", List.of("res_"));
        config.addDefault("resource-ores.excluded-prefixes", List.of("res_end_"));
        config.addDefault("resource-ores.extra-vein-chance", 0.12);
        config.addDefault("resource-ores.redstone-extra-vein-chance", 0.20);
        config.addDefault("resource-ores.surface-extra-vein-chance", 0.08);
        config.addDefault("resource-ores.height-expansion", 0.10);
        config.options().copyDefaults(true);
        normalOreBonus = chance(config, "resource-ores.extra-vein-chance");
        redstoneOreBonus = chance(config, "resource-ores.redstone-extra-vein-chance");
        surfaceOreBonus = chance(config, "resource-ores.surface-extra-vein-chance");
        oreHeightExpansion = chance(config, "resource-ores.height-expansion");
        technicalWorlds = Set.copyOf(config.getStringList("vanilla-tech.worlds"));
        technicalPrefixes = prefixes(config, "vanilla-tech.world-prefixes");
        resourcePrefixes = prefixes(config, "resource-ores.world-prefixes");
        excludedPrefixes = prefixes(config, "resource-ores.excluded-prefixes");
        config.save(file);
        Bukkit.getLogger().info(COPYRIGHT);
        Bukkit.getLogger().info("LoongPur settings: loongpur.yml; resource ore attempts +"
                + Math.round(normalOreBonus * 100) + "%, redstone +" + Math.round(redstoneOreBonus * 100) + "%");
        Bukkit.getCommandMap().register("loongpur", new Command("loongpur") {
            @Override public boolean execute(CommandSender sender, String label, String[] args) {
                sender.sendMessage(COPYRIGHT);
                sender.sendMessage("专属配置：loongpur.yml（重启生效）");
                sender.sendMessage("功能：按世界保留原版生电机制、跨世界末地门路由、资源主世界矿脉增量。");
                return true;
            }
        });
    }

    private static double chance(YamlConfiguration config, String key) {
        double value = config.getDouble(key);
        if (!Double.isFinite(value) || value < 0 || value > 1) {
            throw new IllegalArgumentException(key + " must be between 0 and 1");
        }
        return value;
    }

    private static List<String> prefixes(YamlConfiguration config, String key) {
        List<String> values = config.getStringList(key);
        if (values.stream().anyMatch(String::isBlank)) throw new IllegalArgumentException(key + " contains an empty prefix");
        return List.copyOf(values);
    }

    public static boolean vanillaTech(String worldName) {
        return technicalWorlds.contains(worldName) || technicalPrefixes.stream().anyMatch(worldName::startsWith);
    }

    public static double oreBonus(String worldName, boolean redstone) {
        if (!resourceOreWorld(worldName)) return 0;
        return redstone ? redstoneOreBonus : normalOreBonus;
    }

    public static boolean resourceOreWorld(String worldName) {
        return excludedPrefixes.stream().noneMatch(worldName::startsWith)
                && resourcePrefixes.stream().anyMatch(worldName::startsWith);
    }

    public static double surfaceOreBonus(String worldName) {
        return resourceOreWorld(worldName) ? surfaceOreBonus : 0;
    }

    public static double oreHeightExpansion(String worldName) {
        return resourceOreWorld(worldName) ? oreHeightExpansion : 0;
    }
}
