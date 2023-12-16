package fr.theobosse.shotcave.manager;

import fr.theobosse.shotcave.api.object.IArmor;
import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.object.armor.Armor;
import fr.theobosse.shotcave.object.armor.ArmorSlot;
import fr.theobosse.shotcave.tool.Configs;
import fr.theobosse.shotcave.tool.DataContainer;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.function.Function;

public class ArmorManager {
    public static final HashMap<String, Armor> armors = new HashMap<>();

    public static void load() {
        LoggerUtil.info("ArmorManager.load: loading armors...");
        YamlConfiguration config = Configs.getConfig("armors");
        if (config == null) {
            LoggerUtil.warning("ArmorManager.load: no armors.yml file found. Aborting loading of armors.");
            return;
        }
        armors.clear();
        for (String id : config.getKeys(false)) {
            ConfigurationSection configSection = config.getConfigurationSection(id);
            if (configSection == null)
                continue;

            Armor armor = new Armor(configSection);
            armors.put(id, armor);
        }
        LoggerUtil.info("ArmorManager.load: loaded " + armors.size() + " armors");
    }

    public static Armor getArmor(String id) {
        if (id == null) return null;
        if (!armors.containsKey(id)) {
            LoggerUtil.warning("ArmorManager.getArmor: cannot find armor with id '" + id + "', returning null");
            return null;
        }
        return armors.get(id);
    }

    public static boolean isArmor(ItemStack itemStack) {
        IDataContainer dataContainer = new DataContainer(itemStack);
        if (!dataContainer.containsString("type"))
            return false;
        return dataContainer.getString("type").equals("armor");
    }

    @Nullable
    public static Armor getHelmet(LivingEntity entity) {
        if (entity.getEquipment() == null) return null;
        return getArmor(entity.getEquipment().getHelmet());
    }

    @Nullable
    public static Armor getChestplate(LivingEntity entity) {
        if (entity.getEquipment() == null) return null;
        return getArmor(entity.getEquipment().getChestplate());
    }

    @Nullable
    public static Armor getLeggings(LivingEntity entity) {
        if (entity.getEquipment() == null) return null;
        return getArmor(entity.getEquipment().getLeggings());
    }

    @Nullable
    public static Armor getBoots(LivingEntity entity) {
        if (entity.getEquipment() == null) return null;
        return getArmor(entity.getEquipment().getBoots());
    }

    @Nullable
    public static Armor getArmor(ItemStack itemStack) {
        if (itemStack == null || !ArmorManager.isArmor(itemStack))
            return null;

        DataContainer dataContainer = new DataContainer(itemStack);
        String id = dataContainer.getString("id");

        if (id == null)
            return null;

        return getArmor(id);
    }

    @Nullable
    public static DataContainer getHelmetData(LivingEntity entity) {
        if (entity.getEquipment() == null) return null;
        ItemStack itemStack = entity.getEquipment().getHelmet();
        return getArmorData(itemStack);
    }

    @Nullable
    public static DataContainer getChestplateData(LivingEntity entity) {
        if (entity.getEquipment() == null) return null;
        ItemStack itemStack = entity.getEquipment().getChestplate();
        return getArmorData(itemStack);
    }

    @Nullable
    public static DataContainer getLeggingsData(LivingEntity entity) {
        if (entity.getEquipment() == null) return null;
        ItemStack itemStack = entity.getEquipment().getLeggings();
        return getArmorData(itemStack);
    }

    @Nullable
    public static DataContainer getBootsData(LivingEntity entity) {
        if (entity.getEquipment() == null) return null;
        ItemStack itemStack = entity.getEquipment().getBoots();
        return getArmorData(itemStack);
    }

