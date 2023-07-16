package fr.theobosse.roguelike.gui;

import fr.theobosse.roguelike.RogueLike;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;

import java.util.Random;

public class FloatingText {
    public static ArmorStand spawnFloatingText(Location loc, String text) {
        return spawnFloatingText(loc, text, 0.0);
    }

    public static ArmorStand spawnFloatingText(Location loc, String text, double randomAmount) {
        return spawnFloatingText(loc, text, randomAmount, -1);
    }

    public static ArmorStand spawnFloatingText(Location loc, String text, double randomAmount, int delay) {
        if (loc.getWorld() == null)
            return null;
        Random rnd = new Random();
        ArmorStand armorStand = (ArmorStand) loc.getWorld().spawnEntity(loc.clone().add(
                    randomAmount * (rnd.nextDouble() * 2 - 1),
                    randomAmount * (rnd.nextDouble() * 2 - 1) + 2,
                    randomAmount * (rnd.nextDouble() * 2 - 1)
                ),
                EntityType.ARMOR_STAND
        );
        armorStand.setVisible(false);
        armorStand.setCustomName(text);
        armorStand.setCustomNameVisible(true);
        armorStand.setGravity(false);
        armorStand.setMarker(true);

        if (delay > 0)
            Bukkit.getScheduler().runTaskLater(RogueLike.instance, armorStand::remove, delay);
        return armorStand;
    }
}
