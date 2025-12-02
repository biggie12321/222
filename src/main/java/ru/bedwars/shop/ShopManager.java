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

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Менеджер магазинов
 */
public class ShopManager {

    private final BedWarsPlugin plugin;
    private final Map<String, List<ShopItem>> categories;
    private final Map<Player, String> currentCategory;
    private File shopFile;
    private FileConfiguration shopConfig;

    public ShopManager(BedWarsPlugin plugin) {
        this.plugin = plugin;
        this.categories = new HashMap<String, List<ShopItem>>();
        this.currentCategory = new HashMap<Player, String>();

        loadShopConfig();
        loadShopItems();
    }

    private void loadShopConfig() {
        shopFile = new File(plugin.getDataFolder(), "shop.yml");

        if (!shopFile.exists()) {
            plugin.saveResource("shop.yml", false);
        }

        shopConfig = YamlConfiguration.loadConfiguration(shopFile);
    }

    private void loadShopItems() {
        categories.clear();

        String[] categoryNames = {"blocks", "weapons", "armor", "tools", "food", "special"};

        for (String category : categoryNames) {
            ConfigurationSection section = shopConfig.getConfigurationSection(category);
            if (section == null) continue;

            List<ShopItem> items = new ArrayList<ShopItem>();

            for (String key : section.getKeys(false)) {
                try {
                    String path = category + "." + key;

                    int slot = shopConfig.getInt(path + ".slot", 0);
                    String materialName = shopConfig.getString(path + ".material");
                    int amount = shopConfig.getInt(path + ".amount", 1);
                    short data = (short) shopConfig.getInt(path + ".data", 0);
                    String currencyName = shopConfig.getString(path + ".currency");
                    int price = shopConfig.getInt(path + ".price", 1);
                    String name = shopConfig.getString(path + ".name", materialName);
                    String type = shopConfig.getString(path + ".type", "normal");

                    Material material = Material.getMaterial(materialName);
                    Material currency = Material.getMaterial(currencyName);

                    if (material == null || currency == null) {
                        plugin.getLogger().warning("Неверный материал в магазине: " + key);
                        continue;
                    }

                    ItemStack item = new ItemStack(material, amount, data);
                    ShopItem shopItem = new ShopItem(name, item, currency, price, category, slot, type);
                    items.add(shopItem);

                } catch (Exception e) {
                    plugin.getLogger().warning("Ошибка загрузки предмета " + key + ": " + e.getMessage());
                }
            }

            categories.put(category, items);
        }

        plugin.getLogger().info("Загружено товаров: " + getTotalItems());
    }

    private int getTotalItems() {
        int total = 0;
        for (List<ShopItem> items : categories.values()) {
            total += items.size();
        }
        return total;
    }

    /**
     * Открыть главное меню магазина
     */
    public void openShop(Player player) {
        Inventory inv = plugin.getServer().createInventory(null, 27, "§6§lМагазин BedWars");

        // Блоки
        ItemStack blocksIcon = new ItemStack(Material.WOOL, 1, (short) 14);
        ItemMeta blocksMeta = blocksIcon.getItemMeta();
        blocksMeta.setDisplayName("§cБлоки");
        List<String> blocksLore = new ArrayList<String>();
        blocksLore.add("§7Покупайте блоки для строительства!");
        blocksMeta.setLore(blocksLore);
        blocksIcon.setItemMeta(blocksMeta);

        // Оружие
        ItemStack weaponsIcon = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta weaponsMeta = weaponsIcon.getItemMeta();
        weaponsMeta.setDisplayName("§bОружие");
        List<String> weaponsLore = new ArrayList<String>();
        weaponsLore.add("§7Покупайте оружие для сражений!");
        weaponsMeta.setLore(weaponsLore);
        weaponsIcon.setItemMeta(weaponsMeta);

        // Броня
        ItemStack armorIcon = new ItemStack(Material.CHAINMAIL_CHESTPLATE);
        ItemMeta armorMeta = armorIcon.getItemMeta();
        armorMeta.setDisplayName("§7Броня");
        List<String> armorLore = new ArrayList<String>();
        armorLore.add("§7Покупайте броню для защиты!");
        armorMeta.setLore(armorLore);
        armorIcon.setItemMeta(armorMeta);

        // Инструменты
        ItemStack toolsIcon = new ItemStack(Material.DIAMOND_PICKAXE);
        ItemMeta toolsMeta = toolsIcon.getItemMeta();
        toolsMeta.setDisplayName("§9Инструменты");
        List<String> toolsLore = new ArrayList<String>();
        toolsLore.add("§7Покупайте инструменты!");
        toolsMeta.setLore(toolsLore);
        toolsIcon.setItemMeta(toolsMeta);

        // Еда
        ItemStack foodIcon = new ItemStack(Material.GOLDEN_APPLE);
        ItemMeta foodMeta = foodIcon.getItemMeta();
        foodMeta.setDisplayName("§6Еда");
        List<String> foodLore = new ArrayList<String>();
        foodLore.add("§7Покупайте еду и TNT!");
        foodMeta.setLore(foodLore);
        foodIcon.setItemMeta(foodMeta);

        // Специальное
        ItemStack specialIcon = new ItemStack(Material.ENDER_PEARL);
        ItemMeta specialMeta = specialIcon.getItemMeta();
        specialMeta.setDisplayName("§5Специальное");
        List<String> specialLore = new ArrayList<String>();
        specialLore.add("§7Покупайте специальные предметы!");
        specialMeta.setLore(specialLore);
        specialIcon.setItemMeta(specialMeta);

        inv.setItem(10, blocksIcon);
        inv.setItem(11, weaponsIcon);
        inv.setItem(12, armorIcon);
        inv.setItem(13, toolsIcon);
        inv.setItem(14, foodIcon);
        inv.setItem(15, specialIcon);

        player.openInventory(inv);
    }

