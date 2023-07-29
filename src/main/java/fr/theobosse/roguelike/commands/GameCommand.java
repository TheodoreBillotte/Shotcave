package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.game.GameStructure;
import fr.theobosse.roguelike.manager.GameManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class GameCommand implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cYou must be a player to execute this command.");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage("§cUsage: /game <create|join|leave>");
            return true;
        }

        switch (args[0]) {
            case "create" -> createGame(player, args);
            case "join" -> joinGame(player, args);
            case "leave" -> leaveGame(player);
            case "start" -> startGame(player);
            case "clear" -> clearGame(player);
            case "info" -> infoGame(player);
            default -> sender.sendMessage("§cUsage: /game <create|join|leave>");
        }
        return true;
    }

    private void infoGame(Player player) {
        Game game = GameManager.getGame(player);
        if (game == null) {
            player.sendMessage("§cYou are not in a game.");
            return;
        }

        player.sendMessage("§aGame info:");
        player.sendMessage("§a- Name: " + game.getHost().getName());
        player.sendMessage("§a- Structure: " + game.getStructure().getName());
        player.sendMessage("§a- Players: " + game.getPlayers().size());
        player.sendMessage("§a- Mobs: " + game.getMobs().size());

        game.getMobs().forEach(mob -> player.sendMessage("§a    - Mob: " + mob.getName()));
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

        new Game(structure, player);
        player.sendMessage("§aYou created a game.");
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

        game.join(player);
        player.sendMessage("§aYou joined the game of " + target.getName());
    }

    private void leaveGame(Player player) {
        Game game = GameManager.getGame(player);
        if (game == null) {
            player.sendMessage("§cYou are not in a game.");
            return;
        }

        game.leave(player);
        player.sendMessage("§aYou left the game.");
    }
}
