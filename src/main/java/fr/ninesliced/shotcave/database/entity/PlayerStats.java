package fr.ninesliced.shotcave.database.entity;

import fr.ninesliced.shotcave.api.game.EndCause;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import org.bson.codecs.pojo.annotations.BsonProperty;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

public class PlayerStats extends PrimitivePlayerStats {

    private int gamesPlayed;
    private int gamesWon;
    private int gamesLost;

    @BsonProperty("gameIds")
    private List<ObjectId> gameIds;

    public PlayerStats() {
        super();
        this.gamesPlayed = 0;
        this.gamesWon = 0;
        this.gamesLost = 0;
        this.gameIds = new ArrayList<>();
    }

    public PlayerStats(
            PrimitivePlayerStats base,
            int gamesPlayed,
            int gamesWon,
            int gamesLost,
            List<ObjectId> gameIds
    ) {
        super(
                base.getUuid(),
                base.getKills(),
                base.getBossKills(),
                base.getFaints(),
                base.getDeaths(),
                base.getRevive(),
                base.getDamageDealt(),
                base.getDamageTaken(),
                base.getDamageHealed(),
                base.getMoneyEarned(),
                base.getMoneySpent(),
                base.getBoughtItems(),
                base.getLootcrateOpened(),
                base.getOpenedDoors()
        );
        this.gamesPlayed = gamesPlayed;
        this.gamesWon    = gamesWon;
        this.gamesLost   = gamesLost;
        this.gameIds     = gameIds;
    }

    public PlayerStats(IGamePlayer gamePlayer, ObjectId gameId) {
        this(gamePlayer.getStats(), 0, 0, 0, List.of(gameId));
    }

    public int getGamesPlayed() { return gamesPlayed; }
    public void setGamesPlayed(int gamesPlayed) { this.gamesPlayed = gamesPlayed; }

    public int getGamesWon() { return gamesWon; }
    public void setGamesWon(int gamesWon) { this.gamesWon = gamesWon; }

    public int getGamesLost() { return gamesLost; }
    public void setGamesLost(int gamesLost) { this.gamesLost = gamesLost; }

    public List<ObjectId> getGameIds() { return gameIds; }
    public void setGameIds(List<ObjectId> gameIds) {
        if (gameIds == null) {
            this.gameIds = new ArrayList<>();
        } else {
            this.gameIds = new ArrayList<>(gameIds);
        }
    }

    /**
     * Ajoute un ID de partie à la liste des gameIds
     * @param gameId L'ID de la partie à ajouter
     */
    public void addGameId(ObjectId gameId) {
        if (gameId != null && !this.gameIds.contains(gameId)) {
            this.gameIds.add(gameId);
        }
    }

    public void addPlayerStats(PrimitivePlayerStats stats, ObjectId gameId, EndCause cause) {
        if (stats == null)
            return;

        this.setKills(this.getKills() + stats.getKills());
        this.setBossKills(this.getBossKills() + stats.getBossKills());
        this.setFaints(this.getFaints() + stats.getFaints());
        this.setDeaths(this.getDeaths() + stats.getDeaths());
        this.setRevive(this.getRevive() + stats.getRevive());
        this.setDamageDealt(this.getDamageDealt() + stats.getDamageDealt());
        this.setDamageTaken(this.getDamageTaken() + stats.getDamageTaken());
        this.setDamageHealed(this.getDamageHealed() + stats.getDamageHealed());
        this.setMoneyEarned(this.getMoneyEarned() + stats.getMoneyEarned());
        this.setMoneySpent(this.getMoneySpent() + stats.getMoneySpent());
        this.setBoughtItems(this.getBoughtItems() + stats.getBoughtItems());
        this.setLootcrateOpened(this.getLootcrateOpened() + stats.getLootcrateOpened());
        this.setOpenedDoors(this.getOpenedDoors() + stats.getOpenedDoors());

        this.addGameId(gameId);
        this.setGamesPlayed(this.getGamesPlayed() + 1);

        if (cause == EndCause.WIN) {
            this.setGamesWon(this.getGamesWon() + 1);
        } else if (cause == EndCause.DEFEAT) {
            this.setGamesLost(this.getGamesLost() + 1);
        }
    }
}
