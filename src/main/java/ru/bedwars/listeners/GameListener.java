package ru.bedwars.listeners;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import ru.bedwars.BedWarsPlugin;
import ru.bedwars.arena.Arena;
import ru.bedwars.arena.ArenaState;

/**
 * Обработчик игровых событий
 */
public class GameListener implements Listener {

    private final BedWarsPlugin plugin;

    public GameListener(BedWarsPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Отслеживание размещения блоков
     */
    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Arena arena = plugin.getArenaManager().getPlayerArena(player);

        if (arena == null) {
            return;
        }

        if (arena.getState() != ArenaState.ACTIVE) {
            event.setCancelled(true);
            return;
        }

        // Записываем поставленный блок
        arena.onBlockPlace(event.getBlock().getLocation(), event.getBlock().getType(), event.getBlock().getData());
    }

    /**
     * Обработка ломания блоков
     */
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Arena arena = plugin.getArenaManager().getPlayerArena(player);

        if (arena == null) {
            return;
        }

        if (arena.getState() != ArenaState.ACTIVE) {
            event.setCancelled(true);
            return;
        }

        Block block = event.getBlock();

        // Проверка на кровать
        if (block.getType() == Material.BED_BLOCK) {
            boolean canBreak = arena.canBreakBed(block.getLocation(), player);

            if (!canBreak) {
                event.setCancelled(true);
                player.sendMessage("§cВы не можете сломать свою кровать!");
                return;
            }

            arena.onBedDestroy(block.getLocation(), player);
            plugin.getStatsManager().addBedDestroyed(player);
        } else {
            // Записываем сломанный блок
            arena.onBlockBreak(block.getLocation());
        }
    }

    /**
     * Обработка смерти игрока
     */
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        Arena arena = plugin.getArenaManager().getPlayerArena(player);

        if (arena == null) {
            return;
        }

        if (arena.getState() != ArenaState.ACTIVE) {
            return;
        }

        event.getDrops().clear();

        arena.onPlayerDeath(player);
        plugin.getStatsManager().addDeath(player);

        Player killer = player.getKiller();
        if (killer != null && killer instanceof Player) {
            plugin.getStatsManager().addKill(killer);
        }
    }

    /**
     * Запрет команд в игре
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        Arena arena = plugin.getArenaManager().getPlayerArena(player);

        if (arena == null) {
            return;
        }

        String command = event.getMessage().toLowerCase().split(" ")[0];

        // Разрешенные команды
        if (command.equals("/bw") || command.equals("/bedwars")) {
            return;
        }

        // Админ может использовать любые команды
        if (player.hasPermission("bedwars.admin")) {
            return;
        }

        // Блокируем все остальные команды
        event.setCancelled(true);
        player.sendMessage("§cВы не можете использовать команды во время игры!");
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        Arena arena = plugin.getArenaManager().getPlayerArena(player);

        if (arena == null) {
            return;
        }
    }
}