package fr.bytebroth.shotcave.command;

import fr.bytebroth.shotcave.api.game.IGame;
import fr.bytebroth.shotcave.api.object.entity.IGamePlayer;
import fr.bytebroth.shotcave.config.PluginConfig;
import fr.bytebroth.shotcave.game.Game;
import fr.bytebroth.shotcave.manager.GameManager;
import fr.bytebroth.shotcave.tool.GameUtil;
import fr.bytebroth.shotcave.tool.ItemLore;
import fr.bytebroth.shotcave.tool.ItemUtil;
import fr.bytebroth.shotcave.tool.LoggerUtil;
import fr.bytebroth.shotcave.translation.Text;
import fr.bytebroth.shotcave.ui.element.*;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.security.KeyStore;
import java.util.Map;

public class BrowseCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        UIContext context = new UIContext(player, 6, Text.get("ui.manual.title"));

        UIElement body = context.getBody();
        
        UITabber gamesTabber = body.addChild(new UITabber(context, 0, 0, 9, 5));
        addGamesPages(context, gamesTabber);

        createNavbar(context, gamesTabber);

        context.draw();
        context.openInventory(player);

        return true;
    }

    private void createNavbar(UIContext context, UITabber gamesTabber) {
        UIArea navbar = context.getBody().addChild(new UIArea(context, 0, 5, 9, 1, ItemUtil.ICON_BG_PRIMARY));

        UIButton prevButton = navbar.addChild(new UIButton(context, 5, 0, ItemUtil.ICON_PREV));
        UIButton nextButton = navbar.addChild(new UIButton(context, 7, 0, ItemUtil.ICON_NEXT));
        prevButton.setPreDraw(() -> {
            prevButton.setItemStack(gamesTabber.canFlipToPrevPage() ? ItemUtil.ICON_PREV : null);
        });
        nextButton.setPreDraw(() -> {
            nextButton.setItemStack(gamesTabber.canFlipToNextPage() ? ItemUtil.ICON_NEXT : null);
        });
        prevButton.setOnClick(gamesTabber::prevTab);
        nextButton.setOnClick(gamesTabber::nextTab);

        UIArea counter = navbar.addChild(new UIArea(context, 6, 0, Material.PAPER));
        counter.setPreDraw(() -> {
            counter.setItemStack(ItemUtil.renameItem(
                    Material.PAPER, gamesTabber.getCurrentTabIndex()+1,
                    Text.format("ui.manual.count", gamesTabber.getCurrentTabIndex()+1, gamesTabber.getTabs().size())
            ));
        });

        UIButton createButton = navbar.addChild(new UIButton(context, 1, 0, ItemUtil.ICON_PLUS));
        createButton.setPreDraw(() -> {
            ItemStack newItemStack = null;

            IGame game = GameManager.getGameStatic(context.getPlayer());
            if (game != null) {
                newItemStack = new ItemStack(Material.BARRIER);
                ItemUtil.setItemLore(newItemStack, Text.get("command.game.already-in-game"));
            } else {
                newItemStack = ItemUtil.ICON_PLUS.clone();
            }
            ItemUtil.renameItem(newItemStack, Text.get("ui.browse.new.create"));
            createButton.setItemStack(newItemStack);
        });
        createButton.setOnClick(() -> {
            IGame game = GameManager.getGameStatic(context.getPlayer());
            if (game != null) {
                context.draw();
                return;
            }
            Game newGame = new Game(PluginConfig.getConfig().getDefaultGameStructure(), context.getPlayer());
            newGame.generateLevel();
            newGame.sendCreationMessages(context.getPlayer());

            context.closeInventory(context.getPlayer());
        });
    }

    private void addGamesPages(UIContext context, UITabber gamesTabber) {
        UIList currentPage = null;
        int i = 0;
        for (Map.Entry<String, IGame> entry: GameManager.getGamesStatic().entrySet()) {
            if (i % (gamesTabber.getArea()) == 0) {
                currentPage = new UIList(context, 0, 0, gamesTabber.getWidth(), gamesTabber.getHeight());
                gamesTabber.addTab(currentPage);
            }
            String hostName = entry.getKey();
            IGame game = entry.getValue();

            ItemStack is = getStatusHead(game);
            UIButton gameButton = currentPage.addItem(new UIButton(context, is));
            gameButton.setOnClick(() -> {
                IGame g = GameUtil.attemptToGetGameToJoin(context.getPlayer(), hostName);
                if (g == null) {
                    context.closeInventory(context.getPlayer());
                    return;
                }

                switch (g.getJoinStatus()) {
                    case AVAILABLE -> game.join(context.getPlayer());
                    case FULL      -> Text.sendMessage(context.getPlayer(), "game.cannot-join-full");
                    case IN_GAME   -> game.spectate(context.getPlayer());
                }
                context.closeInventory(context.getPlayer());
            });

            i++;
        }
    }

    private ItemStack getStatusHead(IGame game) {
        ItemLore lore = new ItemLore();

        ItemStack head = switch (game.getJoinStatus()) {
            case AVAILABLE -> {
                lore.add(Text.format("ui.browse.game.status.available"), 1);
                yield ItemUtil.ICON_STATUS_AVAILABLE;
            }
            case FULL -> {
                lore.add(Text.format("ui.browse.game.status.full"), 1);
                yield ItemUtil.ICON_STATUS_FULL;
            }
            case IN_GAME -> {
                lore.add(Text.format("ui.browse.game.status.in-game"), 1);
                yield ItemUtil.ICON_STATUS_IN_GAME;
            }
        };
        head = head.clone();

        ItemMeta itemMeta = head.getItemMeta();
        assert itemMeta != null;
        itemMeta.setDisplayName(Text.format("ui.browse.game.title", game.getHost().getName()));
        head.setItemMeta(itemMeta);

        lore.add(" ", 1);
        lore.add(Text.format("ui.browse.game.players", game.getPlayers().size(), game.getStructure().getMaxPlayers()), 2);
        for (IGamePlayer gamePlayer: game.getPlayers()) {
            lore.add("§7- " + gamePlayer.getName(), 2);
        }
        lore.applyLore(head);

        return head;
    }
}
