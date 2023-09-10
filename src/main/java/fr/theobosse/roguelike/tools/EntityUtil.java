package fr.theobosse.roguelike.tools;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.attribute.Attributable;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.UUID;

public class EntityUtil {
    public static double getMaxHeath(Damageable damageable) {
        if (damageable instanceof Attributable attributable) {
            AttributeInstance attribute = attributable.getAttribute(Attribute.GENERIC_MAX_HEALTH);
            if (attribute == null) {
                DebugUtil.warning("EntityUtil.getMaxHeath: Attempt to get max health of entity without GENERIC_MAX_HEALTH attribute");
                return -1.0;
            }
            return attribute.getValue();
        } else {
            DebugUtil.warning("EntityUtil.getMaxHeath: Attempt to get max health of non attributable entity");
            return -1.0;
        }
    }


    @Nullable
    public static Entity getEntityFromDataManager(DataManager dataManager, String fieldName) {
        try {
            return Bukkit.getEntity(UUID.fromString(dataManager.getString(fieldName)));
        } catch (Exception e) {
            return null;
        }
    }
}