    /**
     * Открыть категорию товаров
     */
    public void openCategory(Player player, String category) {
        List<ShopItem> items = categories.get(category);
        if (items == null) {
            player.sendMessage("§cКатегория не найдена!");
            return;
        }

        currentCategory.put(player, category);

        Inventory inv = plugin.getServer().createInventory(null, 54, "§6§l" + getCategoryName(category));

        for (ShopItem item : items) {
            if (item.getSlot() >= 0 && item.getSlot() < 45) {
                ItemStack displayItem = item.getDisplayItem();
                ItemMeta meta = displayItem.getItemMeta();

                // Добавляем описание с ценой
                List<String> lore = new ArrayList<String>();
                lore.add("");
                lore.add(item.getPriceString());
                lore.add("");
                lore.add("§eНажмите чтобы купить!");

                meta.setLore(lore);
                displayItem.setItemMeta(meta);

                inv.setItem(item.getSlot(), displayItem);
            }
        }

        // Кнопка "Назад"
        ItemStack back = new ItemStack(Material.ARROW);
        ItemMeta backMeta = back.getItemMeta();
        backMeta.setDisplayName("§cНазад");
        back.setItemMeta(backMeta);
        inv.setItem(49, back);

        player.openInventory(inv);
    }

    /**
     * Купить предмет
     */
    public boolean buyItem(Player player, ShopItem item) {
        if (!hasEnoughCurrency(player, item.getCurrency(), item.getPrice())) {
            player.sendMessage("§cНедостаточно ресурсов! Нужно: " + item.getPriceString());
            return false;
        }

        removeCurrency(player, item.getCurrency(), item.getPrice());

        if (item.getType().equals("armor")) {
            giveArmorSet(player, item.getItem().getType());
        } else {
            player.getInventory().addItem(item.getItem());
        }

        player.sendMessage("§aВы купили: " + item.getName() + " §aза " + item.getPriceString());
        return true;
    }

    private boolean hasEnoughCurrency(Player player, Material currency, int amount) {
        int count = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == currency) {
                count += item.getAmount();
            }
        }
        return count >= amount;
    }

    private void removeCurrency(Player player, Material currency, int amount) {
        int remaining = amount;
        ItemStack[] contents = player.getInventory().getContents();

        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];
            if (item != null && item.getType() == currency) {
                if (item.getAmount() > remaining) {
                    item.setAmount(item.getAmount() - remaining);
                    remaining = 0;
                    break;
                } else {
                    remaining -= item.getAmount();
                    player.getInventory().setItem(i, null);
                }
            }
        }
    }

    private void giveArmorSet(Player player, Material chestplateType) {
        Material helmet = null;
        Material leggings = null;
        Material boots = null;

        if (chestplateType == Material.LEATHER_CHESTPLATE) {
            helmet = Material.LEATHER_HELMET;
            leggings = Material.LEATHER_LEGGINGS;
            boots = Material.LEATHER_BOOTS;
        } else if (chestplateType == Material.CHAINMAIL_CHESTPLATE) {
            helmet = Material.CHAINMAIL_HELMET;
            leggings = Material.CHAINMAIL_LEGGINGS;
            boots = Material.CHAINMAIL_BOOTS;
        } else if (chestplateType == Material.IRON_CHESTPLATE) {
            helmet = Material.IRON_HELMET;
            leggings = Material.IRON_LEGGINGS;
            boots = Material.IRON_BOOTS;
        } else if (chestplateType == Material.DIAMOND_CHESTPLATE) {
            helmet = Material.DIAMOND_HELMET;
            leggings = Material.DIAMOND_LEGGINGS;
            boots = Material.DIAMOND_BOOTS;
        }

        if (helmet != null) {
            player.getInventory().setChestplate(new ItemStack(chestplateType));
            player.getInventory().setLeggings(new ItemStack(leggings));
            player.getInventory().setBoots(new ItemStack(boots));
        }
    }

    private String getCategoryName(String category) {
        if (category.equals("blocks")) return "Блоки";
        if (category.equals("weapons")) return "Оружие";
        if (category.equals("armor")) return "Броня";
        if (category.equals("tools")) return "Инструменты";
        if (category.equals("food")) return "Еда";
        if (category.equals("special")) return "Специальное";
        return category;
    }

    public ShopItem getItemBySlot(String category, int slot) {
        List<ShopItem> items = categories.get(category);
        if (items == null) return null;

        for (ShopItem item : items) {
            if (item.getSlot() == slot) {
                return item;
            }
        }
        return null;
    }

    public String getCurrentCategory(Player player) {
        return currentCategory.get(player);
    }

    public String getCategoryBySlot(int slot) {
        if (slot == 10) return "blocks";
        if (slot == 11) return "weapons";
        if (slot == 12) return "armor";
        if (slot == 13) return "tools";
        if (slot == 14) return "food";
        if (slot == 15) return "special";
        return null;
    }

    public void reload() {
        loadShopConfig();
        loadShopItems();
    }
}