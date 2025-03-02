package fr.ninesliced.shotcave.command;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.manager.MobConfigManager;
import fr.ninesliced.shotcave.tool.Configs;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MobCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can run this command.");
            return false;
        }

        int nbMobSpawned = 1;

        if (args.length == 2) {
            try {
                nbMobSpawned = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                player.sendMessage("§cInvalid second argument: '" + args[1] + "' is not a number.");
            }
        }

        if (1 <= args.length && args.length <= 2) {
            if (args[0].equals("@list")) {
                YamlConfiguration config = Configs.getConfig("entities");
                if (config != null) {
                    ArrayList<String> mobs = new ArrayList<>(config.getKeys(false));
//                    Collections.sort(mobs);

                    player.sendMessage(" ");
                    player.sendMessage("Shotcave mobs:");
                    for (String mobName: mobs) {
                        player.sendMessage("- " + mobName);
                    }
                    player.sendMessage(" ");

                } else {
                    player.sendMessage("§cNo mobs config found.");

                }
                return true;
            }

            String id = args[0];
            IMobConfig enemy = MobConfigManager.getInstance().getMobConfig(id);
            IGameConfigurableEntity entity;

            if (enemy == null) {
                player.sendMessage("§cEnemy '" + id + "' not found.");
                return false;
            }

            for (int i = 1; i <= nbMobSpawned; i++) {
                IGame game = GameManager.getInstance().getGame(player);
                entity = enemy.spawn(player.getLocation(), game);
            }
            return true;
        } else {
            player.sendMessage("§cInvalid number of arguments. Usage: /mob [enemy] [number]");
            return false;
        }
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            YamlConfiguration config = Configs.getConfig("entities");
            if (config == null) return null;
            ArrayList<String> mobs = new ArrayList<>(config.getKeys(false));
            mobs.add("@list");
            ArrayList<String> completions = new ArrayList<>();

            StringUtil.copyPartialMatches(args[0], mobs, completions);
            Collections.sort(completions);
            return completions;
        }
        return null;
    }
}
