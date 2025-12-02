package ru.bedwars.arena;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import ru.bedwars.BedWarsPlugin;
import ru.bedwars.game.GameTeam;
import ru.bedwars.game.TeamColor;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.Collection;

/**
 * Класс арены BedWars
 */
public class Arena {

    private final BedWarsPlugin plugin;
    private final String name;
    private final World world;
    private final int minPlayers;
    private final int maxPlayers;
    private final int waitingTime;
    private final int gameTime;
    private Location lobbyLocation;

    private ArenaState state;
    private final Map<TeamColor, GameTeam> teams;
    private final Map<Player, GameTeam> playerTeams;
    private final List<Location> ironGenerators;
    private final List<Location> goldGenerators;
    private final List<Location> diamondGenerators;
    private final Map<Location, BlockData> placedBlocks;
    private final List<Location> brokenBlocks;

    private int countdown;
    private int gameTimer;
    private Integer taskId;
    private Integer generatorTaskId;

    public Arena(BedWarsPlugin plugin, String name, World world, int minPlayers, int maxPlayers,
                 int waitingTime, int gameTime) {
        this.plugin = plugin;
        this.name = name;
        this.world = world;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.waitingTime = waitingTime;
        this.gameTime = gameTime;

        this.state = ArenaState.WAITING;
        this.teams = new HashMap<TeamColor, GameTeam>();
        this.playerTeams = new HashMap<Player, GameTeam>();
        this.ironGenerators = new ArrayList<Location>();
        this.goldGenerators = new ArrayList<Location>();
        this.diamondGenerators = new ArrayList<Location>();
        this.placedBlocks = new HashMap<Location, BlockData>();
        this.brokenBlocks = new ArrayList<Location>();

        this.countdown = waitingTime;
        this.gameTimer = gameTime;
    }

    public String getName() {
        return name;
    }

    public World getWorld() {
        return world;
    }

    public ArenaState getState() {
        return state;
    }

    public void setState(ArenaState state) {
        this.state = state;
    }

    public void setLobbyLocation(Location location) {
        this.lobbyLocation = location;
    }

    public Location getLobbyLocation() {
        return lobbyLocation;
    }

    public void addTeam(TeamColor color, Location spawn, Location bed) {
        teams.put(color, new GameTeam(color, spawn, bed));
    }

    public GameTeam getTeam(TeamColor color) {
        return teams.get(color);
    }

    public GameTeam getPlayerTeam(Player player) {
        return playerTeams.get(player);
    }

    public Collection<GameTeam> getTeams() {
        return teams.values();
    }

    public int getPlayersCount() {
        return playerTeams.size();
    }

    public boolean isFull() {
        return getPlayersCount() >= maxPlayers;
    }

    public void addIronGenerator(Location loc) {
        ironGenerators.add(loc);
    }

    public void addGoldGenerator(Location loc) {
        goldGenerators.add(loc);
    }

    public void addDiamondGenerator(Location loc) {
        diamondGenerators.add(loc);
    }

    /**
     * Добавить игрока в арену
     */
    public boolean joinPlayer(Player player) {
        if (state != ArenaState.WAITING && state != ArenaState.STARTING) {
            return false;
        }

        if (isFull()) {
            return false;
        }

        GameTeam selectedTeam = null;
        int minSize = Integer.MAX_VALUE;

        for (GameTeam team : teams.values()) {
            if (team.getPlayers().size() < minSize) {
                minSize = team.getPlayers().size();
                selectedTeam = team;
            }
        }

        if (selectedTeam == null) {
            return false;
        }

        selectedTeam.addPlayer(player);
        playerTeams.put(player, selectedTeam);

        plugin.getInventoryManager().saveInventory(player);

        player.getInventory().clear();
        player.getInventory().setHelmet(null);
        player.getInventory().setChestplate(null);
        player.getInventory().setLeggings(null);
        player.getInventory().setBoots(null);

        // Телепортация в лобби если игра не началась
        if (lobbyLocation != null) {
            player.teleport(lobbyLocation);
        } else {
            player.teleport(selectedTeam.getSpawnLocation());
        }

        // Установка цвета ника
        updatePlayerNameColor(player, selectedTeam);

        // Оповещение
        broadcastMessage("§e" + player.getName() + " §aприсоединился к игре! §7(" + getPlayersCount() + "/" + maxPlayers + ")");

        checkStart();

        return true;
    }

