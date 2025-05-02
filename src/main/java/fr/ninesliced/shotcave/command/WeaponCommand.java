package fr.ninesliced.shotcave.command;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.weapons.IWeapon;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.manager.WeaponConfigManager;
import fr.ninesliced.shotcave.object.weapon.config.Weapon;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class WeaponCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        if (args.length > 0 && args[0].equals("@list")) {
            YamlConfiguration config = Configs.getConfig("weapons");
            if (config != null) {
                ArrayList<String> weapons = new ArrayList<>(config.getKeys(false));
//                Collections.sort(weapons);

                player.sendMessage(" ");
                player.sendMessage("Shotcave weapons:");
                for (String wpName: weapons) {
                    player.sendMessage("- " + wpName + " (" + Text.get("weapon." + wpName + ".name") + "§r)");
                }
                player.sendMessage(" ");

            } else {
                player.sendMessage("§cNo weapons config found.");

            }
            return true;
        }

        Player target = player;
        IWeapon weapon = null;

        if (args.length >= 2) {
            target = Bukkit.getPlayer(args[1]);

            if (target == null) {
                commandSender.sendMessage(Text.format("command.generic.invalid-player", args[1]));
                return false;
            }
        }

        if (args.length >= 1) {
            if (args[0].equals("*")) {
                giveAllWeapons(player, args);
            }
            weapon = WeaponConfigManager.getInstance().getWeapon(args[0]);
        }

        if (args.length == 0)
            commandSender.sendMessage("§cFormat: /weapon <weapon> [player]");

        // Give items
        if (weapon == null) {
            commandSender.sendMessage("§cWeapon not found.");
            return false;
        }
        IGame game = GameManager.getInstance().getGame(player);
        target.getInventory().addItem(weapon.build(game, true).getItem());
        return true;
    }

    private void giveAllWeapons(Player player, String[] args) {
        IGame game = GameManager.getInstance().getGame(player);

        YamlConfiguration config = Configs.getConfig("weapons");
        if (config == null) {
            player.sendMessage("§cNo weapons.yml file found.");
            LoggerUtil.warning("WeaponCommand.giveAllWeapons: no weapons.yml file found.");
            return;
        }

        for (String id : config.getKeys(false)) {
            ConfigurationSection configSection = config.getConfigurationSection(id);
            if (configSection == null)
                continue;
            Weapon weapon = WeaponConfigManager.getInstance().weapons.get(id);
            player.getInventory().addItem(weapon.build(game, true).getItem());
        }
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            YamlConfiguration config = Configs.getConfig("weapons");
            if (config == null) return null;
            ArrayList<String> weapons = new ArrayList<>(config.getKeys(false));
            weapons.add("*");
            weapons.add("@list");
            ArrayList<String> completions = new ArrayList<>();

            StringUtil.copyPartialMatches(args[0], weapons, completions);
            Collections.sort(completions);
            return completions;
        }
        return null;
    }
}
