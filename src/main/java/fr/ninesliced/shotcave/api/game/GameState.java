package fr.ninesliced.shotcave.api.game;

public enum GameState {
    /**
     * When the game is waiting for players to start
     */
    WAITING,

    /**
     * When players are in-game
     */
    IN_GAME,

    /**
     * When the game is ending (e.g. lost, stopped, or won)
     */
    ENDING
}
