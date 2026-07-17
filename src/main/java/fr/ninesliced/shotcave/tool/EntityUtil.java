package fr.ninesliced.shotcave.tool;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariableValue;
import io.lumine.mythic.api.mobs.MythicMob;
import io.lumine.mythic.bukkit.BukkitAdapter;
import io.lumine.mythic.bukkit.MythicBukkit;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.joml.Vector2d;

import javax.annotation.Nullable;
import java.util.Locale;
import java.util.UUID;

public class EntityUtil {
    public static double getMaxHeath(LivingEntity livingEntity) {
        AttributeInstance attribute = livingEntity.getAttribute(Attribute.MAX_HEALTH);
        if (attribute == null) {
            LoggerUtil.warning("EntityUtil.getMaxHeath: Attempt to get max health of entity without GENERIC_MAX_HEALTH attribute");
            return -1.0;
        }
        return attribute.getValue();
    }

    public static net.minecraft.world.entity.EntityType<?> getNMSEntityType(EntityType type) {
        NamespacedKey key = type.getKeyOrNull();
        if (key == null)
            return null;

        return BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.fromNamespaceAndPath(key.getNamespace(), key.getKey()));
    }

    /*
    * @return Vector2d(width, height)
     */
    public static Vector2d getEntitySize(EntityType type) {
        net.minecraft.world.entity.EntityType<?> nmsEntity = getNMSEntityType(type);
        if (nmsEntity == null) {
            return null;
        }
        return new Vector2d(nmsEntity.getWidth(), nmsEntity.getHeight());
    }

    public static boolean canSpawn(String entity, Location location) {
        if (location.clone().subtract(0, 1, 0).getBlock().isPassable())
            return false;

        double width;
        double height;

        EntityType entityType = null;

        try {
            entityType = EntityType.valueOf(entity.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            if (Shotcave.instance.isPluginEnabled("MythicMobs")) {
                MythicMob mob = MythicBukkit.inst().getMobManager().getMythicMob(entity).orElse(null);
                if (mob != null) {
                    try {
                        entityType = EntityType.valueOf(mob.getEntityType().name());
                    } catch (IllegalArgumentException ignored) {}
                }
            }
        }

        if (entityType == null) {
            LoggerUtil.warning("EntityUtil.canSpawn: Attempt to spawn entity " + entity + " that does not exist");
            return false;
        }

        net.minecraft.world.entity.EntityType<?> nmsEntity = getNMSEntityType(entityType);
        if (nmsEntity == null) {
            LoggerUtil.warning("EntityUtil.canSpawn: Attempt to spawn entity " + entity + " that does not exist");
            return false;
        }

        width = nmsEntity.getWidth();
        height = nmsEntity.getHeight();

        Location loc = location.clone().subtract(width / 2D, 0, width / 2D);


        for (double x = 0; x < width; x += 1.0) {
            for (double z = 0; z < width; z += 1.0) {
                for (double y = 0; y < height; y += 1.0) {
                    Location blockLoc = loc.clone().add(x, y, z);
                    if (!blockLoc.getBlock().isPassable()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    @Nullable
    public static Entity getEntityFromDataManager(IDataContainer dataContainer, String fieldName) {
        try {
            return Bukkit.getEntity(UUID.fromString(dataContainer.getString(fieldName)));
        } catch (Exception e) {
            return null;
        }
    }

    @Nullable
    public static Entity getEntityFromVariables(ContextVariables variables, String fieldName) {
        VariableValue value = variables.getValue(fieldName);
        if (value == null)
            return null;

        try {
            return Bukkit.getEntity(UUID.fromString(value.getString()));
        } catch (Exception e) {
            return null;
        }
    }
}
