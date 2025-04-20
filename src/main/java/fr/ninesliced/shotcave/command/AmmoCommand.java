package fr.ninesliced.shotcave.command;

import fr.ninesliced.shotcave.api.object.weapons.IGunObject;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.manager.CollectibleManager;
import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.weapons.IWeapon;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.manager.WeaponConfigManager;
import fr.ninesliced.shotcave.object.weapon.Gun;
import fr.ninesliced.shotcave.translation.Text;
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

        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(player);
        if (gamePlayer == null) {
            commandSender.sendMessage(Text.get("command.game.not-in-game"));
            return false;
        }

        if (args.length == 0) {
            IWeaponObject weapon = WeaponConfigManager.getInstance().getWeapon(gamePlayer);
            IDataContainer weaponData = WeaponConfigManager.getInstance().getWeaponData(gamePlayer);
            if (weaponData == null || !(weapon instanceof IGunObject gun)) {
                commandSender.sendMessage(Text.get("command.ammo.invalid-weapon-held"));
                return false;
            }
            commandSender.sendMessage(Text.get("command.ammo.weapon-charged-max"));
            weaponData.setInt("ammo", gun.getMaxAmmo());
            gun.update(player.getInventory().getItemInMainHand());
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
                CollectibleManager.getInstance().dropAmmoItem(gamePlayer.getGame(), ((Player) commandSender).getLocation(), amount);
                return true;
            }
            target = Bukkit.getPlayer(args[1]);
        } else
            target = (Player) commandSender;

        if (target == null) {
            commandSender.sendMessage(Text.format("command.generic.invalid-player", args[1]));
            return false;
        }

        ItemStack item = CollectibleManager.getInstance().getAmmoItem();
        target.getInventory().addItem(item);

        return true;
    }

}
