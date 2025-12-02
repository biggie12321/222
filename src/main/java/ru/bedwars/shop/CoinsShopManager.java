package ru.bedwars.shop;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import ru.bedwars.BedWarsPlugin;
import ru.bedwars.stats.PlayerStats;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Менеджер магазина за очки
 */
public class CoinsShopManager {

    private final BedWarsPlugin plugin;
    private File menuFile;
    private FileConfiguration menuConfig;
    private final Map<Player, Boolean> hasBoughtKit;

    public CoinsShopManager(BedWarsPlugin plugin) {
        this.plugin = plugin;
        this.hasBoughtKit = new HashMap<Player, Boolean>();
        loadMenuConfig();
        loadPurchases();
    }

    private void loadMenuConfig() {
        menuFile = new File(plugin.getDataFolder(), "menu.yml");

        if (!menuFile.exists()) {
            plugin.saveResource("menu.yml", false);
        }

        menuConfig = YamlConfiguration.loadConfiguration(menuFile);
    }

    private void loadPurchases() {
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("purchases");
        if (section != null) {
            for (String uuid : section.getKeys(false)) {
                boolean hasKit = plugin.getConfig().getBoolean("purchases." + uuid + ".starter_kit", false);
                if (hasKit) {
                    // Загружаем покупки при старте
                }
            }
        }
    }

    /**
     * Открыть главное меню
     */
    public void openMainMenu(Player player) {
        int size = menuConfig.getInt("menu.size", 27);
        String title = menuConfig.getString("menu.title", "§6§lГлавное меню");

        Inventory inv = plugin.getServer().createInventory(null, size, title);

        // Кнопка "Играть"
        ConfigurationSection playSection = menuConfig.getConfigurationSection("menu.items.play");
        if (playSection != null) {
            int slot = playSection.getInt("slot", 13);
            String materialName = playSection.getString("material", "BED");
            String itemName = playSection.getString("name", "§aНачать игру");
            List<String> lore = playSection.getStringList("lore");

            Material material = Material.getMaterial(materialName);
            if (material != null) {
                ItemStack item = new ItemStack(material);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(itemName);
                meta.setLore(lore);
                item.setItemMeta(meta);
                inv.setItem(slot, item);
            }
        }

        // Кнопка "Магазин"
        ConfigurationSection shopSection = menuConfig.getConfigurationSection("menu.items.shop");
        if (shopSection != null) {
            int slot = shopSection.getInt("slot", 11);
            String materialName = shopSection.getString("material", "EMERALD");
            String itemName = shopSection.getString("name", "§6Магазин очков");

            Material material = Material.getMaterial(materialName);
            if (material != null) {
                ItemStack item = new ItemStack(material);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(itemName);

                List<String> lore = new ArrayList<String>();
                lore.add("§7Покупайте улучшения за очки!");
                lore.add("");
                PlayerStats stats = plugin.getStatsManager().getStats(player);
                lore.add("§eВаши очки: §a" + stats.getCoins());

                meta.setLore(lore);
                item.setItemMeta(meta);
                inv.setItem(slot, item);
            }
        }

        // Кнопка "Статистика"
        ConfigurationSection statsSection = menuConfig.getConfigurationSection("menu.items.stats");
        if (statsSection != null) {
            int slot = statsSection.getInt("slot", 15);
            String materialName = statsSection.getString("material", "BOOK");
            String itemName = statsSection.getString("name", "§bСтатистика");

            Material material = Material.getMaterial(materialName);
            if (material != null) {
                ItemStack item = new ItemStack(material);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(itemName);

                List<String> lore = new ArrayList<String>();
                lore.add("§7Нажмите чтобы посмотреть статистику");

                meta.setLore(lore);
                item.setItemMeta(meta);
                inv.setItem(slot, item);
            }
        }

        player.openInventory(inv);
    }

    /**
     * Открыть магазин очков
     */
    public void openCoinsShop(Player player) {
        Inventory inv = plugin.getServer().createInventory(null, 27, "§6§lМагазин очков");

        PlayerStats stats = plugin.getStatsManager().getStats(player);

        // Стартовый набор
        ItemStack starterKit = new ItemStack(Material.IRON_CHESTPLATE);
        ItemMeta kitMeta = starterKit.getItemMeta();
        kitMeta.setDisplayName("§aСтартовый набор");

        List<String> kitLore = new ArrayList<String>();
        kitLore.add("§7При входе в игру вы получите:");
        kitLore.add("§7- Железную броню");
        kitLore.add("§7- Каменный топор");
        kitLore.add("");

        if (hasPurchasedKit(player)) {
            kitLore.add("§a§lКУПЛЕНО");
        } else {
            kitLore.add("§eЦена: §6300 очков");
            kitLore.add("§7Ваши очки: §a" + stats.getCoins());
            kitLore.add("");
            if (stats.getCoins() >= 300) {
                kitLore.add("§aНажмите чтобы купить!");
            } else {
                kitLore.add("§cНедостаточно очков!");
            }
        }

        kitMeta.setLore(kitLore);
        starterKit.setItemMeta(kitMeta);
        inv.setItem(13, starterKit);

        // Кнопка назад
        ItemStack back = new ItemStack(Material.ARROW);
        ItemMeta backMeta = back.getItemMeta();
        backMeta.setDisplayName("§cНазад");
        back.setItemMeta(backMeta);
        inv.setItem(22, back);

        player.openInventory(inv);
    }

    /**
     * Купить стартовый набор
     */
    public void buyStarterKit(Player player) {
        if (hasPurchasedKit(player)) {
            player.sendMessage("§cВы уже купили этот набор!");
            return;
        }

        if (!plugin.getStatsManager().hasCoins(player, 300)) {
            player.sendMessage("§cНедостаточно очков! Нужно: §e300");
            return;
        }

        plugin.getStatsManager().removeCoins(player, 300);
        markKitAsPurchased(player);

        player.sendMessage("§aВы купили стартовый набор!");
        player.sendMessage("§7Теперь при входе в игру вы получите железную броню и каменный топор!");

        player.closeInventory();
    }

    /**
     * Проверить куплен ли набор
     */
    public boolean hasPurchasedKit(Player player) {
        return plugin.getConfig().getBoolean("purchases." + player.getUniqueId() + ".starter_kit", false);
    }

    /**
     * Отметить набор как купленный
     */
    private void markKitAsPurchased(Player player) {
        plugin.getConfig().set("purchases." + player.getUniqueId() + ".starter_kit", true);
        plugin.saveConfig();
    }

    /**
     * Выдать стартовый набор при входе в игру
     */
    public void giveStarterKit(Player player) {
        if (!hasPurchasedKit(player)) {
            return;
        }

        // Железная броня
        player.getInventory().setChestplate(new ItemStack(Material.IRON_CHESTPLATE));
        player.getInventory().setLeggings(new ItemStack(Material.IRON_LEGGINGS));
        player.getInventory().setBoots(new ItemStack(Material.IRON_BOOTS));

        // Каменный топор
        player.getInventory().addItem(new ItemStack(Material.STONE_AXE));

        player.sendMessage("§aВы получили стартовый набор!");
    }
}