package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.objects.collectibles.Collectible;
import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.translation.Text;
import fr.theobosse.roguelike.ui.UIManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class TestCommand implements CommandExecutor {

  @Override
  public boolean onCommand(@NotNull CommandSender commandSender,
                           @NotNull Command command, @NotNull String cmd,
                           @NotNull String[] args) {
    if (!(commandSender instanceof Player player)) {
      commandSender.sendMessage(Text.get("command.generic.run-by-console"));
      return false;
    }

    switch (args[0]) {
            case "shoot" -> cmdShoot(player, args);
            case "notif" -> cmdNotif(player, args);
        }

        return true;
    }

    private void cmdNotif(Player player, String[] args) {
        player.sendMessage("new notif " + args[1]);
        UIManager.newNotification(player, args[1]);
    }

    private void cmdShoot(Player player, String[] args) {
        for (Entity entity: player.getWorld().getEntities()) {
                if (entity instanceof LivingEntity livingEntity) {
                  Weapon weapon = Weapon.getWeapon(livingEntity);
                  if (weapon instanceof Gun gun)
                    gun.shoot(livingEntity);
                }
              }
            }
  }
