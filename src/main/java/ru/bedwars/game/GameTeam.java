package ru.bedwars.game;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Класс представляющий команду в игре
 */
public class GameTeam {

    private final TeamColor color;
    private final Location spawnLocation;
    private final Location bedLocation;
    private final List<Player> players;
    private boolean bedAlive;

    public GameTeam(TeamColor color, Location spawnLocation, Location bedLocation) {
        this.color = color;
        this.spawnLocation = spawnLocation;
        this.bedLocation = bedLocation;
        this.players = new ArrayList<Player>();
        this.bedAlive = true;
    }

    public TeamColor getColor() {
        return color;
    }

    public Location getSpawnLocation() {
        return spawnLocation;
    }

    public Location getBedLocation() {
        return bedLocation;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public void addPlayer(Player player) {
        if (!players.contains(player)) {
            players.add(player);
        }
    }

    public void removePlayer(Player player) {
        players.remove(player);
    }

    public boolean isBedAlive() {
        return bedAlive;
    }

    public void destroyBed() {
        this.bedAlive = false;
    }

    public void setBedAlive(boolean bedAlive) {
        this.bedAlive = bedAlive;
    }

    public int getAliveCount() {
        int count = 0;
        for (Player player : players) {
            if (player.isOnline()) {
                count++;
            }
        }
        return count;
    }

    public boolean isEliminated() {
        return !bedAlive && getAliveCount() == 0;
    }
}