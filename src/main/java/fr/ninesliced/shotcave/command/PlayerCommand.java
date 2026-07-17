package fr.ninesliced.shotcave.command;

import fr.ninesliced.shotcave.api.game.PlayerState;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.exception.NotAGameEntityException;
import fr.ninesliced.shotcave.game.GamePlayer;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.tool.LoggerUtil;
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

                IGamePlayer gp = GameManager.getInstance().getGamePlayer(target);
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
                IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(player);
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
                    target = GameManager.getInstance().getGamePlayer(player);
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
            case "status" -> {
                IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(player);
                if (gamePlayer == null) {
                    player.sendMessage("§cYou are not in a game!");
                    return true;
                }
                if (args.length != 2) {
                    player.sendMessage("§cInvalid number of arguments. Usage: /sc player status <STATUS>");
                    return true;
                }

                PlayerState status;
                try {
                    status = PlayerState.valueOf(args[1].toUpperCase());
                } catch (IllegalArgumentException e) {
                    player.sendMessage("§cInvalid status. Usage: /sc player status <STATUS>");
                    return true;
                }
                gamePlayer.setState(status);
                player.sendMessage("§aSetting status to " + status);
            }
        }

        return false;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        ArrayList<String> options = new ArrayList<>();
        ArrayList<String> completions = new ArrayList<>();
        if (args.length == 1) {
            options.add("reset");
            options.add("info");
            options.add("revive");
            options.add("status");
        } else if (args.length == 2) {
            if (args[0].equals("status")) {
                for (PlayerState state : PlayerState.values())
                    options.add(state.name());
            }
        }

        if (options.isEmpty())
            return null;

        StringUtil.copyPartialMatches(args[0], options, completions);
        Collections.sort(completions);
        return completions;
    }

    private void resetPlayer(Player player) {
        if (player == null)
            return;

        player.setFoodLevel(20);
        player.setSaturation(20);
        player.setWalkSpeed(0.2f);
        player.setInvisible(false);
        if (player.getGameMode() == GameMode.ADVENTURE) {
            player.setAllowFlight(false);
            player.setFlying(false);
        }

        for (PotionEffect effect : player.getActivePotionEffects())
            player.removePotionEffect(effect.getType());
    }
}
