package fr.ninesliced.shotcave.manager;

import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.armor.IArmorObject;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.object.armor.Armor;
import fr.ninesliced.shotcave.object.armor.ArmorSlot;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

public class ArmorManager {
    private static ArmorManager instance = null;

    public static ArmorManager getInstance() {
        if (instance == null) {
            instance = new ArmorManager();
        }
        return instance;
    }

    private final HashMap<String, Armor> armors = new HashMap<>();

    public void load() {
        LoggerUtil.info("loading armors...");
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
        LoggerUtil.info("loaded " + armors.size() + " armors");
    }

    public Armor getArmor(String id) {
        if (id == null) return null;
        if (!armors.containsKey(id)) {
            LoggerUtil.warning("ArmorManager.getArmor: cannot find armor with id '" + id + "', returning null");
            return null;
        }
        return armors.get(id);
    }

    public List<Armor> getArmors() {
        return new ArrayList<>(armors.values());
    }

    public Set<String> getArmorIds() {
        return armors.keySet();
    }

    public boolean isArmor(ItemStack itemStack) {
        IDataContainer dataContainer = new DataContainer(itemStack);
        if (!dataContainer.containsString("type"))
            return false;
        return dataContainer.getString("type").equals("armor");
    }

    @Nullable
    public IArmorObject getHelmet(IGameLivingEntity entity) {
        if (entity.getLivingEntity().getEquipment() == null) return null;
        return getArmor(entity.getLivingEntity().getEquipment().getHelmet());
    }

    @Nullable
    public IArmorObject getChestplate(IGameLivingEntity entity) {
        if (entity.getLivingEntity().getEquipment() == null) return null;
        return getArmor(entity.getLivingEntity().getEquipment().getChestplate());
    }

    @Nullable
    public IArmorObject getLeggings(IGameLivingEntity entity) {
        if (entity.getLivingEntity().getEquipment() == null) return null;
        return getArmor(entity.getLivingEntity().getEquipment().getLeggings());
    }

    @Nullable
    public IArmorObject getBoots(IGameLivingEntity entity) {
        if (entity.getLivingEntity().getEquipment() == null) return null;
        return getArmor(entity.getLivingEntity().getEquipment().getBoots());
    }

    @Nullable
    public IArmorObject getArmor(ItemStack itemStack) {
        if (itemStack == null || !this.isArmor(itemStack))
            return null;

        return GameManager.getInstance().getArmorObject(itemStack);
    }

    public List<IArmorObject> getFullArmor(IGameLivingEntity entity) {
        List<IArmorObject> armors = new ArrayList<>();
        IArmorObject helmet = getHelmet(entity);
        if (helmet != null) {
            armors.add(helmet);
        }
        IArmorObject chestplate = getChestplate(entity);
        if (chestplate != null) {
            armors.add(chestplate);
        }
        IArmorObject leggings = getLeggings(entity);
        if (leggings != null) {
            armors.add(leggings);
        }
        IArmorObject boots = getBoots(entity);
        if (boots != null) {
            armors.add(boots);
        }
        return armors;
    }

    public List<IArmorObject> getFullArmor(IGameEntity entity) {
        if (!(entity instanceof IGameLivingEntity))
            return new ArrayList<>();
        return getFullArmor((IGameLivingEntity) entity);
    }

    private double getArmorPropertySum(IGameLivingEntity entity, Function<IArmorObject, Double> damageFunction) {
        double propertySum = 0;
//        IGameLivingEntity gameLivEnt = EntityManager.getGameLivingEntity(entity);
//        if (gameLivEnt == null)
//            return 0.0;
//        for (Armor armor: gameLivEnt.getArmors()) {
//            propertySum += damageFunction.apply(helmet);
//        }
//        return propertySum;
        IArmorObject helmet = getHelmet(entity);
        if (helmet != null) {
            propertySum += damageFunction.apply(helmet);
        }
        IArmorObject chestplate = getChestplate(entity);
        if (chestplate != null) {
            propertySum += damageFunction.apply(chestplate);
        }
        IArmorObject leggings = getLeggings(entity);
        if (leggings != null) {
            propertySum += damageFunction.apply(leggings);
        }
        IArmorObject boots = getBoots(entity);
        if (boots != null) {
            propertySum += damageFunction.apply(boots);
        }
        return propertySum;
    }

    public double getBulletDamage(IGameLivingEntity entity) {
        return 1 + getArmorPropertySum(entity, (IArmorObject::getBulletDamage) );
    }

    public double getTotalDefense(IGameLivingEntity entity) {
        return getArmorPropertySum(entity, (IArmorObject::getDefense) );
    }
    public double getTotalDefenseToughness(IGameLivingEntity entity) {
        return getArmorPropertySum(entity, (IArmorObject::getDefenseToughness) );
    }

    public double getMeleeDamage(IGameLivingEntity entity) {
        return 1 + getArmorPropertySum(entity, (IArmorObject::getMeleeDamage) );
    }

    public double getCooldownReduction(IGameLivingEntity entity) {
        return getArmorPropertySum(entity, (IArmorObject::getCooldownReduction) );
    }

    public double getAttackSpeedIncrease(IGameLivingEntity entity) {
        return getArmorPropertySum(entity, (IArmorObject::getAttackSpeed) );
    }

    public double getSummonLifeDuration(IGameLivingEntity entity) {
        return getArmorPropertySum(entity, (IArmorObject::getSummonLifeDuration) );
    }

    public double getReviveReduction(IGameLivingEntity entity) {
        return getArmorPropertySum(entity, (IArmorObject::getReviveReduction) );
    }
    public double getFaintBonusMillis(IGameLivingEntity entity) {
        return getArmorPropertySum(entity, (IArmorObject::getFaintBonusMillis));
    }

    public double getEffectDurationBonus(IGameLivingEntity entity) {
        return 1 + getArmorPropertySum(entity, (IArmorObject::getEffectDurationBonus));
    }

    public double getThornsPercentage(IGameLivingEntity entity) {
        return getArmorPropertySum(entity, (IArmorObject::getThornsPercentage));
    }

    public ArmorSlot getArmorSlot(Material material) {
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
