package fr.ninesliced.shotcave.listener;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.result.InsertOneResult;
import fr.ninesliced.shotcave.api.event.game.GameEndEvent;
import fr.ninesliced.shotcave.api.event.player.*;
import fr.ninesliced.shotcave.api.game.EndCause;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.database.Database;
import fr.ninesliced.shotcave.database.entity.GameStats;
import fr.ninesliced.shotcave.database.entity.PlayerStats;
import fr.ninesliced.shotcave.database.entity.PrimitivePlayerStats;
import fr.ninesliced.shotcave.tool.Tuple;
import fr.ninesliced.shotcave.translation.Text;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;
import java.util.function.Function;

public class PlayerStatsListener implements Listener {
    @EventHandler
    public void onGamePlayerKillGameLivingEntity(GamePlayerKillGameLivingEntityEvent event) {
        event.getGamePlayer().getStats().incrementKills();
        if (event.getVictim().isBoss())
            event.getGamePlayer().getStats().incrementBossKills();
    }

    @EventHandler
    public void onGamePlayerDeath(GamePlayerDeathEvent event) {
        event.getGamePlayer().getStats().incrementDeaths();
    }

    @EventHandler
    public void onGamePlayerFaint(GamePlayerFaintEvent event) {
        event.getGamePlayer().getStats().incrementFaints();
    }

    @EventHandler
    public void onGamePlayerRevive(GamePlayerReviveEvent event) {
        event.getGamePlayer().getStats().incrementRevives();
    }

    @EventHandler
    public void onGamePlayerDamageGameLivingEntity(GamePlayerDamageGameEntityEvent event) {
        event.getGamePlayer().getStats().incrementDamageDealt(event.getDamage());
    }

    @EventHandler
    public void onGamePlayerDamagedByEntity(GamePlayerDamagedByGameLivingEntityEvent event) {
        event.getGamePlayer().getStats().incrementDamageTaken(event.getDamage());
    }

    @EventHandler
    public void onGamePlayerRegenerate(GamePlayerRegenerateEvent event) {
        event.getGamePlayer().getStats().incrementDamageHealed(event.getAmount());
    }

    @EventHandler
    public void onGamePlayerOpenLootCrate(GamePlayerOpenLootCrateEvent event) {
        event.getGamePlayer().getStats().incrementLootcrateOpened();
    }

    @EventHandler
    public void onGamePlayerBuy(GamePlayerBuyEvent event) {
        event.getGamePlayer().getStats().incrementBoughtItems();
        event.getGamePlayer().getStats().incrementMoneySpent(event.getPrice());
    }

    @EventHandler
    public void onGamePlayerPickUpCollectible(GamePlayerPickUpCollectibleEvent event) {
        if (event.getCollectible().getCollectibleId().equals("money"))
            event.getGamePlayer().getStats().incrementMoneyEarned(event.getAmount());
    }

    @EventHandler
    public void onGamePlayerOpenDoor(GamePlayerOpenDoorEvent event) {
        event.getGamePlayer().getStats().incrementOpenedDoors();
    }

    @EventHandler
    public void onGameEnd(GameEndEvent event) {
        IGame game = event.getGame();

        Database database = Database.getInstance();
        MongoCollection<GameStats> gameStats = database.getGameCollection();
        MongoCollection<PlayerStats> playerStats = database.getPlayerCollection();

        GameStats gameStat = new GameStats(game, event.getCause());
        InsertOneResult gameResult = gameStats.insertOne(gameStat);
        ObjectId gameId = gameResult.getInsertedId().asObjectId().getValue();

        for (IGamePlayer gamePlayer : game.getPlayers()) {
            UUID uuid = gamePlayer.getOfflinePlayer().getUniqueId();
            PlayerStats playerStat = playerStats.find(Filters.eq("uuid", uuid.toString())).first();

            if (playerStat == null) {
                playerStat = new PlayerStats(gamePlayer, gameId);
                playerStats.insertOne(playerStat);
                continue;
            }

            playerStat.addPlayerStats(gamePlayer.getStats(), gameId, event.getCause());

            Document updateDoc = new Document("$set", database.toBsonDocument(playerStat));
            playerStats.updateOne(Filters.eq("uuid", uuid.toString()), updateDoc);
        }

        sendTopStats(game, event.getCause());
    }

