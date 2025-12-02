package ru.bedwars.shop;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

/**
 * Товар в магазине
 */
public class ShopItem {

    private final String name;
    private final ItemStack item;
    private final Material currency;
    private final int price;
    private final String category;
    private final int slot;
    private final String type;

    public ShopItem(String name, ItemStack item, Material currency, int price, String category, int slot, String type) {
        this.name = name;
        this.item = item;
        this.currency = currency;
        this.price = price;
        this.category = category;
        this.slot = slot;
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public ItemStack getItem() {
        return item.clone();
    }

    public Material getCurrency() {
        return currency;
    }

    public int getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public int getSlot() {
        return slot;
    }

    public String getType() {
        return type;
    }

    public ItemStack getDisplayItem() {
        return item.clone();
    }

    public String getPriceString() {
        String currencyName;
        if (currency == Material.IRON_INGOT) {
            currencyName = "железа";
        } else if (currency == Material.GOLD_INGOT) {
            currencyName = "золота";
        } else if (currency == Material.DIAMOND) {
            currencyName = "алмазов";
        } else {
            currencyName = currency.name();
        }
        return "§eЦена: §a" + price + " §7" + currencyName;
    }
}