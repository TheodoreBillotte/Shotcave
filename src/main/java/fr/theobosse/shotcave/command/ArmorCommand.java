package fr.theobosse.shotcave.command;

import fr.theobosse.shotcave.manager.ArmorManager;
import fr.theobosse.shotcave.object.armor.Armor;
import fr.theobosse.shotcave.tool.Configs;
import fr.theobosse.shotcave.translation.Text;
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

public class ArmorCommand implements CommandExecutor, TabCompleter {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {

        if (!(commandSender instanceof Player playerSender)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        if (args.length >= 2) {
            Armor am = ArmorManager.getArmor(args[0]);
            Player p = Bukkit.getPlayer(args[1]);

            if (am == null) {
                commandSender.sendMessage(Text.format("command.armor.not-found", args[0]));
                return false;
            }

            if (p == null) {
                commandSender.sendMessage(Text.format("command.generic.invalid-player", args[1]));
                return false;
            }

            p.getInventory().addItem(am.build());
        } else if (args.length == 1) {
            Armor am = ArmorManager.getArmor(args[0]);

            if (args[0].equals("*")) {
                for (String amKey: ArmorManager.armors.keySet()) {
                    playerSender.getInventory().addItem(ArmorManager.armors.get(amKey).build());
                }
                return true;
            }

            if (am == null) {
                commandSender.sendMessage(Text.format("command.armor.not-found", args[0]));
                return false;
            }

            ((Player) commandSender).getInventory().addItem(am.build());
        } else {
            commandSender.sendMessage(Text.format("command.generic.usage", "/armor <armor> [player]"));
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            YamlConfiguration config = Configs.getConfig("armors");
            if (config == null) return null;
            ArrayList<String> armors = new ArrayList<>(config.getKeys(false));
            ArrayList<String> completions = new ArrayList<>();

            StringUtil.copyPartialMatches(args[0], armors, completions);
            Collections.sort(completions);
            return completions;
        }
        return null;
    }

}