    @Nullable
    public static DataContainer getArmorData(ItemStack itemStack) {
        if (itemStack == null) return null;
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null || !isArmor(itemStack))
            return null;
        return new DataContainer(itemStack);
    }

    private static double getArmorPropertySum(LivingEntity entity, Function<Armor, Double> damageFunction) {
        double propertySum = 0;
//        IGameLivingEntity gameLivEnt = EntityManager.getGameLivingEntityStatic(entity);
//        if (gameLivEnt == null)
//            return 0.0;
//        for (Armor armor: gameLivEnt.getArmors()) {
//            propertySum += damageFunction.apply(helmet);
//        }
//        return propertySum;
        Armor helmet = getHelmet(entity);
        if (helmet != null) {
            propertySum += damageFunction.apply(helmet);
        }
        Armor chestplate = getChestplate(entity);
        if (chestplate != null) {
            propertySum += damageFunction.apply(chestplate);
        }
        Armor leggings = getLeggings(entity);
        if (leggings != null) {
            propertySum += damageFunction.apply(leggings);
        }
        Armor boots = getBoots(entity);
        if (boots != null) {
            propertySum += damageFunction.apply(boots);
        }
        return propertySum;
    }

    public static double getBulletDamage(LivingEntity entity) {
        return 1 + getArmorPropertySum(entity, (Armor::getBulletDamage) );
    }

    public static double getTotalDefense(LivingEntity entity) {
        return getArmorPropertySum(entity, (Armor::getDefense) );
    }
    public static double getTotalDefenseToughness(LivingEntity entity) {
        return getArmorPropertySum(entity, (Armor::getDefenseToughness) );
    }

    public static double getMeleeDamage(LivingEntity entity) {
        return 1 + getArmorPropertySum(entity, (Armor::getMeleeDamage) );
    }

    public static double getCooldownReduction(LivingEntity entity) {
        return getArmorPropertySum(entity, (Armor::getCooldownReduction) );
    }

    public static double getAttackSpeedIncrease(LivingEntity entity) {
        return getArmorPropertySum(entity, (Armor::getAttackSpeed) );
    }

    public static double getSummonLifeDuration(LivingEntity entity) {
        return getArmorPropertySum(entity, (IArmor::getSummonLifeDuration) );
    }

    public static double getReviveReduction(LivingEntity entity) {
        return getArmorPropertySum(entity, (IArmor::getReviveReduction) );
    }
    public static double getFaintBonusMillis(LivingEntity entity) {
        return getArmorPropertySum(entity, (IArmor::getFaintBonusMillis));
    }

    public static double getEffectDurationBonus(LivingEntity entity) {
        return 1 + getArmorPropertySum(entity, (IArmor::getEffectDurationBonus));
    }

    public static double getThornsPercentage(LivingEntity entity) {
        return getArmorPropertySum(entity, (IArmor::getThornsPercentage));
    }

    public static ArmorSlot getArmorSlot(Material material) {
        return switch (material) {
            case LEATHER_HELMET,
                    IRON_HELMET,
                    GOLDEN_HELMET,
                    CHAINMAIL_HELMET,
                    DIAMOND_HELMET,
                    NETHERITE_HELMET,
                    PLAYER_HEAD,
                    TURTLE_HELMET,
                    CARVED_PUMPKIN
                    -> ArmorSlot.HELMET;
            case LEATHER_CHESTPLATE,
                    IRON_CHESTPLATE,
                    GOLDEN_CHESTPLATE,
                    CHAINMAIL_CHESTPLATE,
                    DIAMOND_CHESTPLATE,
                    NETHERITE_CHESTPLATE,
                    ELYTRA
                    -> ArmorSlot.CHESTPLATE;
            case LEATHER_LEGGINGS,
                    IRON_LEGGINGS,
                    GOLDEN_LEGGINGS,
                    CHAINMAIL_LEGGINGS,
                    DIAMOND_LEGGINGS,
                    NETHERITE_LEGGINGS
                    -> ArmorSlot.LEGGINGS;
            case LEATHER_BOOTS,
                    IRON_BOOTS,
                    GOLDEN_BOOTS,
                    CHAINMAIL_BOOTS,
                    DIAMOND_BOOTS,
                    NETHERITE_BOOTS
                    -> ArmorSlot.BOOTS;
            default -> ArmorSlot.INVALID;
        };
    }
}
