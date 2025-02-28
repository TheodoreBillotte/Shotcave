package fr.ninesliced.shotcave.api.game;

public enum JoinStatus {
    /**
     * When players are in the waiting room and there are slots available
     */
    AVAILABLE,

    /**
     * When players are in the waiting room but the max number of players is reached
     */
    FULL,

    /**
     * When all players are in-game
     */
    IN_GAME
}
