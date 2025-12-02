package ru.bedwars.setup;

import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import ru.bedwars.BedWarsPlugin;
import ru.bedwars.game.TeamColor;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Менеджер настройки арен в игре
 */
public class SetupManager {

    private final BedWarsPlugin plugin;
    private final Map<Player, ArenaSetup> setupSessions;

    public SetupManager(BedWarsPlugin plugin) {
        this.plugin = plugin;
        this.setupSessions = new HashMap<Player, ArenaSetup>();
    }

    /**
     * Начать настройку новой арены
     */
    public void startSetup(Player player, String arenaName) {
        if (setupSessions.containsKey(player)) {
            player.sendMessage("§cВы уже настраиваете арену! Используйте §e/bw setup cancel §cдля отмены.");
            return;
        }

        if (plugin.getArenaManager().getArena(arenaName) != null) {
            player.sendMessage("§cАрена с таким именем уже существует!");
            return;
        }

        ArenaSetup setup = new ArenaSetup(arenaName);
        setupSessions.put(player, setup);

        player.sendMessage("§a§l========================================");
        player.sendMessage("§6Начата настройка арены: §e" + arenaName);
        player.sendMessage("§a§l========================================");
        player.sendMessage("§7Используйте следующие команды:");
        player.sendMessage("§e/bw setup world <мир> §7- Установить мир");
        player.sendMessage("§e/bw setup minplayers <число> §7- Минимум игроков");
        player.sendMessage("§e/bw setup maxplayers <число> §7- Максимум игроков");
        player.sendMessage("§e/bw setup setspawn <команда> §7- Установить спавн (RED/BLUE/GREEN/YELLOW)");
        player.sendMessage("§e/bw setup setbed <команда> §7- Установить кровать");
        player.sendMessage("§e/bw setup addgen <тип> §7- Добавить генератор (iron/gold/diamond)");
        player.sendMessage("§e/bw setup finish §7- Завершить и сохранить");
        player.sendMessage("§e/bw setup cancel §7- Отменить настройку");
    }

    /**
     * Отменить настройку
     */
    public void cancelSetup(Player player) {
        if (!setupSessions.containsKey(player)) {
            player.sendMessage("§cВы не настраиваете арену!");
            return;
        }

        setupSessions.remove(player);
        player.sendMessage("§eНастройка арены отменена.");
    }

    /**
     * Установить мир арены
     */
    public void setWorld(Player player, String worldName) {
        ArenaSetup setup = getSetup(player);
        if (setup == null) return;

        setup.setWorld(worldName);
        player.sendMessage("§aМир установлен: §e" + worldName);
    }

    /**
     * Установить минимум игроков
     */
    public void setMinPlayers(Player player, int minPlayers) {
        ArenaSetup setup = getSetup(player);
        if (setup == null) return;

        setup.setMinPlayers(minPlayers);
        player.sendMessage("§aМинимум игроков: §e" + minPlayers);
    }

    /**
     * Установить максимум игроков
     */
    public void setMaxPlayers(Player player, int maxPlayers) {
        ArenaSetup setup = getSetup(player);
        if (setup == null) return;

        setup.setMaxPlayers(maxPlayers);
        player.sendMessage("§aМаксимум игроков: §e" + maxPlayers);
    }

    /**
     * Установить спавн команды
     */
    public void setTeamSpawn(Player player, TeamColor color) {
        ArenaSetup setup = getSetup(player);
        if (setup == null) return;

        Location loc = player.getLocation();
        setup.setTeamSpawn(color, loc);
        player.sendMessage("§aСпавн команды §e" + color.name() + " §aустановлен на вашей позиции!");
        player.sendMessage("§7X: " + loc.getBlockX() + " Y: " + loc.getBlockY() + " Z: " + loc.getBlockZ());
    }

    /**
     * Установить кровать команды
     */
    public void setTeamBed(Player player, TeamColor color) {
        ArenaSetup setup = getSetup(player);
        if (setup == null) return;

        Location loc = player.getLocation();
        setup.setTeamBed(color, loc);
        player.sendMessage("§aКровать команды §e" + color.name() + " §aустановлена на вашей позиции!");
        player.sendMessage("§7X: " + loc.getBlockX() + " Y: " + loc.getBlockY() + " Z: " + loc.getBlockZ());
    }

    /**
     * Добавить генератор
     */
    public void addGenerator(Player player, String type) {
        ArenaSetup setup = getSetup(player);
        if (setup == null) return;

        Location loc = player.getLocation();
        setup.addGenerator(type.toLowerCase(), loc);
        player.sendMessage("§aГенератор §e" + type.toUpperCase() + " §aдобавлен на вашей позиции!");
        player.sendMessage("§7X: " + loc.getBlockX() + " Y: " + loc.getBlockY() + " Z: " + loc.getBlockZ());
    }

    /**
     * Завершить настройку и сохранить
     */
    public void finishSetup(Player player) {
        ArenaSetup setup = getSetup(player);
        if (setup == null) return;

        // Проверка на заполненность всех параметров
        String error = setup.validate();
        if (error != null) {
            player.sendMessage("§c" + error);
            return;
        }

        // Сохранение в config.yml
        saveToConfig(setup);

        // Загрузка арены
        plugin.getArenaManager().loadArena(setup.getName());

        setupSessions.remove(player);
        player.sendMessage("§a§l========================================");
        player.sendMessage("§aАрена §e" + setup.getName() + " §aуспешно создана!");
        player.sendMessage("§7Используйте §e/bw join " + setup.getName() + " §7для входа");
        player.sendMessage("§a§l========================================");
    }

