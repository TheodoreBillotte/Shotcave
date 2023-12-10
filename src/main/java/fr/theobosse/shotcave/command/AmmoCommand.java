package fr.theobosse.shotcave.command;

import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.api.object.entity.IGamePlayer;
import fr.theobosse.shotcave.api.object.weapons.IWeapon;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.manager.WeaponConfigManager;
import fr.theobosse.shotcave.api.manager.CollectibleManager;
import fr.theobosse.shotcave.object.weapon.Gun;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class AmmoCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        if (args.length == 0) {
            IWeapon weapon = WeaponConfigManager.getWeaponStatic(player);
            IDataContainer weaponData = WeaponConfigManager.getWeaponDataStatic(player);
            if (weaponData == null || !(weapon instanceof Gun gun)) {
                commandSender.sendMessage(Text.get("command.ammo.invalid-weapon-held"));
                return false;
            }
            commandSender.sendMessage(Text.get("command.ammo.weapon-charged-max"));
            weaponData.setInt("ammo", gun.getMaxAmmo());
            ((Gun) weapon).update(player.getInventory().getItemInMainHand());
            return true;
        }

        if (args.length > 2) {
            commandSender.sendMessage(Text.format("command.generic.invalid-number-args-help", "ammo"));
            return false;
        }

        Player target;

        try {
            Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            commandSender.sendMessage(Text.format("command.generic.invalid-number", args[0]));
            return false;
        }
        int amount = Integer.parseInt(args[0]);

        if (args.length == 2) {
            if (args[1].equals("@drop")) {
                IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(player);

                if (gamePlayer == null) {
                    commandSender.sendMessage(Text.get("command.game.not-in-game"));
                    return false;
                }

                CollectibleManager.dropAmmoItem(gamePlayer.getGame(), ((Player) commandSender).getLocation(), amount);
                return true;
            }
            target = Bukkit.getPlayer(args[1]);
        } else
            target = (Player) commandSender;

        if (target == null) {
            commandSender.sendMessage(Text.format("command.generic.invalid-player", args[1]));
            return false;
        }

        ItemStack item = CollectibleManager.getAmmoItem();
        target.getInventory().addItem(item);

        return true;
    }

}
