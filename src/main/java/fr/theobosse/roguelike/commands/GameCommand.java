package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.game.GameStructure;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.TextUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

public class GameCommand implements CommandExecutor, TabCompleter {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cYou must be a player to execute this command.");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage("§cUsage: /game <create|join|leave|add|start|clear|info|stop>");
            return true;
        }

        switch (args[0]) {
            case "create" -> createGame(player, args);
            case "join" -> joinGame(player, args);
            case "leave" -> leaveGame(player);
            case "add" -> addGame(player, args);
            case "start" -> startGame(player);
            case "clear" -> clearGame(player);
            case "info" -> infoGame(player);
            case "stop" -> stopGame(player);
            default -> sender.sendMessage("§cUsage: /game <create|join|leave|add|start|clear|info|stop>");
        }
        return true;
    }

    /**
     * Tab completion for the /game command
     * @param sender  Source of the command.  For players tab-completing a
     *                command inside of a command block, this will be the player, not
     *                the command block.
     * @param command Command which was executed
     * @param label   Alias of the command which was used
     * @param args    The arguments passed to the command, including final
     *                partial argument to be completed
     * @return
     */
    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        ArrayList<String> completions = new ArrayList<>();

        if (args.length == 1) {
            ArrayList<String> options = new ArrayList<>();
            Collections.addAll(options, "create", "join", "leave", "add", "start", "clear", "info", "stop");

            StringUtil.copyPartialMatches(args[0], options, completions);
            Collections.sort(completions);
            return completions;

        } else if (args.length == 2) {
            if (args[0].equals("create")) {
                YamlConfiguration config = Configs.getConfig("games");
                if (config == null) return null;

                StringUtil.copyPartialMatches(args[1], config.getKeys(false), completions);
                Collections.sort(completions);
                return completions;

            } else if (args[0].equals("join") || args[0].equals("info")) {
                HashMap<String, Game> games = GameManager.getGames();
                StringUtil.copyPartialMatches(args[1], games.keySet(), completions);
                Collections.sort(completions);
                return completions;
            }
        }
        return null;
    }

    private void infoGame(Player player) {
        Game game = GameManager.getGame(player);
        if (game == null) {
            player.sendMessage("§cYou are not in a game.");
            return;
        }

        player.sendMessage("§aGame info:");
        player.sendMessage("§a- Name: §2" + game.getHost().getName());
        player.sendMessage("§a- Structure: §2" + game.getStructure().getName());
        player.sendMessage("§a- Players (§2" + game.getPlayers().size() + "§a): §2" + TextUtil.formatGamePlayerList(game.getPlayers()));
        player.sendMessage("§a- Mobs (§2" + game.getMobs().size() + "§a):");

        //game.getMobs().forEach(mob -> player.sendMessage("§a    - Mob: §2" + mob.getName()));
    }

    private void clearGame(Player player) {
        Game game = GameManager.getGame(player);
        if (game == null) {
            player.sendMessage("§cYou are not in a game.");
            return;
        }

        game.getMobs().forEach(Entity::remove);
        game.getMobs().clear();
        player.sendMessage("§aYou cleared the game.");
    }

    private void startGame(Player player) {
        Game game = GameManager.getGame(player);
        if (game == null) {
            player.sendMessage("§cYou are not in a game.");
            return;
        }

        game.start();
    }

    private void createGame(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage("§cUsage: /game create <game>");
            return;
        }

        Game game = GameManager.getGame(player);
        if (game != null) {
            player.sendMessage("§cYou are already in a game.");
            return;
        }

        GameStructure structure = GameStructure.getStructure(args[1]);
        if (structure == null) {
            player.sendMessage("§cThis game structure doesn't exist.");
            return;
        }

        player.sendMessage("§2★ Creating game...");

        new Game(structure, player);
        player.sendMessage("§a★ You created a game.");
        player.sendMessage("§a★ Other players can join using §2/game join " + player.getName());
        player.sendMessage("§a★ Start the game using §2/game start.");
    }

    private void addGame(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage("§cUsage: /game add <player>");
            return;
        }

        Game game = GameManager.getGame(player);
        if (game == null) {
            player.sendMessage("§cYou are not in a game.");
            return;
        }

        Player target = player.getServer().getPlayer(args[1]);
        if (target == null) {
            player.sendMessage("§cThis player doesn't exist.");
            return;
        }

        if (GameManager.getGame(target) != null) {
            player.sendMessage("§cThis player is already in a game.");
            return;
        }

        game.join(target);
        game.getPlayers().forEach(gamePlayer -> {
            if (!gamePlayer.getPlayer().isOnline()) return;
            Player receiver = gamePlayer.getPlayer().getPlayer();
            if (receiver == null) return;
            if (gamePlayer.getPlayer().getUniqueId().equals(target.getUniqueId()))
                player.sendMessage("§a★ You joined " + player.getName() + "'s game.");
            else
                player.sendMessage("§a★ " + target.getName() + " joined the game.");
        });
    }

    private void joinGame(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage("§cUsage: /game join <player>");
            return;
        }

        Game game = GameManager.getGame(player);
        if (game != null) {
            player.sendMessage("§cYou are already in a game.");
            return;
        }

        Player target = player.getServer().getPlayer(args[1]);
        if (target == null) {
            player.sendMessage("§cThis player doesn't exist.");
            return;
        }

        game = GameManager.getGame(target);
        if (game == null) {
            player.sendMessage("§cThis player is not in a game.");
            return;
        }

        if (!game.getState().equals(Game.GameState.WAITING)) {
            player.sendMessage("§cThis game has already started !");
            return;
        }

        game.join(player);
        game.getPlayers().forEach(gamePlayer -> {
            if (gamePlayer.getPlayer().getUniqueId().equals(player.getUniqueId()))
                player.sendMessage("§aYou joined " + target.getName() + "'s game.");
            else if (gamePlayer.getPlayer().isOnline())
                Objects.requireNonNull(gamePlayer.getPlayer().getPlayer()).sendMessage("§a" + player.getName() + " joined the game.");
        });
    }

    private void leaveGame(Player player) {
        Game game = GameManager.getGame(player);
        if (game == null) {
            player.sendMessage("§cYou are not in a game.");
            return;
        }

        game.leave(player);
        game.getPlayers().forEach(gamePlayer -> {
            Player host = game.getHost().getPlayer();
            if (!gamePlayer.getPlayer().isOnline()) return;
            Player receiver = gamePlayer.getPlayer().getPlayer();
            if (receiver == null) return;
            if (host != null)
                if (gamePlayer.getPlayer().getUniqueId().equals(player.getUniqueId()))
                    receiver.sendMessage("§aYou left " + host.getName() + "'s game.");
                else
                    receiver.sendMessage("§a" + player.getName() + " left the game.");
        });
    }

    private void stopGame(Player player) {
        Game game = GameManager.getGame(player);
        if (game == null) {
            player.sendMessage("§cYou are not in a game.");
            return;
        }

        game.stop();
    }
}
