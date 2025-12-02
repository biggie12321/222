package ru.bedwars.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import ru.bedwars.BedWarsPlugin;
import ru.bedwars.arena.Arena;

/**
 * Обработчик событий игроков
 */
public class PlayerListener implements Listener {

    private final BedWarsPlugin plugin;

    public PlayerListener(BedWarsPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Обработка выхода игрока с сервера
     */
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Arena arena = plugin.getArenaManager().getPlayerArena(event.getPlayer());

        if (arena != null) {
            plugin.getArenaManager().leaveArena(event.getPlayer());
        }
    }
}