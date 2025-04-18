package fr.ninesliced.shotcave.tool;

import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariableValue;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.joml.Vector2d;

import javax.annotation.Nullable;
import java.util.UUID;

public class EntityUtil {

    private final static net.minecraft.world.entity.EntityType<?>[] ENTITY_TYPES = new net.minecraft.world.entity.EntityType[] {
            net.minecraft.world.entity.EntityType.ITEM,
            net.minecraft.world.entity.EntityType.EXPERIENCE_ORB,
            net.minecraft.world.entity.EntityType.AREA_EFFECT_CLOUD,
            net.minecraft.world.entity.EntityType.ELDER_GUARDIAN,
            net.minecraft.world.entity.EntityType.WITHER_SKELETON,
            net.minecraft.world.entity.EntityType.STRAY,
            net.minecraft.world.entity.EntityType.EGG,
            net.minecraft.world.entity.EntityType.LEASH_KNOT,
            net.minecraft.world.entity.EntityType.PAINTING,
            net.minecraft.world.entity.EntityType.ARROW,
            net.minecraft.world.entity.EntityType.SNOWBALL,
            net.minecraft.world.entity.EntityType.FIREBALL,
            net.minecraft.world.entity.EntityType.SMALL_FIREBALL,
            net.minecraft.world.entity.EntityType.ENDER_PEARL,
            net.minecraft.world.entity.EntityType.EYE_OF_ENDER,
            net.minecraft.world.entity.EntityType.POTION,
            net.minecraft.world.entity.EntityType.EXPERIENCE_BOTTLE,
            net.minecraft.world.entity.EntityType.ITEM_FRAME,
            net.minecraft.world.entity.EntityType.WITHER_SKULL,
            net.minecraft.world.entity.EntityType.TNT,
            net.minecraft.world.entity.EntityType.FALLING_BLOCK,
            net.minecraft.world.entity.EntityType.FIREWORK_ROCKET,
            net.minecraft.world.entity.EntityType.HUSK,
            net.minecraft.world.entity.EntityType.SPECTRAL_ARROW,
            net.minecraft.world.entity.EntityType.SHULKER_BULLET,
            net.minecraft.world.entity.EntityType.DRAGON_FIREBALL,
            net.minecraft.world.entity.EntityType.ZOMBIE_VILLAGER,
            net.minecraft.world.entity.EntityType.SKELETON_HORSE,
            net.minecraft.world.entity.EntityType.ZOMBIE_HORSE,
            net.minecraft.world.entity.EntityType.ARMOR_STAND,
            net.minecraft.world.entity.EntityType.DONKEY,
            net.minecraft.world.entity.EntityType.MULE,
            net.minecraft.world.entity.EntityType.EVOKER_FANGS,
            net.minecraft.world.entity.EntityType.EVOKER,
            net.minecraft.world.entity.EntityType.VEX,
            net.minecraft.world.entity.EntityType.VINDICATOR,
            net.minecraft.world.entity.EntityType.ILLUSIONER,
            net.minecraft.world.entity.EntityType.COMMAND_BLOCK_MINECART,
            net.minecraft.world.entity.EntityType.MINECART,
            net.minecraft.world.entity.EntityType.CHEST_MINECART,
            net.minecraft.world.entity.EntityType.FURNACE_MINECART,
            net.minecraft.world.entity.EntityType.TNT_MINECART,
            net.minecraft.world.entity.EntityType.HOPPER_MINECART,
            net.minecraft.world.entity.EntityType.SPAWNER_MINECART,
            net.minecraft.world.entity.EntityType.CREEPER,
            net.minecraft.world.entity.EntityType.SKELETON,
            net.minecraft.world.entity.EntityType.SPIDER,
            net.minecraft.world.entity.EntityType.GIANT,
            net.minecraft.world.entity.EntityType.ZOMBIE,
            net.minecraft.world.entity.EntityType.SLIME,
            net.minecraft.world.entity.EntityType.GHAST,
            net.minecraft.world.entity.EntityType.ZOMBIFIED_PIGLIN,
            net.minecraft.world.entity.EntityType.ENDERMAN,
            net.minecraft.world.entity.EntityType.CAVE_SPIDER,
            net.minecraft.world.entity.EntityType.SILVERFISH,
            net.minecraft.world.entity.EntityType.BLAZE,
            net.minecraft.world.entity.EntityType.MAGMA_CUBE,
            net.minecraft.world.entity.EntityType.ENDER_DRAGON,
            net.minecraft.world.entity.EntityType.WITHER,
            net.minecraft.world.entity.EntityType.BAT,
            net.minecraft.world.entity.EntityType.WITCH,
            net.minecraft.world.entity.EntityType.ENDERMITE,
            net.minecraft.world.entity.EntityType.GUARDIAN,
            net.minecraft.world.entity.EntityType.SHULKER,
            net.minecraft.world.entity.EntityType.PIG,
            net.minecraft.world.entity.EntityType.SHEEP,
            net.minecraft.world.entity.EntityType.COW,
            net.minecraft.world.entity.EntityType.CHICKEN,
            net.minecraft.world.entity.EntityType.SQUID,
            net.minecraft.world.entity.EntityType.WOLF,
            net.minecraft.world.entity.EntityType.MOOSHROOM,
            net.minecraft.world.entity.EntityType.SNOW_GOLEM,
            net.minecraft.world.entity.EntityType.OCELOT,
            net.minecraft.world.entity.EntityType.IRON_GOLEM,
            net.minecraft.world.entity.EntityType.HORSE,
            net.minecraft.world.entity.EntityType.RABBIT,
            net.minecraft.world.entity.EntityType.POLAR_BEAR,
            net.minecraft.world.entity.EntityType.LLAMA,
            net.minecraft.world.entity.EntityType.LLAMA_SPIT,
            net.minecraft.world.entity.EntityType.PARROT,
            net.minecraft.world.entity.EntityType.VILLAGER,
            net.minecraft.world.entity.EntityType.END_CRYSTAL,
            net.minecraft.world.entity.EntityType.TURTLE,
            net.minecraft.world.entity.EntityType.PHANTOM,
            net.minecraft.world.entity.EntityType.TRIDENT,
            net.minecraft.world.entity.EntityType.COD,
            net.minecraft.world.entity.EntityType.SALMON,
            net.minecraft.world.entity.EntityType.PUFFERFISH,
            net.minecraft.world.entity.EntityType.TROPICAL_FISH,
            net.minecraft.world.entity.EntityType.DROWNED,
            net.minecraft.world.entity.EntityType.DOLPHIN,
            net.minecraft.world.entity.EntityType.CAT,
            net.minecraft.world.entity.EntityType.PANDA,
            net.minecraft.world.entity.EntityType.PILLAGER,
            net.minecraft.world.entity.EntityType.RAVAGER,
            net.minecraft.world.entity.EntityType.TRADER_LLAMA,
            net.minecraft.world.entity.EntityType.WANDERING_TRADER,
            net.minecraft.world.entity.EntityType.FOX,
            net.minecraft.world.entity.EntityType.BEE,
            net.minecraft.world.entity.EntityType.HOGLIN,
            net.minecraft.world.entity.EntityType.PIGLIN,
            net.minecraft.world.entity.EntityType.STRIDER,
            net.minecraft.world.entity.EntityType.ZOGLIN,
            net.minecraft.world.entity.EntityType.PIGLIN_BRUTE,
            net.minecraft.world.entity.EntityType.AXOLOTL,
            net.minecraft.world.entity.EntityType.GLOW_ITEM_FRAME,
            net.minecraft.world.entity.EntityType.GLOW_SQUID,
            net.minecraft.world.entity.EntityType.GOAT,
            net.minecraft.world.entity.EntityType.MARKER,
            net.minecraft.world.entity.EntityType.ALLAY,
            net.minecraft.world.entity.EntityType.FROG,
            net.minecraft.world.entity.EntityType.TADPOLE,
            net.minecraft.world.entity.EntityType.WARDEN,
            net.minecraft.world.entity.EntityType.CAMEL,
            net.minecraft.world.entity.EntityType.BLOCK_DISPLAY,
            net.minecraft.world.entity.EntityType.INTERACTION,
            net.minecraft.world.entity.EntityType.ITEM_DISPLAY,
            net.minecraft.world.entity.EntityType.SNIFFER,
            net.minecraft.world.entity.EntityType.TEXT_DISPLAY,
            net.minecraft.world.entity.EntityType.BREEZE,
            net.minecraft.world.entity.EntityType.WIND_CHARGE,
            net.minecraft.world.entity.EntityType.BREEZE_WIND_CHARGE,
            net.minecraft.world.entity.EntityType.ARMADILLO,
            net.minecraft.world.entity.EntityType.BOGGED,
            net.minecraft.world.entity.EntityType.OMINOUS_ITEM_SPAWNER,
            net.minecraft.world.entity.EntityType.ACACIA_BOAT,
            net.minecraft.world.entity.EntityType.ACACIA_CHEST_BOAT,
            net.minecraft.world.entity.EntityType.BAMBOO_RAFT,
            net.minecraft.world.entity.EntityType.BAMBOO_CHEST_RAFT,
            net.minecraft.world.entity.EntityType.BIRCH_BOAT,
            net.minecraft.world.entity.EntityType.BIRCH_CHEST_BOAT,
            net.minecraft.world.entity.EntityType.CHERRY_BOAT,
            net.minecraft.world.entity.EntityType.CHERRY_CHEST_BOAT,
            net.minecraft.world.entity.EntityType.DARK_OAK_BOAT,
            net.minecraft.world.entity.EntityType.DARK_OAK_CHEST_BOAT,
            net.minecraft.world.entity.EntityType.JUNGLE_BOAT,
            net.minecraft.world.entity.EntityType.JUNGLE_CHEST_BOAT,
            net.minecraft.world.entity.EntityType.MANGROVE_BOAT,
            net.minecraft.world.entity.EntityType.MANGROVE_CHEST_BOAT,
            net.minecraft.world.entity.EntityType.OAK_BOAT,
            net.minecraft.world.entity.EntityType.OAK_CHEST_BOAT,
            net.minecraft.world.entity.EntityType.PALE_OAK_BOAT,
            net.minecraft.world.entity.EntityType.PALE_OAK_CHEST_BOAT,
            net.minecraft.world.entity.EntityType.SPRUCE_BOAT,
            net.minecraft.world.entity.EntityType.SPRUCE_CHEST_BOAT,
            net.minecraft.world.entity.EntityType.CREAKING,
            net.minecraft.world.entity.EntityType.FISHING_BOBBER,
            net.minecraft.world.entity.EntityType.LIGHTNING_BOLT,
            net.minecraft.world.entity.EntityType.PLAYER,
            null,
    };

    public static double getMaxHeath(LivingEntity livingEntity) {
        AttributeInstance attribute = livingEntity.getAttribute(Attribute.MAX_HEALTH);
        if (attribute == null) {
            LoggerUtil.warning("EntityUtil.getMaxHeath: Attempt to get max health of entity without GENERIC_MAX_HEALTH attribute");
            return -1.0;
        }
        return attribute.getValue();
    }

    public static net.minecraft.world.entity.EntityType<?> getNMSEntityType(EntityType type) {
        return ENTITY_TYPES[type.ordinal()];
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

    public static boolean canSpawn(EntityType entity, Location location) {
        if ((!entity.isSpawnable() && !entity.equals(EntityType.PLAYER)) ||
                location.clone().subtract(0, 1, 0).getBlock().isPassable()) {
            return false;
        }

        // NMS begin
        net.minecraft.world.entity.EntityType<?> nmsEntity = getNMSEntityType(entity);
        if (nmsEntity == null) {
            return false;
        }
        double width = nmsEntity.getWidth();
        double height = nmsEntity.getHeight();
        // NMS end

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
