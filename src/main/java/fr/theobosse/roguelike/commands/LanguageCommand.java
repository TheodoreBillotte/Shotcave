package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.translation.Text;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LanguageCommand implements CommandExecutor, TabCompleter {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (args.length == 1) {
            String langId = args[0];
            if (Text.hasLanguage(langId)) {
                Text.setLanguage(langId);
                commandSender.sendMessage(Text.format("command.language.confirm", Text.get("language-name")));
                return true;
            } else {
                commandSender.sendMessage(Text.get("command.language.invalid-language"));
                return false;
            }
        } else {
            commandSender.sendMessage(Text.format("command.generic.usage", "/language <language-id>"));
            return false;
        }
        //return false;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            ArrayList<String> languages = Text.languageIds;
            ArrayList<String> completions = new ArrayList<>();

            StringUtil.copyPartialMatches(args[0], languages, completions);
            Collections.sort(completions);
            return completions;
        }
        return null;
    }

}