    private void sendTopStats(IGame game, EndCause cause) {
        Tuple<String, Integer> topKills = getTopStatMessage(game, PrimitivePlayerStats::getKills);
        Tuple<String, Integer> topFaints = getTopStatMessage(game, PrimitivePlayerStats::getFaints);
        Tuple<String, Integer> topRevives = getTopStatMessage(game, PrimitivePlayerStats::getRevive);
        Tuple<String, Double> topDamageDealt = getTopStatMessage(game, PrimitivePlayerStats::getDamageDealt);
        Tuple<String, Double> topDamageTaken = getTopStatMessage(game, PrimitivePlayerStats::getDamageTaken);
        Tuple<String, Double> topDamageHealed = getTopStatMessage(game, PrimitivePlayerStats::getDamageHealed);
        Tuple<String, Integer> topMoneyEarned = getTopStatMessage(game, PrimitivePlayerStats::getMoneyEarned);
        Tuple<String, Integer> topMoneySpent = getTopStatMessage(game, PrimitivePlayerStats::getMoneySpent);

        String status;
        if (cause == EndCause.WIN) {
            status = Text.format("ui.stats.status-win");
        } else if (cause == EndCause.DEFEAT) {
            status = Text.format("ui.stats.status-defeat");
        } else {
            status = Text.format("ui.stats.status-abandon");
        }

        game.sendMessage(Text.format("game.stats.title", game.getName(), status));
        game.sendMessage(Text.format("game.stats.duration", getTimeFormatted(game.getStartTimeMillis()), game.getCurrentLevel()));
        game.sendMessage("");
        game.sendMessage(Text.format("game.stats.top_players"));
        game.sendMessage(Text.format("game.stats.top_kills", topKills.getA(), topKills.getB()));
        game.sendMessage(Text.format("game.stats.top_faints", topFaints.getA(), topFaints.getB()));
        game.sendMessage(Text.format("game.stats.top_revives", topRevives.getA(), topRevives.getB()));
        game.sendMessage(Text.format("game.stats.top_damage_dealt", topDamageDealt.getA(), String.format("%.1f", topDamageDealt.getB())));
        game.sendMessage(Text.format("game.stats.top_damage_taken", topDamageTaken.getA(), String.format("%.1f", topDamageTaken.getB())));
        game.sendMessage(Text.format("game.stats.top_damage_healed", topDamageHealed.getA(), String.format("%.1f", topDamageHealed.getB())));
        game.sendMessage(Text.format("game.stats.top_money_earned", topMoneyEarned.getA(), topMoneyEarned.getB()));
        game.sendMessage(Text.format("game.stats.top_money_spent", topMoneySpent.getA(), topMoneySpent.getB()));
    }

    private <T extends Number & Comparable<T>> Tuple<String, T> getTopStatMessage(IGame game, Function<PrimitivePlayerStats, T> statFunction) {
        T topValue = null;
        IGamePlayer topPlayer = null;

        for (IGamePlayer player : game.getPlayers()) {
            PrimitivePlayerStats stats = player.getStats();
            T value = statFunction.apply(stats);
            if (topPlayer == null || value.compareTo(topValue) > 0) {
                topValue = value;
                topPlayer = player;
            }
        }

        String playerName = topPlayer != null ? topPlayer.getOfflinePlayer().getName() : "None";
        return new Tuple<>(playerName, topValue);
    }

    private String getTimeFormatted(long startedMillis) {
        long seconds = (System.currentTimeMillis() - startedMillis) / 1000;
        long minutes = seconds / 60;
        seconds %= 60;

        return String.format("%02d:%02d", minutes, seconds);
    }
}
