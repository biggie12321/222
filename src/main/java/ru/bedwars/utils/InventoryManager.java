package ru.bedwars.utils;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import ru.bedwars.BedWarsPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Менеджер сохранения и восстановления инвентарей игроков
 */
public class InventoryManager {

    private final BedWarsPlugin plugin;
    private final Map<UUID, SavedInventory> savedInventories;

    public InventoryManager(BedWarsPlugin plugin) {
        this.plugin = plugin;
        this.savedInventories = new HashMap<UUID, SavedInventory>();
    }

    /**
     * Сохранить инвентарь игрока перед входом в арену
     */
    public void saveInventory(Player player) {
        UUID uuid = player.getUniqueId();

        ItemStack[] contents = player.getInventory().getContents();
        ItemStack[] armor = new ItemStack[4];
        armor[0] = player.getInventory().getHelmet();
        armor[1] = player.getInventory().getChestplate();
        armor[2] = player.getInventory().getLeggings();
        armor[3] = player.getInventory().getBoots();

        SavedInventory saved = new SavedInventory(contents, armor);
        savedInventories.put(uuid, saved);
    }

    /**
     * Восстановить инвентарь игрока после выхода из арены
     */
    public void restoreInventory(Player player) {
        UUID uuid = player.getUniqueId();

        if (!savedInventories.containsKey(uuid)) {
            // Если инвентарь не сохранен, просто очищаем
            player.getInventory().clear();
            player.getInventory().setHelmet(null);
            player.getInventory().setChestplate(null);
            player.getInventory().setLeggings(null);
            player.getInventory().setBoots(null);
            return;
        }

        SavedInventory saved = savedInventories.remove(uuid);

        // Очищаем текущий инвентарь
        player.getInventory().clear();
        player.getInventory().setHelmet(null);
        player.getInventory().setChestplate(null);
        player.getInventory().setLeggings(null);
        player.getInventory().setBoots(null);

        // Восстанавливаем содержимое
        player.getInventory().setContents(saved.getContents());
        player.getInventory().setHelmet(saved.getArmor()[0]);
        player.getInventory().setChestplate(saved.getArmor()[1]);
        player.getInventory().setLeggings(saved.getArmor()[2]);
        player.getInventory().setBoots(saved.getArmor()[3]);
    }

    /**
     * Очистить все сохраненные инвентари (при выключении плагина)
     */
    public void clearAll() {
        savedInventories.clear();
    }

    /**
     * Класс для хранения сохраненного инвентаря
     */
    private static class SavedInventory {
        private final ItemStack[] contents;
        private final ItemStack[] armor;

        public SavedInventory(ItemStack[] contents, ItemStack[] armor) {
            this.contents = contents.clone();
            this.armor = armor.clone();
        }

        public ItemStack[] getContents() {
            return contents;
        }

        public ItemStack[] getArmor() {
            return armor;
        }
    }
}