package fr.ninesliced.shotcave.command;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.object.armor.Armor;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.translation.Text;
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

        if (args.length == 0)
            commandSender.sendMessage(Text.format("command.generic.usage", "/armor <armor> [player]"));

        IGame game = GameManager.getInstance().getGame(playerSender);

        String armorName = args[0];
        Armor am;
        if (armorName.equals("*")) {
            for (String amKey: ArmorManager.getInstance().getArmorIds()) {
                playerSender.getInventory().addItem(ArmorManager.getInstance().getArmor(amKey).build(game).getItem());
            }
            return true;
        } else if (armorName.charAt(0) == '/'){
            String re = armorName.substring(1);
            playerSender.sendMessage("Matching regex " + re);
            for (String amKey: ArmorManager.getInstance().getArmorIds()) {
                if (amKey.matches(re))
                    playerSender.getInventory().addItem(ArmorManager.getInstance().getArmor(amKey).build(game).getItem());
            }
            return true;
        } else {
            am = ArmorManager.getInstance().getArmor(args[0]);
        }

        Player target = playerSender;
        if (am == null) {
            commandSender.sendMessage(Text.format("command.armor.not-found", args[0]));
            return false;
        }

        if (args.length >= 2) {
            target = Bukkit.getPlayer(args[1]);
        }

        if (target == null) {
            commandSender.sendMessage(Text.format("command.generic.invalid-player", args[1]));
            return false;
        }
        target.getInventory().addItem(am.build(game).getItem());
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
