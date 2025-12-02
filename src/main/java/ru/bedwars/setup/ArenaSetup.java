package ru.bedwars.setup;

import org.bukkit.Location;
import ru.bedwars.game.TeamColor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Класс для временного хранения данных настройки арены
 */
public class ArenaSetup {

    private final String name;
    private String world;
    private int minPlayers;
    private int maxPlayers;
    private final Map<TeamColor, Location> teamSpawns;
    private final Map<TeamColor, Location> teamBeds;
    private final Map<String, List<Location>> generators;

    public ArenaSetup(String name) {
        this.name = name;
        this.minPlayers = 2;
        this.maxPlayers = 8;
        this.teamSpawns = new HashMap<TeamColor, Location>();
        this.teamBeds = new HashMap<TeamColor, Location>();
        this.generators = new HashMap<String, List<Location>>();
        this.generators.put("iron", new ArrayList<Location>());
        this.generators.put("gold", new ArrayList<Location>());
        this.generators.put("diamond", new ArrayList<Location>());
    }

    public String getName() {
        return name;
    }

    public String getWorld() {
        return world;
    }

    public void setWorld(String world) {
        this.world = world;
    }

    public int getMinPlayers() {
        return minPlayers;
    }

    public void setMinPlayers(int minPlayers) {
        this.minPlayers = minPlayers;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public void setTeamSpawn(TeamColor color, Location location) {
        teamSpawns.put(color, location);
    }

    public Location getTeamSpawn(TeamColor color) {
        return teamSpawns.get(color);
    }

    public void setTeamBed(TeamColor color, Location location) {
        teamBeds.put(color, location);
    }

    public Location getTeamBed(TeamColor color) {
        return teamBeds.get(color);
    }

    public void addGenerator(String type, Location location) {
        if (generators.containsKey(type)) {
            generators.get(type).add(location);
        }
    }

    public List<Location> getGenerators(String type) {
        return generators.get(type);
    }

    /**
     * Проверить заполненность всех обязательных параметров
     */
    public String validate() {
        if (world == null) {
            return "Не установлен мир! Используйте /bw setup world <мир>";
        }

        if (minPlayers < 1) {
            return "Минимум игроков должен быть больше 0!";
        }

        if (maxPlayers < minPlayers) {
            return "Максимум игроков не может быть меньше минимума!";
        }

        // Проверка хотя бы 2 команд
        int teamsWithSpawn = 0;
        int teamsWithBed = 0;

        for (TeamColor color : TeamColor.values()) {
            if (teamSpawns.containsKey(color)) teamsWithSpawn++;
            if (teamBeds.containsKey(color)) teamsWithBed++;
        }

        if (teamsWithSpawn < 2) {
            return "Нужно установить спавны минимум для 2 команд!";
        }

        if (teamsWithBed < 2) {
            return "Нужно установить кровати минимум для 2 команд!";
        }

        // Проверка генераторов (необязательно, но желательно)
        if (generators.get("iron").isEmpty()) {
            return "§eРекомендуется добавить хотя бы один генератор железа!";
        }

        return null; // Всё в порядке
    }
}