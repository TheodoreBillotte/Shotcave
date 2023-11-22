package fr.theobosse.shotcave.game.stats;

import java.util.HashMap;

public class GameStats {
    public enum StatName {
        DAMAGE_DEALT
    }

    private HashMap<StatName, Stat> stats;
}
