package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.objects.collectibles.Collectible;
import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.translation.Text;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.v1_20_R1.inventory.CraftItemStack;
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
            Weapon weapon = Weapon.getWeapon(player);
            DataManager weaponData = Weapon.getWeaponData(player);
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
                Collectible.dropAmmoItem(((Player) commandSender).getLocation(), amount);
                return true;
            }
            target = Bukkit.getPlayer(args[1]);
        } else
            target = (Player) commandSender;

        if (target == null) {
            commandSender.sendMessage(Text.format("command.generic.invalid-player", args[1]));
            return false;
        }

        ItemStack item = Collectible.getAmmoItem(amount);

        target.getInventory().addItem(item);

        ItemStack key = new ItemStack(Material.LEVER);

        net.minecraft.server. stack = CraftItemStack.asNMSCopy(key);
        CompoundTag placeable = (CompoundTag) stack.getTag().get("CanPlaceOn");
        placeable.put("CanPlaceOn" , StringTag.valueOf("minecraft:lodestone"));
        stack.setTag(placeable);
        ItemStack craftKey = CraftItemStack.asCraftMirror(stack);

        player.getInventory().addItem(craftKey);

        return true;
    }

}
