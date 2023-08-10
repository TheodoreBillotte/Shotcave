package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.objects.collectibles.Collectible;
import fr.theobosse.roguelike.tools.PlayerUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;

public class FeedCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage("§cCommand must run by a player!");
            return false;
        }

        Player target = player;

        if (args.length == 1) {
            // Set to max health
            target = Bukkit.getPlayer(args[0]);
        }

        if (target == null) {
            player.sendMessage("§cInvalid player.");
            return false;
        }
        target.setFoodLevel(20);
        //.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 1, 255));

        return true;
    }

}