    /**
     * Показать информацию о текущей настройке
     */
    public void showInfo(Player player) {
        ArenaSetup setup = getSetup(player);
        if (setup == null) return;

        player.sendMessage("§6§l========== Настройка арены ==========");
        player.sendMessage("§eНазвание: §a" + setup.getName());
        player.sendMessage("§eМир: §a" + (setup.getWorld() != null ? setup.getWorld() : "§cНе установлен"));
        player.sendMessage("§eИгроков: §a" + setup.getMinPlayers() + "-" + setup.getMaxPlayers());
        player.sendMessage("");
        player.sendMessage("§eКоманды:");
        for (TeamColor color : TeamColor.values()) {
            Location spawn = setup.getTeamSpawn(color);
            Location bed = setup.getTeamBed(color);
            String spawnStr = spawn != null ? "§a✓" : "§c✗";
            String bedStr = bed != null ? "§a✓" : "§c✗";
            player.sendMessage("  §e" + color.name() + ": Спавн " + spawnStr + " Кровать " + bedStr);
        }
        player.sendMessage("");
        player.sendMessage("§eГенераторы:");
        player.sendMessage("  §7Железо: §a" + setup.getGenerators("iron").size());
        player.sendMessage("  §7Золото: §a" + setup.getGenerators("gold").size());
        player.sendMessage("  §7Алмазы: §a" + setup.getGenerators("diamond").size());
    }

    /**
     * Получить текущую сессию настройки игрока
     */
    private ArenaSetup getSetup(Player player) {
        if (!setupSessions.containsKey(player)) {
            player.sendMessage("§cВы не настраиваете арену! Используйте §e/bw setup <название>");
            return null;
        }
        return setupSessions.get(player);
    }

    /**
     * Сохранить арену в config.yml
     */
    private void saveToConfig(ArenaSetup setup) {
        String path = "arenas." + setup.getName();

        plugin.getConfig().set(path + ".world", setup.getWorld());
        plugin.getConfig().set(path + ".min_players", setup.getMinPlayers());
        plugin.getConfig().set(path + ".max_players", setup.getMaxPlayers());
        plugin.getConfig().set(path + ".waiting_time", 60);
        plugin.getConfig().set(path + ".game_time", 1200);

        // Сохранение команд
        for (TeamColor color : TeamColor.values()) {
            Location spawn = setup.getTeamSpawn(color);
            Location bed = setup.getTeamBed(color);

            if (spawn != null) {
                plugin.getConfig().set(path + ".teams." + color.name() + ".spawn", locationToString(spawn));
            }
            if (bed != null) {
                plugin.getConfig().set(path + ".teams." + color.name() + ".bed", locationToString(bed));
            }
        }

        // Сохранение генераторов
        saveGenerators(path, "iron", setup.getGenerators("iron"));
        saveGenerators(path, "gold", setup.getGenerators("gold"));
        saveGenerators(path, "diamond", setup.getGenerators("diamond"));

        plugin.saveConfig();
    }

    /**
     * Сохранить генераторы в конфиг
     */
    private void saveGenerators(String path, String type, List<Location> generators) {
        List<String> genStrings = new ArrayList<String>();
        for (Location loc : generators) {
            genStrings.add(locationToString(loc));
        }
        plugin.getConfig().set(path + ".generators." + type, genStrings);
    }

    /**
     * Конвертировать локацию в строку
     */
    private String locationToString(Location loc) {
        return loc.getBlockX() + ":" + loc.getBlockY() + ":" + loc.getBlockZ();
    }

    /**
     * Удалить арену
     */
    public void deleteArena(Player player, String arenaName) {
        if (plugin.getArenaManager().getArena(arenaName) == null) {
            player.sendMessage("§cАрена не найдена!");
            return;
        }

        plugin.getConfig().set("arenas." + arenaName, null);
        plugin.saveConfig();
        plugin.getArenaManager().unloadArena(arenaName);

        player.sendMessage("§aАрена §e" + arenaName + " §aудалена!");
    }

    /**
     * Показать список всех арен
     */
    public void listArenas(Player player) {
        ConfigurationSection arenasSection = plugin.getConfig().getConfigurationSection("arenas");
        if (arenasSection == null || arenasSection.getKeys(false).isEmpty()) {
            player.sendMessage("§eНет созданных арен.");
            return;
        }

        player.sendMessage("§6§l========== Арены ==========");
        for (String arenaName : arenasSection.getKeys(false)) {
            String world = plugin.getConfig().getString("arenas." + arenaName + ".world");
            int min = plugin.getConfig().getInt("arenas." + arenaName + ".min_players");
            int max = plugin.getConfig().getInt("arenas." + arenaName + ".max_players");
            player.sendMessage("§e" + arenaName + " §7- Мир: §a" + world + " §7Игроки: §a" + min + "-" + max);
        }
    }
}