    /**
     * Удалить игрока из арены
     */
    public void leavePlayer(Player player) {
        GameTeam team = playerTeams.remove(player);
        if (team != null) {
            team.removePlayer(player);
        }

        // Удаляем из scoreboard team
        removePlayerFromScoreboardTeam(player);

        plugin.getArenaManager().removePlayerFromList(player);
        plugin.getInventoryManager().restoreInventory(player);

        player.teleport(world.getSpawnLocation());
        player.sendMessage(plugin.getMessage("left_arena"));

        // Сброс scoreboard
        player.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());

        if (state == ArenaState.ACTIVE) {
            checkWin();
        }
    }

    /**
     * Обновить цвет имени игрока
     */
    private void updatePlayerNameColor(Player player, GameTeam team) {
        Scoreboard scoreboard = getOrCreateScoreboard();
        Team scoreboardTeam = scoreboard.getTeam(team.getColor().name());

        if (scoreboardTeam == null) {
            scoreboardTeam = scoreboard.registerNewTeam(team.getColor().name());
            scoreboardTeam.setPrefix(getTeamPrefix(team.getColor()));
        }

        scoreboardTeam.addPlayer(player);
    }

    /**
     * Удалить игрока из scoreboard команды
     */
    private void removePlayerFromScoreboardTeam(Player player) {
        Scoreboard scoreboard = getOrCreateScoreboard();
        for (Team team : scoreboard.getTeams()) {
            team.removePlayer(player);
        }
    }

    /**
     * Получить префикс команды
     */
    private String getTeamPrefix(TeamColor color) {
        if (color == TeamColor.RED) return "§c";
        if (color == TeamColor.BLUE) return "§9";
        if (color == TeamColor.GREEN) return "§a";
        if (color == TeamColor.YELLOW) return "§e";
        return "§f";
    }

    /**
     * Получить или создать scoreboard
     */
    private Scoreboard getOrCreateScoreboard() {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        if (scoreboard == null) {
            scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        }
        return scoreboard;
    }

    private void checkStart() {
        if (state != ArenaState.WAITING && state != ArenaState.STARTING) {
            return;
        }

        if (getPlayersCount() >= minPlayers) {
            if (state == ArenaState.WAITING) {
                startCountdown();
            }
        } else {
            if (state == ArenaState.STARTING) {
                stopCountdown();
            }
        }
    }

    private void startCountdown() {
        state = ArenaState.STARTING;
        countdown = waitingTime;

        taskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(plugin, new Runnable() {
            public void run() {
                countdown--;

                if (countdown <= 0) {
                    startGame();
                } else if (countdown <= 10 || countdown % 10 == 0) {
                    broadcastMessage(plugin.getMessage("game_starting")
                            .replace("%seconds%", String.valueOf(countdown)));
                }
            }
        }, 0L, 20L);
    }

    private void stopCountdown() {
        state = ArenaState.WAITING;
        countdown = waitingTime;

        if (taskId != null) {
            Bukkit.getScheduler().cancelTask(taskId);
            taskId = null;
        }

        broadcastMessage("§cНедостаточно игроков! Ожидание...");
    }

    private void startGame() {
        state = ArenaState.ACTIVE;
        gameTimer = gameTime;

        if (taskId != null) {
            Bukkit.getScheduler().cancelTask(taskId);
        }

        broadcastMessage(plugin.getMessage("game_started"));

        // Телепортация игроков на спавны команд
        for (Map.Entry<Player, GameTeam> entry : playerTeams.entrySet()) {
            Player player = entry.getKey();
            GameTeam team = entry.getValue();

            player.teleport(team.getSpawnLocation());

            // Выдача стартового набора
            plugin.getCoinsShopManager().giveStarterKit(player);

            // Настройка scoreboard
            setupScoreboard(player);
        }

        placeBeds();
        startGenerators();

        taskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(plugin, new Runnable() {
            public void run() {
                gameTimer--;

                if (gameTimer <= 0) {
                    endGame(null);
                }

                updateScoreboards();
            }
        }, 0L, 20L);
    }

    private void placeBeds() {
        for (GameTeam team : teams.values()) {
            Location bedLoc = team.getBedLocation();
            if (bedLoc != null) {
                bedLoc.getBlock().setType(Material.BED_BLOCK);
                bedLoc.getBlock().setData((byte) 0);

                Location headLoc = bedLoc.clone().add(0, 0, 1);
                headLoc.getBlock().setType(Material.BED_BLOCK);
                headLoc.getBlock().setData((byte) 8);
            }
        }
    }

    private void startGenerators() {
        final int ironDelay = plugin.getConfig().getInt("generators.iron_delay", 40);
        final int goldDelay = plugin.getConfig().getInt("generators.gold_delay", 200);
        final int diamondDelay = plugin.getConfig().getInt("generators.diamond_delay", 600);

        generatorTaskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(plugin, new Runnable() {
            private int ticks = 0;

            public void run() {
                ticks++;

                if (ticks % ironDelay == 0) {
                    for (Location loc : ironGenerators) {
                        loc.getWorld().dropItem(loc, new ItemStack(Material.IRON_INGOT, 1));
                    }
                }

                if (ticks % goldDelay == 0) {
                    for (Location loc : goldGenerators) {
                        loc.getWorld().dropItem(loc, new ItemStack(Material.GOLD_INGOT, 1));
                    }
                }

                if (ticks % diamondDelay == 0) {
                    for (Location loc : diamondGenerators) {
                        loc.getWorld().dropItem(loc, new ItemStack(Material.DIAMOND, 1));
                    }
                }
            }
        }, 0L, 1L);
    }

    /**
     * Отследить размещение блока
     */
    public void onBlockPlace(Location location, Material material, byte data) {
        if (state == ArenaState.ACTIVE) {
            placedBlocks.put(location, new BlockData(material, data));
        }
    }

    /**
     * Отследить слом блока
     */
    public void onBlockBreak(Location location) {
        if (state == ArenaState.ACTIVE) {
            if (!placedBlocks.containsKey(location)) {
                Block block = location.getBlock();
                brokenBlocks.add(location);
            } else {
                placedBlocks.remove(location);
            }
        }
    }

    public boolean canBreakBed(Location bedLocation, Player breaker) {
        GameTeam targetTeam = null;

        for (GameTeam team : teams.values()) {
            Location teamBed = team.getBedLocation();
            if (teamBed != null && teamBed.distance(bedLocation) < 2.0) {
                targetTeam = team;
                break;
            }
        }

        if (targetTeam == null) {
            return true;
        }

        GameTeam breakerTeam = playerTeams.get(breaker);
        if (breakerTeam != null && breakerTeam.equals(targetTeam)) {
            return false;
        }

        return true;
    }

    public void onBedDestroy(Location bedLocation, Player breaker) {
        GameTeam targetTeam = null;

        for (GameTeam team : teams.values()) {
            Location teamBed = team.getBedLocation();
            if (teamBed != null && teamBed.distance(bedLocation) < 2.0) {
                targetTeam = team;
                break;
            }
        }

        if (targetTeam == null) {
            return;
        }

        targetTeam.destroyBed();
        broadcastMessage(plugin.getMessage("bed_destroyed")
                .replace("%team%", targetTeam.getColor().getDisplayName())
                .replace("%player%", breaker.getName()));

        checkWin();
    }

    public void onPlayerDeath(final Player player) {
        final GameTeam team = playerTeams.get(player);
        if (team == null) {
            return;
        }

        if (team.isBedAlive()) {
            player.sendMessage("§eВы возродитесь через §c5 §eсекунд...");

            Bukkit.getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
                public void run() {
                    if (player.isOnline() && playerTeams.containsKey(player)) {
                        player.teleport(team.getSpawnLocation());
                        player.sendMessage("§aВы возродились!");
                    }
                }
            }, 100L);
        } else {
            broadcastMessage(plugin.getMessage("player_eliminated")
                    .replace("%player%", player.getName()));
            leavePlayer(player);

            if (team.isEliminated()) {
                broadcastMessage(plugin.getMessage("team_eliminated")
                        .replace("%team%", team.getColor().getDisplayName()));
            }

            checkWin();
        }
    }

    private void checkWin() {
        if (state != ArenaState.ACTIVE) {
            return;
        }

        List<GameTeam> aliveTeams = new ArrayList<GameTeam>();

        for (GameTeam team : teams.values()) {
            if (!team.isEliminated()) {
                aliveTeams.add(team);
            }
        }

        if (aliveTeams.size() == 1) {
            endGame(aliveTeams.get(0));
        } else if (aliveTeams.size() == 0) {
            endGame(null);
        }
    }

    private void endGame(final GameTeam winner) {
        state = ArenaState.RESTARTING;

        if (taskId != null) {
            Bukkit.getScheduler().cancelTask(taskId);
            taskId = null;
        }

        if (generatorTaskId != null) {
            Bukkit.getScheduler().cancelTask(generatorTaskId);
            generatorTaskId = null;
        }

        if (winner != null) {
            broadcastMessage(plugin.getMessage("victory")
                    .replace("%team%", winner.getColor().getDisplayName()));

            for (Player player : winner.getPlayers()) {
                plugin.getStatsManager().addWin(player);
            }
        } else {
            broadcastMessage("§eИгра окончена! Ничья!");
        }

        Bukkit.getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
            public void run() {
                restart();
            }
        }, 200L);
    }

    private void restart() {
        // Восстановление блоков
        restoreBlocks();

        List<Player> playersToRemove = new ArrayList<Player>(playerTeams.keySet());
        for (Player player : playersToRemove) {
            leavePlayer(player);
        }

        for (GameTeam team : teams.values()) {
            team.getPlayers().clear();
            team.setBedAlive(true);
        }
        playerTeams.clear();

        state = ArenaState.WAITING;
        countdown = waitingTime;
        gameTimer = gameTime;

        for (GameTeam team : teams.values()) {
            if (team.getBedLocation() != null) {
                team.getBedLocation().getBlock().setType(Material.BED_BLOCK);
                team.getBedLocation().getBlock().setData((byte) 0);

                Location headLoc = team.getBedLocation().clone().add(0, 0, 1);
                headLoc.getBlock().setType(Material.BED_BLOCK);
                headLoc.getBlock().setData((byte) 8);
            }
        }
    }

    /**
     * Восстановить блоки после игры
     */
    private void restoreBlocks() {
        // Удаляем поставленные блоки
        for (Location loc : placedBlocks.keySet()) {
            loc.getBlock().setType(Material.AIR);
        }
        placedBlocks.clear();

        // Восстанавливаем сломанные блоки (если нужно)
        brokenBlocks.clear();
    }

    public void shutdown() {
        if (taskId != null) {
            Bukkit.getScheduler().cancelTask(taskId);
        }
        if (generatorTaskId != null) {
            Bukkit.getScheduler().cancelTask(generatorTaskId);
        }

        List<Player> playersToRemove = new ArrayList<Player>(playerTeams.keySet());
        for (Player player : playersToRemove) {
            leavePlayer(player);
        }
    }

    private void broadcastMessage(String message) {
        for (Player player : playerTeams.keySet()) {
            player.sendMessage(message);
        }
    }

    /**
     * Настроить scoreboard для игрока
     */
    private void setupScoreboard(Player player) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();

        // Создаем команды для цветов ников
        for (GameTeam team : teams.values()) {
            Team scoreboardTeam = scoreboard.registerNewTeam(team.getColor().name());
            scoreboardTeam.setPrefix(getTeamPrefix(team.getColor()));

            for (Player p : team.getPlayers()) {
                scoreboardTeam.addPlayer(p);
            }
        }

        Objective objective = scoreboard.registerNewObjective("bedwars", "dummy");
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        objective.setDisplayName("§6§lBED WARS");

        player.setScoreboard(scoreboard);
        updateScoreboard(player);
    }

    /**
     * Обновить скорборды для всех игроков
     */
    private void updateScoreboards() {
        for (Player player : playerTeams.keySet()) {
            updateScoreboard(player);
        }
    }

    /**
     * Обновить scoreboard для конкретного игрока
     */
    private void updateScoreboard(Player player) {
        Scoreboard scoreboard = player.getScoreboard();
        if (scoreboard == null) {
            return;
        }

        Objective objective = scoreboard.getObjective(DisplaySlot.SIDEBAR);
        if (objective == null) {
            return;
        }

        for (String entry : scoreboard.getEntries()) {
            scoreboard.resetScores(entry);
        }

        int line = 10;

        if (state == ArenaState.STARTING) {
            objective.getScore("§eСтарт через: §c" + countdown + "с").setScore(line--);
        } else if (state == ArenaState.ACTIVE) {
            int minutes = gameTimer / 60;
            int seconds = gameTimer % 60;
            objective.getScore("§eВремя: §a" + minutes + ":" + (seconds < 10 ? "0" : "") + seconds).setScore(line--);

            objective.getScore("§r").setScore(line--);

            for (GameTeam team : teams.values()) {
                if (!team.isEliminated()) {
                    String bedStatus = team.isBedAlive() ? "§a✓" : "§c✗";
                    int teamSize = team.getAliveCount();
                    objective.getScore(team.getColor().getDisplayName() + " " + bedStatus + " §7[" + teamSize + "]").setScore(line--);
                }
            }
        }

        objective.getScore(" ").setScore(line--);
        objective.getScore("§eИгроков: §a" + getPlayersCount()).setScore(line--);
    }

    /**
     * Вспомогательный класс для хранения данных блока
     */
    private static class BlockData {
        private final Material material;
        private final byte data;

        public BlockData(Material material, byte data) {
            this.material = material;
            this.data = data;
        }

        public Material getMaterial() {
            return material;
        }

        public byte getData() {
            return data;
        }
    }
}