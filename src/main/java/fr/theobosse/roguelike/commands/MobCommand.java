package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.objects.enemies.RunnableEnemy;
import fr.theobosse.roguelike.tools.Configs;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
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
                YamlConfiguration config = Configs.getConfig("mobs");
                if (config != null) {
                    ArrayList<String> mobs = new ArrayList<>(config.getKeys(false));
                    Collections.sort(mobs);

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
            Enemy enemy = Enemy.getEnemy(id);
            Entity entity = null;

            if (enemy == null) {
                player.sendMessage("§cEnemy '" + id + "' not found.");
                return false;
            }

            for (int i = 1; i <= nbMobSpawned; i++) {
                Game game = GameManager.getGame(player);
                entity = enemy.spawn(player.getLocation(), game);

                int deltaTime = 2;
                if (enemy instanceof RunnableEnemy runnableEnemy && entity != null) {
                    Entity finalEntity = entity;
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            runnableEnemy.run(2, game, finalEntity);
                            if (finalEntity.isDead()) {
                                this.cancel();
                            }
                        }
                    }.runTaskTimer(RogueLike.instance, 0, 2);
                    player.sendMessage("§6[" + i + "] Warning: this enemy is a runnable enemy, please do not use /mob to summon too many to avoid lag.");
                }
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
            YamlConfiguration config = Configs.getConfig("mobs");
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
