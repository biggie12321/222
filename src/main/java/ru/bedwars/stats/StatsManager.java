package ru.bedwars.stats;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import ru.bedwars.BedWarsPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Менеджер статистики игроков
 */
public class StatsManager {

    private final BedWarsPlugin plugin;
    private final File statsFile;
    private FileConfiguration statsConfig;
    private final Map<UUID, PlayerStats> statsCache;

    public StatsManager(BedWarsPlugin plugin) {
        this.plugin = plugin;
        this.statsFile = new File(plugin.getDataFolder(), "stats.yml");
        this.statsCache = new HashMap<UUID, PlayerStats>();

        loadStats();
    }

    private void loadStats() {
        if (!statsFile.exists()) {
            try {
                statsFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Не удалось создать файл stats.yml: " + e.getMessage());
            }
        }

        statsConfig = YamlConfiguration.loadConfiguration(statsFile);
    }

    public PlayerStats getStats(Player player) {
        UUID uuid = player.getUniqueId();

        if (statsCache.containsKey(uuid)) {
            return statsCache.get(uuid);
        }

        String path = "players." + uuid.toString();
        int kills = statsConfig.getInt(path + ".kills", 0);
        int deaths = statsConfig.getInt(path + ".deaths", 0);
        int wins = statsConfig.getInt(path + ".wins", 0);
        int losses = statsConfig.getInt(path + ".losses", 0);
        int bedsDestroyed = statsConfig.getInt(path + ".beds_destroyed", 0);
        int coins = statsConfig.getInt(path + ".coins", 0);

        PlayerStats stats = new PlayerStats(kills, deaths, wins, losses, bedsDestroyed, coins);
        statsCache.put(uuid, stats);

        return stats;
    }

    public void addKill(Player player) {
        PlayerStats stats = getStats(player);
        stats.addKill();
        stats.addCoins(2); // +2 очка за убийство
        savePlayerStats(player, stats);
        player.sendMessage("§a+2 очка за убийство!");
    }

    public void addDeath(Player player) {
        PlayerStats stats = getStats(player);
        stats.addDeath();
        savePlayerStats(player, stats);
    }

    public void addWin(Player player) {
        PlayerStats stats = getStats(player);
        stats.addWin();
        stats.addCoins(25); // +25 очков за победу
        savePlayerStats(player, stats);
        player.sendMessage("§6§l+25 очков за победу!");
    }

    public void addLoss(Player player) {
        PlayerStats stats = getStats(player);
        stats.addLoss();
        savePlayerStats(player, stats);
    }

    public void addBedDestroyed(Player player) {
        PlayerStats stats = getStats(player);
        stats.addBedDestroyed();
        stats.addCoins(5); // +5 очков за слом кровати
        savePlayerStats(player, stats);
        player.sendMessage("§e+5 очков за уничтожение кровати!");
    }

    public boolean hasCoins(Player player, int amount) {
        PlayerStats stats = getStats(player);
        return stats.getCoins() >= amount;
    }

    public void removeCoins(Player player, int amount) {
        PlayerStats stats = getStats(player);
        stats.removeCoins(amount);
        savePlayerStats(player, stats);
    }

    private void savePlayerStats(Player player, PlayerStats stats) {
        String path = "players." + player.getUniqueId().toString();
        statsConfig.set(path + ".kills", stats.getKills());
        statsConfig.set(path + ".deaths", stats.getDeaths());
        statsConfig.set(path + ".wins", stats.getWins());
        statsConfig.set(path + ".losses", stats.getLosses());
        statsConfig.set(path + ".beds_destroyed", stats.getBedsDestroyed());
        statsConfig.set(path + ".coins", stats.getCoins());

        try {
            statsConfig.save(statsFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Ошибка сохранения статистики: " + e.getMessage());
        }
    }

    public void saveAll() {
        try {
            statsConfig.save(statsFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Ошибка сохранения статистики: " + e.getMessage());
        }
    }
}