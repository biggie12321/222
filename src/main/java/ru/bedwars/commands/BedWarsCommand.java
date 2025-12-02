package ru.bedwars.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.bedwars.BedWarsPlugin;
import ru.bedwars.arena.Arena;
import ru.bedwars.game.TeamColor;
import ru.bedwars.stats.PlayerStats;

/**
 * Обработчик команд BedWars
 */
public class BedWarsCommand implements CommandExecutor {

    private final BedWarsPlugin plugin;

    public BedWarsCommand(BedWarsPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cЭта команда только для игроков!");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        if (subCommand.equals("join")) {
            return handleJoin(player, args);
        } else if (subCommand.equals("leave")) {
            return handleLeave(player);
        } else if (subCommand.equals("stats")) {
            return handleStats(player);
        } else if (subCommand.equals("setup")) {
            return handleSetup(player, args);
        } else if (subCommand.equals("delete")) {
            return handleDelete(player, args);
        } else if (subCommand.equals("list")) {
            return handleList(player);
        } else if (subCommand.equals("addshop")) {
            return handleAddShop(player);
        } else if (subCommand.equals("reloadshop")) {
            return handleReloadShop(player);
        } else {
            sendHelp(player);
            return true;
        }
    }

    /**
     * Отправить справку по командам
     */
    private void sendHelp(Player player) {
        player.sendMessage("§6§l========== §eBedWars Команды §6§l==========");
        player.sendMessage("§e/bw join <арена> §7- Присоединиться к арене");
        player.sendMessage("§e/bw leave §7- Покинуть арену");
        player.sendMessage("§e/bw stats §7- Посмотреть статистику");
        player.sendMessage("§e/bw list §7- Список всех арен");

        if (player.hasPermission("bedwars.admin")) {
            player.sendMessage("");
            player.sendMessage("§c§lАдмин команды:");
            player.sendMessage("§e/bw setup <название> §7- Начать настройку арены");
            player.sendMessage("§e/bw delete <название> §7- Удалить арену");
            player.sendMessage("§e/bw addshop §7- Создать торговца");
            player.sendMessage("§e/bw reloadshop §7- Перезагрузить магазин");
        }
    }

    /**
     * Обработка команды join
     */
    private boolean handleJoin(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage("§cИспользование: /bw join <арена>");
            return true;
        }

        String arenaName = args[1];
        plugin.getArenaManager().joinArena(player, arenaName);

        return true;
    }

    /**
     * Обработка команды leave
     */
    private boolean handleLeave(Player player) {
        Arena arena = plugin.getArenaManager().getPlayerArena(player);

        if (arena == null) {
            player.sendMessage(plugin.getMessage("not_in_game"));
            return true;
        }

        plugin.getArenaManager().leaveArena(player);
        return true;
    }

    /**
     * Обработка команды stats
     */
    private boolean handleStats(Player player) {
        PlayerStats stats = plugin.getStatsManager().getStats(player);

        player.sendMessage("§6§l========== §eВаша статистика §6§l==========");
        player.sendMessage("§eУбийств: §a" + stats.getKills());
        player.sendMessage("§eСмертей: §c" + stats.getDeaths());
        player.sendMessage("§eK/D: §b" + String.format("%.2f", stats.getKDRatio()));
        player.sendMessage("§eПобед: §a" + stats.getWins());
        player.sendMessage("§eПоражений: §c" + stats.getLosses());
        player.sendMessage("§eКроватей уничтожено: §6" + stats.getBedsDestroyed());

        return true;
    }

    /**
     * Обработка команды setup
     */
    private boolean handleSetup(Player player, String[] args) {
        if (!player.hasPermission("bedwars.admin")) {
            player.sendMessage("§cУ вас нет прав на эту команду!");
            return true;
        }

        if (args.length < 2) {
            sendSetupHelp(player);
            return true;
        }

        String subCmd = args[1].toLowerCase();

        if (subCmd.equals("cancel")) {
            plugin.getSetupManager().cancelSetup(player);
        } else if (subCmd.equals("world") && args.length >= 3) {
            plugin.getSetupManager().setWorld(player, args[2]);
        } else if (subCmd.equals("minplayers") && args.length >= 3) {
            try {
                int min = Integer.parseInt(args[2]);
                plugin.getSetupManager().setMinPlayers(player, min);
            } catch (NumberFormatException e) {
                player.sendMessage("§cУкажите число!");
            }
        } else if (subCmd.equals("maxplayers") && args.length >= 3) {
            try {
                int max = Integer.parseInt(args[2]);
                plugin.getSetupManager().setMaxPlayers(player, max);
            } catch (NumberFormatException e) {
                player.sendMessage("§cУкажите число!");
            }
        } else if (subCmd.equals("setspawn") && args.length >= 3) {
            try {
                TeamColor color = TeamColor.valueOf(args[2].toUpperCase());
                plugin.getSetupManager().setTeamSpawn(player, color);
            } catch (IllegalArgumentException e) {
                player.sendMessage("§cНеверный цвет команды! Используйте: RED, BLUE, GREEN, YELLOW");
            }
        } else if (subCmd.equals("setbed") && args.length >= 3) {
            try {
                TeamColor color = TeamColor.valueOf(args[2].toUpperCase());
                plugin.getSetupManager().setTeamBed(player, color);
            } catch (IllegalArgumentException e) {
                player.sendMessage("§cНеверный цвет команды! Используйте: RED, BLUE, GREEN, YELLOW");
            }
        } else if (subCmd.equals("addgen") && args.length >= 3) {
            String type = args[2].toLowerCase();
            if (type.equals("iron") || type.equals("gold") || type.equals("diamond")) {
                plugin.getSetupManager().addGenerator(player, type);
            } else {
                player.sendMessage("§cНеверный тип генератора! Используйте: iron, gold, diamond");
            }
        } else if (subCmd.equals("info")) {
            plugin.getSetupManager().showInfo(player);
        } else if (subCmd.equals("finish")) {
            plugin.getSetupManager().finishSetup(player);
        } else {
            // Начать новую настройку
            plugin.getSetupManager().startSetup(player, args[1]);
        }

        return true;
    }

    /**
     * Справка по командам настройки
     */
    private void sendSetupHelp(Player player) {
        player.sendMessage("§6§l========== §eSetup Команды §6§l==========");
        player.sendMessage("§e/bw setup <название> §7- Начать настройку");
        player.sendMessage("§e/bw setup world <мир> §7- Установить мир");
        player.sendMessage("§e/bw setup minplayers <число> §7- Минимум игроков");
        player.sendMessage("§e/bw setup maxplayers <число> §7- Максимум игроков");
        player.sendMessage("§e/bw setup setspawn <команда> §7- Установить спавн");
        player.sendMessage("§e/bw setup setbed <команда> §7- Установить кровать");
        player.sendMessage("§e/bw setup addgen <тип> §7- Добавить генератор");
        player.sendMessage("§e/bw setup info §7- Показать информацию");
        player.sendMessage("§e/bw setup finish §7- Завершить настройку");
        player.sendMessage("§e/bw setup cancel §7- Отменить");
    }

    /**
     * Обработка команды delete
     */
    private boolean handleDelete(Player player, String[] args) {
        if (!player.hasPermission("bedwars.admin")) {
            player.sendMessage("§cУ вас нет прав на эту команду!");
            return true;
        }

        if (args.length < 2) {
            player.sendMessage("§cИспользование: /bw delete <арена>");
            return true;
        }

        plugin.getSetupManager().deleteArena(player, args[1]);
        return true;
    }

    /**
     * Обработка команды list
     */
    private boolean handleList(Player player) {
        plugin.getSetupManager().listArenas(player);
        return true;
    }

    /**
     * Обработка команды addshop - создать торговца
     */
    private boolean handleAddShop(Player player) {
        if (!player.hasPermission("bedwars.admin")) {
            player.sendMessage("§cУ вас нет прав на эту команду!");
            return true;
        }

        org.bukkit.Location loc = player.getLocation();
        org.bukkit.entity.Villager villager = (org.bukkit.entity.Villager) player.getWorld()
                .spawnEntity(loc, org.bukkit.entity.EntityType.VILLAGER);

        villager.setCustomName("§6§lТорговец");
        villager.setCustomNameVisible(true);
        villager.setProfession(org.bukkit.entity.Villager.Profession.FARMER);

        // Делаем жителя неподвижным (для 1.5.2)
        try {
            villager.setVelocity(new org.bukkit.util.Vector(0, 0, 0));
            // Устанавливаем максимальное здоровье
            villager.setMaxHealth(9999.0);
            villager.setHealth(9999.0);
        } catch (Exception e) {
            // Игнорируем ошибки для совместимости
        }

        player.sendMessage("§aТорговец создан! Он защищен от урона и не может двигаться.");
        return true;
    }

    /**
     * Обработка команды reloadshop - перезагрузить магазин
     */
    private boolean handleReloadShop(Player player) {
        if (!player.hasPermission("bedwars.admin")) {
            player.sendMessage("§cУ вас нет прав на эту команду!");
            return true;
        }

        plugin.getShopManager().reload();
        player.sendMessage("§aМагазин успешно перезагружен из shop.yml!");
        return true;
    }
}