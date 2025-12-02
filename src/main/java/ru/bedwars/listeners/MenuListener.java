package ru.bedwars.listeners;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import ru.bedwars.BedWarsPlugin;

/**
 * Обработчик главного меню
 */
public class MenuListener implements Listener {

    private final BedWarsPlugin plugin;

    public MenuListener(BedWarsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onMenuClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();
        String title = event.getInventory().getName();

        // Главное меню
        if (title.contains("Главное меню")) {
            event.setCancelled(true);

            if (event.getCurrentItem() == null || event.getCurrentItem().getType() == Material.AIR) {
                return;
            }

            int slot = event.getSlot();

            // Проверяем по слоту из конфига
            int playSlot = plugin.getConfig().getInt("menu.items.play.slot", 13);
            int shopSlot = plugin.getConfig().getInt("menu.items.shop.slot", 11);
            int statsSlot = plugin.getConfig().getInt("menu.items.stats.slot", 15);

            if (slot == playSlot) {
                // Кнопка "Играть"
                player.closeInventory();
                String arena = plugin.getConfig().getString("menu.items.play.arena", "arena1");
                player.performCommand("bw join " + arena);
            } else if (slot == shopSlot) {
                // Кнопка "Магазин"
                plugin.getCoinsShopManager().openCoinsShop(player);
            } else if (slot == statsSlot) {
                // Кнопка "Статистика"
                player.closeInventory();
                player.performCommand("bw stats");
            }
            return;
        }

        // Магазин очков
        if (title.equals("§6§lМагазин очков")) {
            event.setCancelled(true);

            if (event.getCurrentItem() == null || event.getCurrentItem().getType() == Material.AIR) {
                return;
            }

            int slot = event.getSlot();

            if (slot == 13 && event.getCurrentItem().getType() == Material.IRON_CHESTPLATE) {
                // Покупка стартового набора
                plugin.getCoinsShopManager().buyStarterKit(player);
                // Обновляем меню
                plugin.getCoinsShopManager().openCoinsShop(player);
            } else if (slot == 22 && event.getCurrentItem().getType() == Material.ARROW) {
                // Кнопка "Назад"
                plugin.getCoinsShopManager().openMainMenu(player);
            }
        }
    }
}