package ru.bedwars.stats;

/**
 * Класс хранения статистики игрока
 */
public class PlayerStats {

    private int kills;
    private int deaths;
    private int wins;
    private int losses;
    private int bedsDestroyed;
    private int coins;

    public PlayerStats(int kills, int deaths, int wins, int losses, int bedsDestroyed, int coins) {
        this.kills = kills;
        this.deaths = deaths;
        this.wins = wins;
        this.losses = losses;
        this.bedsDestroyed = bedsDestroyed;
        this.coins = coins;
    }

    public int getKills() {
        return kills;
    }

    public int getDeaths() {
        return deaths;
    }

    public int getWins() {
        return wins;
    }

    public int getLosses() {
        return losses;
    }

    public int getBedsDestroyed() {
        return bedsDestroyed;
    }

    public int getCoins() {
        return coins;
    }

    public double getKDRatio() {
        if (deaths == 0) {
            return kills;
        }
        return (double) kills / (double) deaths;
    }

    public void addKill() {
        kills++;
    }

    public void addDeath() {
        deaths++;
    }

    public void addWin() {
        wins++;
    }

    public void addLoss() {
        losses++;
    }

    public void addBedDestroyed() {
        bedsDestroyed++;
    }

    public void addCoins(int amount) {
        coins += amount;
    }

    public void removeCoins(int amount) {
        coins -= amount;
        if (coins < 0) {
            coins = 0;
        }
    }
}