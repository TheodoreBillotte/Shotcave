package fr.theobosse.shotcave.commands;

import fr.theobosse.shotcave.api.game.PlayerState;
import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;
import fr.theobosse.shotcave.errors.NotAGameEntityException;
import fr.theobosse.shotcave.game.GamePlayer;
import fr.theobosse.shotcave.api.manager.GameManager;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PlayerCommand implements CommandExecutor, TabCompleter {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage("§cCommand must run by a player!");
            return false;
        }

        if (args.length < 1) {
            player.sendMessage("§cInvalid number of arguments. Type /help player for help");
            return false;
        }
        switch (args[0]) {
            case "reset" -> {
                Player target = null;
                if (args.length == 1) {
                    target = player;
                }
                if (args.length == 2) {
                    Player p = Bukkit.getPlayer(args[1]);
                    if (p == null) {
                        player.sendMessage("§cInvalid player. Usage: /player <reset> [player]");
                        return false;
                    }
                    target = p;
                }

                IGamePlayer gp = GameManager.getGamePlayer(target);
                if (gp != null) {
                    gp.reset();
                } else {
                    resetPlayer(target);
                }
//                try {
//                    (new GamePlayer(player, null)).reset(); // this is ugly
//                } catch (NotAGameEntityException e) {
//                    LoggerUtil.warning("PlayerCommand.onCommand.reset: " + e.getMessage());
//                    return false;
//                }
                return true;
            }
            case "info" -> {
                IGamePlayer gamePlayer = GameManager.getGamePlayer(player);
                if (gamePlayer == null) {
                    player.sendMessage("§cYou are not in a game!");
                    return false;
                }
                player.sendMessage("game: " + gamePlayer.getGame().getHost().getName());
                player.sendMessage("is ghost: " + gamePlayer.isGhost());
                player.sendMessage("state: " + gamePlayer.getState());
            }
            case "revive" -> {
                IGamePlayer target = null;
                if (args.length == 1) {
                    target = GameManager.getGamePlayer(player);
                    if (target == null) {
                        try {
                            target = (new GamePlayer(player, null)); // this is ugly
                        } catch (NotAGameEntityException e) {
                            LoggerUtil.warning("PlayerCommand.onCommand.revive: " + e.getMessage());
                            return false;
                        }
                    }
                }
                if (args.length == 2) {
                    Player p = Bukkit.getPlayer(args[1]);
                    if (p == null) {
                        player.sendMessage("§cInvalid player. Usage: /player <reset> [player]");
                    } else {
                        try {
                            target = new GamePlayer(player, null); // this is ugly
                        } catch (NotAGameEntityException e) {
                            LoggerUtil.warning("PlayerCommand.onCommand.revive: " + e.getMessage());
                            return false;
                        }
                    }
                }
                if (target != null)
                    target.reset();
                else
                    player.sendMessage("§cInvalid target.");
            }
        }

        return false;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {

            ArrayList<String> completions = new ArrayList<>();
            ArrayList<String> options = new ArrayList<>();
            options.add("reset");
            options.add("info");
            options.add("revive");

            StringUtil.copyPartialMatches(args[0], options, completions);
            Collections.sort(completions);
            return completions;
        }
        return null;
    }

    private void resetPlayer(Player player) {
        if (player == null)
            return;

        player.setFoodLevel(20);
        player.setSaturation(20);
        player.setWalkSpeed(0.2f);
        player.setInvisible(false);
        player.setGlowing(false);
        if (player.getGameMode() == GameMode.ADVENTURE) {
            player.setAllowFlight(false);
            player.setFlying(false);
        }

        for (PotionEffect effect : player.getActivePotionEffects())
            player.removePotionEffect(effect.getType());
    }
}
