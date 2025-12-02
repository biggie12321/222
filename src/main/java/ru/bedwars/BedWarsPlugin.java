package ru.bedwars;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import ru.bedwars.arena.ArenaManager;
import ru.bedwars.commands.BedWarsCommand;
import ru.bedwars.listeners.GameListener;
import ru.bedwars.listeners.MenuListener;
import ru.bedwars.listeners.PlayerListener;
import ru.bedwars.listeners.ShopListener;
import ru.bedwars.setup.SetupManager;
import ru.bedwars.shop.CoinsShopManager;
import ru.bedwars.shop.ShopManager;
import ru.bedwars.stats.StatsManager;
import ru.bedwars.utils.InventoryManager;

public class BedWarsPlugin extends JavaPlugin {

    private static BedWarsPlugin instance;
    private ArenaManager arenaManager;
    private StatsManager statsManager;
    private SetupManager setupManager;
    private ShopManager shopManager;
    private InventoryManager inventoryManager;
    private CoinsShopManager coinsShopManager;

    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        this.arenaManager = new ArenaManager(this);
        this.statsManager = new StatsManager(this);
        this.setupManager = new SetupManager(this);
        this.shopManager = new ShopManager(this);
        this.inventoryManager = new InventoryManager(this);
        this.coinsShopManager = new CoinsShopManager(this);

        if (!new java.io.File(getDataFolder(), "shop.yml").exists()) {
            saveResource("shop.yml", false);
        }

        if (!new java.io.File(getDataFolder(), "menu.yml").exists()) {
            saveResource("menu.yml", false);
        }

        getCommand("bw").setExecutor(new BedWarsCommand(this));
        getCommand("bedwars").setExecutor(new BedWarsCommand(this));

        Bukkit.getPluginManager().registerEvents(new PlayerListener(this), this);
        Bukkit.getPluginManager().registerEvents(new GameListener(this), this);
        Bukkit.getPluginManager().registerEvents(new ShopListener(this), this);
        Bukkit.getPluginManager().registerEvents(new MenuListener(this), this);

        arenaManager.loadArenas();

        getLogger().info("BedWars плагин успешно загружен!");
    }

    public void onDisable() {
        if (statsManager != null) {
            statsManager.saveAll();
        }

        if (arenaManager != null) {
            arenaManager.shutdownAll();
        }

        getLogger().info("BedWars плагин выгружен!");
    }

    public static BedWarsPlugin getInstance() {
        return instance;
    }

    public ArenaManager getArenaManager() {
        return arenaManager;
    }

    public StatsManager getStatsManager() {
        return statsManager;
    }

    public SetupManager getSetupManager() {
        return setupManager;
    }

    public ShopManager getShopManager() {
        return shopManager;
    }

    public InventoryManager getInventoryManager() {
        return inventoryManager;
    }

    public CoinsShopManager getCoinsShopManager() {
        return coinsShopManager;
    }

    public String getMessage(String key) {
        String message = getConfig().getString("messages." + key);
        if (message == null) {
            return "§cСообщение не найдено: " + key;
        }
        String prefix = getConfig().getString("messages.prefix", "§6[BedWars] §r");
        return prefix + message;
    }

    public String getMessageRaw(String key) {
        String message = getConfig().getString("messages." + key);
        if (message == null) {
            return "Сообщение не найдено: " + key;
        }
        return message;
    }
}