package ru.bedwars.arena;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import ru.bedwars.BedWarsPlugin;
import ru.bedwars.game.TeamColor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Менеджер управления аренами
 */
public class ArenaManager {

    private final BedWarsPlugin plugin;
    private final Map<String, Arena> arenas;
    private final Map<Player, Arena> playerArenas;

    public ArenaManager(BedWarsPlugin plugin) {
        this.plugin = plugin;
        this.arenas = new HashMap<String, Arena>();
        this.playerArenas = new HashMap<Player, Arena>();
    }

    /**
     * Загрузить арены из конфигурации
     */
    public void loadArenas() {
        ConfigurationSection arenasSection = plugin.getConfig().getConfigurationSection("arenas");
        if (arenasSection == null) {
            plugin.getLogger().warning("Секция 'arenas' не найдена в config.yml!");
            return;
        }

        for (String arenaName : arenasSection.getKeys(false)) {
            try {
                loadArena(arenaName);
                plugin.getLogger().info("Арена '" + arenaName + "' загружена!");
            } catch (Exception e) {
                plugin.getLogger().severe("Ошибка загрузки арены '" + arenaName + "': " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /**
     * Загрузить конкретную арену
     */
    public void loadArena(String arenaName) {
        String path = "arenas." + arenaName;

        // Получение основных параметров
        String worldName = plugin.getConfig().getString(path + ".world");
        World world = Bukkit.getWorld(worldName);

        if (world == null) {
            plugin.getLogger().warning("Мир '" + worldName + "' для арены '" + arenaName + "' не найден!");
            return;
        }

        int minPlayers = plugin.getConfig().getInt(path + ".min_players", 2);
        int maxPlayers = plugin.getConfig().getInt(path + ".max_players", 8);
        int waitingTime = plugin.getConfig().getInt(path + ".waiting_time", 60);
        int gameTime = plugin.getConfig().getInt(path + ".game_time", 1200);

        // Создание арены
        Arena arena = new Arena(plugin, arenaName, world, minPlayers, maxPlayers, waitingTime, gameTime);

        // Загрузка команд
        ConfigurationSection teamsSection = plugin.getConfig().getConfigurationSection(path + ".teams");
        if (teamsSection != null) {
            for (String teamName : teamsSection.getKeys(false)) {
                try {
                    TeamColor color = TeamColor.valueOf(teamName);

                    String spawnStr = plugin.getConfig().getString(path + ".teams." + teamName + ".spawn");
                    String bedStr = plugin.getConfig().getString(path + ".teams." + teamName + ".bed");

                    Location spawn = parseLocation(world, spawnStr);
                    Location bed = parseLocation(world, bedStr);

                    arena.addTeam(color, spawn, bed);
                } catch (Exception e) {
                    plugin.getLogger().warning("Ошибка загрузки команды " + teamName + ": " + e.getMessage());
                }
            }
        }

        // Загрузка генераторов
        ConfigurationSection gensSection = plugin.getConfig().getConfigurationSection(path + ".generators");
        if (gensSection != null) {
            // Железные генераторы
            List<String> ironGens = plugin.getConfig().getStringList(path + ".generators.iron");
            for (String locStr : ironGens) {
                arena.addIronGenerator(parseLocation(world, locStr));
            }

            // Золотые генераторы
            List<String> goldGens = plugin.getConfig().getStringList(path + ".generators.gold");
            for (String locStr : goldGens) {
                arena.addGoldGenerator(parseLocation(world, locStr));
            }

            // Алмазные генераторы
            List<String> diamondGens = plugin.getConfig().getStringList(path + ".generators.diamond");
            for (String locStr : diamondGens) {
                arena.addDiamondGenerator(parseLocation(world, locStr));
            }
        }

        arenas.put(arenaName, arena);
    }

    /**
     * Парсинг локации из строки формата "x:y:z"
     */
    private Location parseLocation(World world, String str) {
        String[] parts = str.split(":");
        double x = Double.parseDouble(parts[0]);
        double y = Double.parseDouble(parts[1]);
        double z = Double.parseDouble(parts[2]);
        return new Location(world, x, y, z);
    }

    /**
     * Получить арену по имени
     */
    public Arena getArena(String name) {
        return arenas.get(name);
    }

    /**
     * Получить арену игрока
     */
    public Arena getPlayerArena(Player player) {
        return playerArenas.get(player);
    }

    /**
     * Игрок присоединяется к арене
     */
    public boolean joinArena(Player player, String arenaName) {
        Arena arena = arenas.get(arenaName);

        if (arena == null) {
            player.sendMessage(plugin.getMessage("arena_not_found"));
            return false;
        }

        if (playerArenas.containsKey(player)) {
            player.sendMessage(plugin.getMessage("already_in_game"));
            return false;
        }

        if (arena.isFull()) {
            player.sendMessage(plugin.getMessage("arena_full"));
            return false;
        }

        if (arena.joinPlayer(player)) {
            playerArenas.put(player, arena);
            return true;
        }

        return false;
    }

    /**
     * Игрок покидает арену
     */
    public void leaveArena(Player player) {
        Arena arena = playerArenas.remove(player);
        if (arena != null) {
            arena.leavePlayer(player);
        }
    }

    /**
     * Остановить все арены
     */
    public void shutdownAll() {
        for (Arena arena : arenas.values()) {
            arena.shutdown();
        }
        arenas.clear();
        playerArenas.clear();
    }

    /**
     * Получить все арены
     */
    public Map<String, Arena> getArenas() {
        return arenas;
    }

    /**
     * Выгрузить арену (для удаления)
     */
    public void unloadArena(String arenaName) {
        Arena arena = arenas.remove(arenaName);
        if (arena != null) {
            arena.shutdown();
        }
    }
}