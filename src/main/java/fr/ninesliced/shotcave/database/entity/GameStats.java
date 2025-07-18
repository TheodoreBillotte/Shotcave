package fr.ninesliced.shotcave.database.entity;

import fr.ninesliced.shotcave.api.game.EndCause;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;

import java.util.ArrayList;
import java.util.List;

public class GameStats {

    private String name;

    private int players;
    private int floors;
    private EndCause endCause;

    private final List<PrimitivePlayerStats> playerStats;

    public GameStats() {
        this.name = "";
        this.players = 0;
        this.floors = 0;
        this.endCause = null;
        this.playerStats = new ArrayList<>();
    }

    public GameStats(
            String name,
            int players,
            int floors,
            EndCause endCause,
            List<PrimitivePlayerStats> playerStats
    ) {
        this.name        = name;
        this.players     = players;
        this.floors      = floors;
        this.endCause    = endCause;
        this.playerStats = playerStats;
    }

    public GameStats(IGame game, EndCause endCause) {
        this(
            game.getName(),
            game.getPlayers().size(),
            game.getStructure().getLevels().size(),
            endCause,
            game.getPlayers().stream()
                .map(IGamePlayer::getStats)
                .toList()
        );
    }

    public String getName() { return name; }
    public void getName(String name) { this.name = name; }

    public int getPlayers() { return players; }
    public void setPlayers(int players) { this.players = players; }

    public int getFloors() { return floors; }
    public void setFloors(int floors) { this.floors = floors; }

    public EndCause getEndCause() { return endCause; }
    public void setEndCause(EndCause endCause) { this.endCause = endCause; }

    public List<PrimitivePlayerStats> getPlayerStats() {
        return playerStats;
    }
}
