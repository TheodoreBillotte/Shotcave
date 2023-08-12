package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.objects.Armor;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.DebugUtil;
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

public class TextCommand implements CommandExecutor, TabCompleter {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (args.length == 1) {
            String textId = args[0];
            String text = Text.get(textId);
            DebugUtil.info(text);
            commandSender.sendMessage(text);
            return true;
        } else {
            commandSender.sendMessage("§cFormat: /text <text-id>");
            return false;
        }
        //return false;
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
