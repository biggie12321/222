package ru.bedwars.arena;

/**
 * Перечисление состояний арены
 */
public enum ArenaState {
    WAITING,     // Ожидание игроков
    STARTING,    // Обратный отсчет перед началом
    ACTIVE,      // Игра идет
    RESTARTING   // Перезапуск арены после окончания
}