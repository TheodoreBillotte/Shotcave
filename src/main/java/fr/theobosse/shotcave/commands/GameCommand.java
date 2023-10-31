package fr.theobosse.shotcave.commands;

import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;
import fr.theobosse.shotcave.api.game.GameState;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.game.Game;
import fr.theobosse.shotcave.game.GameStructure;
import fr.theobosse.shotcave.tools.Configs;
import fr.theobosse.shotcave.api.manager.GameManager;
import fr.theobosse.shotcave.tools.GameUtil;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class GameCommand implements CommandExecutor, TabCompleter {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Text.get("command.generic.run-by-console"));
            return true;
        }

        String usage = "/game <create|join|leave|add|start|quickstart|clear|info|end|credits>";

        if (args.length == 0) {
            sender.sendMessage(Text.format("command.generic.usage", usage));
            return true;
        }

        switch (args[0]) {
            case "create" -> createGame(player, args, false);
            case "join" -> joinGame(player, args);
            case "leave" -> leaveGame(player);
            case "disband" -> disbandGame(player);
            case "add" -> addGame(player, args);
            case "start" -> startGame(player);
            case "quickstart" -> createGame(player, args, true);
            case "restart" -> restartGame(player);
            case "clear" -> clearGame(player);
            case "info" -> infoGame(player);
            case "end" -> stopGame(player);
            case "next" -> nextLevel(player);
            case "credits" -> sendCredits(player, args);
            case "kick" -> kickPlayer(player, args);
            case "list" -> listGames(player, args);
            default -> sender.sendMessage(Text.format("command.generic.usage", usage));
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            ArrayList<String> options = new ArrayList<>();
            Collections.addAll(options,
                    "create", "join", "leave", "disband", "add", "start", "quickstart",
                    "restart", "clear", "info", "end", "next", "credits", "kick", "list"
            );
            return GameUtil.getCommandCompletions(args[0], options);

        } else if (args.length == 2) {
            switch (args[0]) {
                case "create", "quickstart" -> {
                    YamlConfiguration config = Configs.getConfig("games");
                    if (config == null) return null;
                    return GameUtil.getCommandCompletions(args[1], config.getKeys(false));
                }
                case "join", "info" -> {
                    HashMap<String, IGame> games = GameManager.getGames();
                    return GameUtil.getCommandCompletions(args[1], games.keySet());
                }
                case "kick" -> {
                    if (!(sender instanceof Player player))
                        return new ArrayList<>();
                    IGame game = GameManager.getGame(player);
                    if (game == null)
                        return new ArrayList<>();
                    List<String> playerNames = game.getPlayerNames();
                    playerNames.remove(player.getName());
                    return GameUtil.getCommandCompletions(args[1], playerNames);
                }
                case "credits" -> {
                    return GameUtil.getCommandCompletions(args[1], "opensource");
                }
            }
        }
        return null;
    }

    private void listGames(Player player, String[] args) {
        HashMap<String, IGame> games = GameManager.getGames();
        List<String> gameNames = games.keySet().stream().sorted().toList();
        if (gameNames.size() == 0) {
            player.sendMessage(Text.get("command.game.list.no-games"));
            return;
        }

        player.sendMessage(Text.format("command.game.list.list-title"));
        for (String gameName: gameNames) {
            IGame game = games.get(gameName);
            player.sendMessage(Text.format("command.game.list.list-item", formatGamePlayers(game.getPlayers())));
        }
        player.sendMessage("");
    }

    private void kickPlayer(Player player, String[] args) {
        IGame game = GameManager.getGame(player);
        if (game == null) {
            player.sendMessage(Text.get("command.game.not-in-game"));
            return;
        }
        if (args.length <= 1) {
            player.sendMessage(Text.get("command.generic.no-player-specified"));
            return;
        }
        Player targetPlayer = Bukkit.getPlayer(args[1]);
        if (targetPlayer == null) {
            player.sendMessage(Text.format("command.generic.invalid-player", args[1]));
            return;
        }
        IGamePlayer targetGamePlayer = game.getGamePlayer(targetPlayer);
        if (targetGamePlayer == null) {
            player.sendMessage(Text.format("command.game.not-in-your-game-other"));
            return;
        }
        game.leave(targetPlayer);
    }

    private void sendCredits(Player player, String[] args) {
        if (args.length == 1) {
            player.sendMessage(" ");
            player.sendMessage(Text.get("credits.title"));
            player.sendMessage(" ");
            player.sendMessage(Text.get("credits.authors"));
            player.sendMessage(Text.get("credits.artists.title") + Text.get("credits.artists.list"));
            player.sendMessage(Text.get("credits.thanks.title") + Text.get("credits.thanks.list"));
            player.sendMessage(Text.get("credits.playtesters.title") + Text.get("credits.playtesters.list"));
            player.sendMessage(Text.get("credits.open-source.title") + Text.get("credits.open-source.list"));
        } else if (args[1].equals("opensource")) {
            player.sendMessage(" ");
            player.sendMessage(Text.get("licences.title"));
            player.sendMessage(" ");
            player.sendMessage("§l§6" + Text.get("licences.deanveloper.libraries"));
            player.sendMessage("§7" + Text.get("licences.deanveloper.licence"));
        }
    }

    private void nextLevel(Player player) {
        IGame game = GameManager.getGame(player);
        if (game == null) {
            player.sendMessage(Text.get("command.game.not-in-game"));
            return;
        }

        game.nextLevel();
    }

    private void infoGame(Player player) {
        IGame game = GameManager.getGame(player);
        if (game == null) {
            player.sendMessage(Text.get("command.game.not-in-game"));
            return;
        }

        player.sendMessage(Text.get("command.game.info.title"));
        player.sendMessage(Text.format("command.game.info.name", game.getHost().getName()));
        player.sendMessage(Text.format("command.game.info.structure", game.getStructure().getName()));
        player.sendMessage(Text.format("command.game.info.players" ,game.getPlayers().size(), formatGamePlayers(game.getPlayers())));
        player.sendMessage(Text.format("command.game.info.mobs", game.getEntities().size()));
    }

    private static String formatGamePlayers(List<IGamePlayer> gamePlayers) {
        //TOAD
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < gamePlayers.size(); i++) {
            IGamePlayer gamePlayer = gamePlayers.get(i);
            stringBuilder.append("§2").append(gamePlayer.getOfflinePlayer().getName());

            if (gamePlayer.getGame().getHost() == gamePlayer)
                stringBuilder.append(" ").append(Text.get("command.game.info.player-list-host"));

            if (i != gamePlayers.size()-1)
                stringBuilder.append("§2, ");
        }
        return stringBuilder.toString();
    }

    private void clearGame(Player player) {
        IGame game = GameManager.getGame(player);
        if (game == null) {
            player.sendMessage(Text.get("command.game.not-in-game"));
            return;
        }

        game.getEntities().forEach(Entity::remove);
        game.getEntities().clear();
        game.setRemainingMobs(0);

        if (game.getBoss() != null) {
            game.getBoss().getEntity().remove();
            game.setBoss(null);
        }

        player.sendMessage(Text.get("command.game.cleared"));
    }

    private void startGame(Player player) {
        IGame game = GameManager.getGame(player);
        if (game == null) {
            player.sendMessage(Text.get("command.game.not-in-game"));
            return;
        }

        if (!game.getHost().getOfflinePlayer().getUniqueId().equals(player.getUniqueId())) {
            player.sendMessage(Text.get("command.game.not-host"));
            return;
        }

        game.start();
    }

    private void restartGame(Player player) {
        IGame game = GameManager.getGame(player);
        if (game == null) {
            player.sendMessage(Text.get("command.game.not-in-game"));
            return;
        }

        if (!game.getHost().getOfflinePlayer().getUniqueId().equals(player.getUniqueId())) {
            player.sendMessage(Text.get("command.game.not-host"));
            return;
        }

        game.restart();
    }

    private void createGame(Player player, String[] args, boolean quickStart) {
        if (args.length < 1) {
            player.sendMessage(Text.format("command.generic.usage", "/game create <game>"));
            return;
        }

        IGame game = GameManager.getGame(player);
        if (game != null) {
            player.sendMessage(Text.get("command.game.already-in-game"));
            return;
        }

        GameStructure structure;
        if (args.length >= 2)
            structure = GameStructure.getStructure(args[1]);
        else
            structure = GameStructure.getStructure("normal");

        if (structure == null) {
            player.sendMessage(Text.get("command.game.structure-does-not-exist"));
            return;
        }

        Game newGame = new Game(structure, player, quickStart);
        newGame.generateLevel();
        player.sendMessage(Text.get("command.game.created-confirm"));
        player.sendMessage(Text.format("command.game.created-join", player.getName()));
        player.sendMessage(Text.get("command.game.generating"));
    }

    private void addGame(Player player, String[] args) {
        if (!player.isOp()) {
            Text.sendMessage(player, "command.generic.no-permission");
            return;
        }

        if (args.length < 2) {
            Text.sendMessageFormat(player, "command.generic.usage", "/game add <player>");
            return;
        }

        IGame game = GameManager.getGame(player);
        if (game == null) {
            Text.sendMessage(player, "command.game.not-in-game");
            return;
        }

        Player target = player.getServer().getPlayer(args[1]);
        if (target == null) {
            Text.sendMessageFormat(player, "command.generic.invalid-player", args[1]);
            return;
        }

        if (GameManager.getGame(target) != null) {
            Text.sendMessage(player, "command.game.already-in-game-other");
            return;
        }

        game.join(target);
        game.getPlayers().forEach(gamePlayer -> {
            Player receiver = gamePlayer.getPlayer();
            if (receiver == null) return;
            if (gamePlayer.getPlayer().getUniqueId().equals(target.getUniqueId()))
                Text.sendMessageFormat(player, "command.game.join-game-you", player.getName());
            else
                Text.sendMessageFormat(player, "command.game.join-game-other", target.getName());
        });
    }

    private void joinGame(Player player, String[] args) {
        if (args.length < 2) {
            Text.sendMessageFormat(player, "command.generic.usage", "/game join <player>");
            return;
        }

        IGame game = GameManager.getGame(player);
        if (game != null) {
            Text.sendMessage(player, "command.game.already-in-game");
            return;
        }

        Player target = player.getServer().getPlayer(args[1]);
        if (target == null) {
            Text.sendMessageFormat(player, "command.generic.invalid-player", args[1]);
            return;
        }

        game = GameManager.getGame(target);
        if (game == null) {
            Text.sendMessage(player, "command.game.not-in-game-other");
            return;
        }

        if (!game.getState().equals(GameState.WAITING)) {
            player.sendMessage("§cThis game has already started !");
            return;
        }

        game.join(player);
        game.getPlayers().forEach(gamePlayer -> {
            if (gamePlayer.getOfflinePlayer().getUniqueId().equals(player.getUniqueId()))
                Text.sendMessageFormat(player, "command.game.join-game-you", target.getName());
            else if (gamePlayer.getOfflinePlayer().isOnline())
                Text.sendMessageFormat(Objects.requireNonNull(gamePlayer.getPlayer()), "command.game.join-game-other", player.getName());
        });
    }

    private void leaveGame(Player player) {
        IGame game = GameManager.getGame(player);
        if (game == null) {
            Text.sendMessage(player, "command.game.not-in-game");
            return;
        }

        game.leave(player);
    }

    private void disbandGame(Player player) {
        IGame game = GameManager.getGame(player);
        if (game == null) {
            Text.sendMessage(player, "command.game.not-in-game");
            return;
        }

        if (!game.getHost().getOfflinePlayer().getUniqueId().equals(player.getUniqueId())) {
            Text.sendMessage(player, "command.game.not-host");
            return;
        }

        game.disband(player);
    }

    private void stopGame(Player player) {
        IGame game = GameManager.getGame(player);
        if (game == null) {
            Text.sendMessage(player, "command.game.not-in-game");
            return;
        }

        if (!game.getHost().getOfflinePlayer().getUniqueId().equals(player.getUniqueId())) {
            Text.sendMessage(player, "command.game.not-host");
            return;
        }

        if (game.getState().equals(GameState.WAITING)) {
            Text.sendMessage(player, "command.game.not-started");
            return;
        }

        game.stop();
    }
}
