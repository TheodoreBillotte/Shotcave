package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.translation.Text;
import org.bukkit.Bukkit;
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

public class WeaponCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        Player target = player;
        Weapon weapon = null;

        if (args.length >= 2) {
            target = Bukkit.getPlayer(args[1]);
        }
        if (args.length >= 1) {
            if (args[0].equals("*")) {
                for (Weapon w : Weapon.weapons) {
                    target.getInventory().addItem(w.build());
                }
                return true;
            }
            weapon = Weapon.getWeapon(args[0]);
        }
        if (args.length == 0) {
            commandSender.sendMessage("§cFormat: /weapon <weapon> [player]");
        }

        // Give items
        if (target == null) {
            commandSender.sendMessage("§cPlayer not found.");
            return false;
        }

        if (weapon == null) {
            commandSender.sendMessage("§cWeapon not found.");
            return false;
        }
        target.getInventory().addItem(weapon.build());
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            YamlConfiguration config = Configs.getConfig("weapons");
            if (config == null) return null;
            ArrayList<String> weapons = new ArrayList<>(config.getKeys(false));
            weapons.add("*");
            ArrayList<String> completions = new ArrayList<>();

            StringUtil.copyPartialMatches(args[0], weapons, completions);
            Collections.sort(completions);
            return completions;
        }
        return null;
    }
}
