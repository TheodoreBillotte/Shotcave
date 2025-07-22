package fr.ninesliced.shotcave.command;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import fr.ninesliced.shotcave.api.game.EndCause;
import fr.ninesliced.shotcave.config.PluginConfig;
import fr.ninesliced.shotcave.database.Database;
import fr.ninesliced.shotcave.database.entity.GameStats;
import fr.ninesliced.shotcave.database.entity.PlayerStats;
import fr.ninesliced.shotcave.database.entity.PrimitivePlayerStats;
import fr.ninesliced.shotcave.tool.ItemLore;
import fr.ninesliced.shotcave.tool.ItemUtil;
import fr.ninesliced.shotcave.translation.Text;
import fr.ninesliced.shotcave.ui.element.*;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.jetbrains.annotations.NotNull;

import java.text.SimpleDateFormat;
import java.util.*;

public class StatsCommand implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        UUID playerUUID = player.getUniqueId();
        PlayerStats playerStats;
        List<GameStats> gameStatsList;

        playerStats = getStatsForPlayer(player);
        gameStatsList = getStatsForGames(playerStats);

        UIContext context = new UIContext(player, 6, Text.get("ui.stats.title"));
        UIElement body = context.getBody();

        createPlayerHead(context, body, player, playerStats);

        createGameScrollView(context, body, gameStatsList);

        context.draw();
        context.openInventory(player);

        return true;
    }

    private void createPlayerHead(UIContext context, UIElement parent, Player player, PlayerStats playerStats) {
        ItemStack playerHead = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) playerHead.getItemMeta();
        if (meta != null) {
            meta.setOwningPlayer(player);
            meta.setDisplayName(Text.format("ui.stats.player-name", player.getName()));
            playerHead.setItemMeta(meta);
        }

        ItemLore lore = new ItemLore();
        addStatsToLore(lore, playerStats);
        lore.add("", 3);
        lore.add(Text.format("ui.stats.game-played-stat", playerStats.getGamesPlayed()), 3);
        lore.add(Text.format("ui.stats.game-won-stat", playerStats.getGamesWon()), 3);
        lore.add(Text.format("ui.stats.game-lost-stat", playerStats.getGamesLost()), 3);

        lore.applyLore(playerHead);

        UIArea headArea = parent.addChild(new UIArea(context, 4, 0, 1, 1, playerHead));
    }

    private void createGameScrollView(UIContext context, UIElement parent, List<GameStats> gameStatsList) {
        UIArea scrollArea = parent.addChild(new UIArea(context, 0, 1, 9, 4, ItemUtil.ICON_BG_BLANK));

        UIList gamesList = new UIList(context, 0, 0, 9, !gameStatsList.isEmpty() ? Math.max(4, (gameStatsList.size() + 8) / 9 * 4) : 4, false);

        if (gameStatsList.isEmpty()) {
            ItemStack noGames = ItemUtil.renameItem(ItemUtil.ICON_INVALID, Text.get("ui.stats.no-games"));
            gamesList.addItem(new UIButton(context, noGames));
        } else {
            for (GameStats gameStats : gameStatsList) {
                ItemStack gameItem = createGameItem(gameStats);
                UIButton gameButton = gamesList.addItem(new UIButton(context, gameItem));
                gameButton.setOnClick(() -> openGameDetailsPage(context, gameStats));
            }
        }

        UIScrollable scrollView = scrollArea.addChild(new UIScrollable(context, 0, 0, 9, 4, gamesList, true));

        createNavbar(context, parent, scrollView);
    }

    private ItemStack createGameItem(GameStats gameStats) {
        Material material;
        String status;

        if (gameStats.getEndCause() == EndCause.WIN) {
            material = Material.EMERALD_BLOCK;
            status = Text.format("ui.stats.status-win");
        } else if (gameStats.getEndCause() == EndCause.DEFEAT) {
            material = Material.REDSTONE_BLOCK;
            status = Text.format("ui.stats.status-defeat");
        } else {
            material = Material.GOLD_BLOCK;
            status = Text.format("ui.stats.status-abandon");
        }

        ItemStack item = new ItemStack(material);
        ItemUtil.renameItem(item, Text.format("ui.stats.game-name", gameStats.getName(), status));

        long hours = gameStats.getDuration() / 3600000;
        long minutes = (gameStats.getDuration() % 3600000) / 60000;
        long seconds = (gameStats.getDuration() % 60000) / 1000;

        String date = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(gameStats.getStartTime() + (PluginConfig.getConfig().getUtc() * 3_600_000L));

        ItemLore lore = new ItemLore();
        lore.add(Text.format("ui.stats.game-players", gameStats.getPlayers()), 1);
        lore.add(Text.format("ui.stats.game-floors", gameStats.getFloors()), 1);
        lore.add(Text.format("ui.stats.game-duration", hours, minutes, seconds), 1);
        lore.add(Text.format("ui.stats.game-date", date), 1);
        lore.add("", 1);
        lore.add(Text.format("ui.stats.click-for-details"), 2);

        lore.applyLore(item);

        return item;
    }

    private void openGameDetailsPage(UIContext context, GameStats gameStats) {
        UIContext detailsContext = new UIContext(context.getPlayer(), 6, Text.format("ui.stats.game-details", gameStats.getName()));
        UIElement body = detailsContext.getBody();

        ItemStack titleItem;
        String status;

        if (gameStats.getEndCause() == EndCause.WIN) {
            titleItem = new ItemStack(Material.EMERALD_BLOCK);
            status = Text.format("ui.stats.status-win");
        } else if (gameStats.getEndCause() == EndCause.DEFEAT) {
            titleItem = new ItemStack(Material.REDSTONE_BLOCK);
            status = Text.format("ui.stats.status-defeat");
        } else {
            titleItem = new ItemStack(Material.GOLD_BLOCK);
            status = Text.format("ui.stats.status-abandon");
        }

        ItemUtil.renameItem(titleItem, Text.format("ui.stats.game-name", gameStats.getName(), status));
        UIArea titleArea = body.addChild(new UIArea(context, 4, 0, 1, 1, Material.AIR));
        titleArea.setItemStack(titleItem);

        List<PrimitivePlayerStats> playerStatsList = gameStats.getPlayerStats();
        UIList playersList = new UIList(context, 0, 0, 9, !playerStatsList.isEmpty() ? Math.max(4, (playerStatsList.size() + 8) / 9 * 4) : 4, false);

        for (PrimitivePlayerStats playerStat : playerStatsList) {
            ItemStack playerItem = createPlayerStatsItem(playerStat);
            playersList.addItem(new UIButton(context, playerItem));
        }

        UIArea scrollArea = body.addChild(new UIArea(context, 0, 1, 9, 4, ItemUtil.ICON_BG_BLANK));
        UIScrollable scrollView = scrollArea.addChild(new UIScrollable(context, 0, 0, 9, 4, playersList, false));

        UIArea navbar = body.addChild(new UIArea(context, 0, 5, 9, 1, ItemUtil.ICON_BG_PRIMARY));

        UIButton backButton = navbar.addChild(new UIButton(context, 4, 0, ItemUtil.renameItem(Material.ARROW, Text.get("ui.stats.back-button"))));
        backButton.setOnClick(() -> {
            detailsContext.closeInventory(context.getPlayer());

            context.draw();
            context.openInventory(context.getPlayer());
        });

        detailsContext.draw();
        detailsContext.openInventory(context.getPlayer());
    }

    private ItemStack createPlayerStatsItem(PrimitivePlayerStats stats) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);

        UUID playerUUID = UUID.fromString(stats.getUuid());
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerUUID);

        try {
            SkullMeta meta = (SkullMeta) item.getItemMeta();
            if (meta != null) {
                meta.setOwningPlayer(offlinePlayer);
                item.setItemMeta(meta);
            }
        } catch (Exception ignored) {}

        ItemUtil.renameItem(item, Text.format("ui.stats.player-name", offlinePlayer.getName()));

        ItemLore lore = new ItemLore();
        addStatsToLore(lore, stats);

        lore.applyLore(item);

        return item;
    }

    private void addStatsToLore(ItemLore lore, PrimitivePlayerStats stats) {
        lore.add(Text.format("ui.stats.global-stats"), 1);
        lore.add("", 2);
        lore.add(Text.format("ui.stats.kills-stat", stats.getKills()), 2);
        lore.add(Text.format("ui.stats.boss-kills-stat", stats.getBossKills()), 2);
        lore.add(Text.format("ui.stats.faints-stat", stats.getFaints()), 2);
        lore.add(Text.format("ui.stats.deaths-stat", stats.getDeaths()), 2);
        lore.add(Text.format("ui.stats.revive-stat", stats.getRevive()), 2);
        lore.add(Text.format("ui.stats.damage-dealt-stat", String.format("%.1f", stats.getDamageDealt())), 2);
        lore.add(Text.format("ui.stats.damage-taken-stat", String.format("%.1f", stats.getDamageTaken())), 2);
        lore.add(Text.format("ui.stats.damage-healed-stat", String.format("%.1f", stats.getDamageHealed())), 2);
        lore.add(Text.format("ui.stats.money-earned-stat", stats.getMoneyEarned()), 2);
        lore.add(Text.format("ui.stats.money-spent-stat", stats.getMoneySpent()), 2);
        lore.add(Text.format("ui.stats.bought-items-stat", stats.getBoughtItems()), 2);
        lore.add(Text.format("ui.stats.lootcrate-opened-stat", stats.getLootcrateOpened()), 2);
        lore.add(Text.format("ui.stats.opened-doors-stat", stats.getOpenedDoors()), 2);
    }

    private void createNavbar(UIContext context, UIElement parent, UIScrollable scrollView) {
        UIArea navbar = parent.addChild(new UIArea(context, 0, 5, 9, 1, ItemUtil.ICON_BG_PRIMARY));

        UIButton prevButton = navbar.addChild(new UIButton(context, 2, 0, ItemUtil.ICON_INVALID));
        prevButton.setPreDraw(() -> {
            boolean canFlipPrev = scrollView.canFlipToPrevPage();
            prevButton.setItemStack(canFlipPrev ? ItemUtil.ICON_PREV : null);
        });
        prevButton.setOnClick(() -> {
            if (scrollView.canFlipToPrevPage()) {
                scrollView.prevPage();
                context.draw();
            }
        });

        UIButton nextButton = navbar.addChild(new UIButton(context, 6, 0, ItemUtil.ICON_INVALID));
        nextButton.setPreDraw(() -> {
            boolean canFlipNext = scrollView.canFlipToNextPage();
            nextButton.setItemStack(canFlipNext ? ItemUtil.ICON_NEXT : null);
        });
        nextButton.setOnClick(() -> {
            if (scrollView.canFlipToNextPage()) {
                scrollView.nextPage();
                context.draw();
            }
        });

        UIArea counter = navbar.addChild(new UIArea(context, 4, 0, Material.PAPER));
        counter.setPreDraw(() -> counter.setItemStack(ItemUtil.renameItem(
                Material.PAPER, scrollView.getCurrentPage()+1,
                Text.format("ui.stats.count", scrollView.getCurrentPage()+1, scrollView.getNumberOfPages())
        )));
    }

    private PlayerStats getStatsForPlayer(Player player) {
        UUID uuid = player.getUniqueId();
        MongoCollection<PlayerStats> playerCollection = Database.getInstance().getPlayerCollection();
        PlayerStats stats = playerCollection.find(Filters.eq("uuid", uuid.toString())).first();
        if (stats == null) {
            return new PlayerStats(new PrimitivePlayerStats(uuid), 0, 0, 0, List.of());
        }
        return stats;
    }

    private List<GameStats> getStatsForGames(PlayerStats playerStats) {
        List<ObjectId> gameIds = playerStats.getGameIds();
        if (gameIds == null || gameIds.isEmpty()) {
            return new ArrayList<>();
        }

        return Database.getInstance().getGameCollection()
                .find(Filters.in("_id", gameIds))
                .into(new ArrayList<>()).reversed();
    }
}
