package fr.ninesliced.shotcave.database.entity;

import fr.ninesliced.shotcave.api.game.EndCause;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import org.bson.codecs.pojo.annotations.BsonProperty;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

public class GameStats {

    private String name;

    private int players;
    private int floors;
    private EndCause endCause;
    private long duration;
    private long startTime;

    @BsonProperty("playerStats")
    private List<PrimitivePlayerStats> playerStats;

    public GameStats() {
        this.name = "";
        this.players = 0;
        this.floors = 0;
        this.endCause = null;
        this.playerStats = new ArrayList<>();
        this.duration = 0;
        this.startTime = 0;
    }

    public GameStats(
            String name,
            int players,
            int floors,
            EndCause endCause,
            List<PrimitivePlayerStats> playerStats,
            long duration,
            long startTime
    ) {
        this.name        = name;
        this.players     = players;
        this.floors      = floors;
        this.endCause    = endCause;
        this.playerStats = playerStats;
        this.duration    = duration >= 0 ? duration : 0;
        this.startTime   = startTime != 0 ? startTime : System.currentTimeMillis();
    }

    public GameStats(IGame game, EndCause endCause) {
        this(
            game.getName(),
            game.getPlayers().size(),
            game.getStructure().getLevels().size(),
            endCause,
            game.getPlayers().stream()
                .map(IGamePlayer::getStats)
                .toList(),
            System.currentTimeMillis() - game.getStartTimeMillis(),
            game.getStartTimeMillis()
        );
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getPlayers() { return players; }
    public void setPlayers(int players) { this.players = players; }

    public int getFloors() { return floors; }
    public void setFloors(int floors) { this.floors = floors; }

    public EndCause getEndCause() { return endCause; }
    public void setEndCause(EndCause endCause) { this.endCause = endCause; }

    public List<PrimitivePlayerStats> getPlayerStats() {
        return playerStats;
    }
    public void setPlayerStats(List<PrimitivePlayerStats> playerStats) {
        this.playerStats = Objects.requireNonNullElseGet(playerStats, ArrayList::new);
    }

    public long getDuration() {
        return duration;
    }
    public void setDuration(long duration) {
        this.duration = duration >= 0 ? duration : 0;
    }

    public long getStartTime() {
        return startTime;
    }
    public void setStartTime(long startTime) {
        this.startTime = startTime >= 0 ? startTime : System.currentTimeMillis();
    }
}
