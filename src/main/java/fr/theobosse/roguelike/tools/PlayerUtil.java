package fr.theobosse.roguelike.tools;

import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;

import java.util.Objects;

public class PlayerUtil {
    public static double getPlayerMaxHeath(Player player) {
        AttributeInstance attribute = Objects.requireNonNull(player.getAttribute(Attribute.GENERIC_MAX_HEALTH));
        return attribute.getDefaultValue();
    }
}
