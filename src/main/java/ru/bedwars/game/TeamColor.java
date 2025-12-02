package ru.bedwars.game;

/**
 * Перечисление цветов команд
 */
public enum TeamColor {
    RED("§cКрасная", 14),
    BLUE("§9Синяя", 11),
    GREEN("§aЗеленая", 13),
    YELLOW("§eЖелтая", 4);

    private final String displayName;
    private final int woolData;

    TeamColor(String displayName, int woolData) {
        this.displayName = displayName;
        this.woolData = woolData;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getWoolData() {
        return woolData;
    }
}