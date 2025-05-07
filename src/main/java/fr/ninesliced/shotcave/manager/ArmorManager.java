package fr.ninesliced.shotcave.manager;

import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.armor.IArmorObject;
import fr.ninesliced.shotcave.api.object.armor.IArmorStat;
import fr.ninesliced.shotcave.api.object.armor.set.IArmorSet;
import fr.ninesliced.shotcave.api.object.armor.set.IArmorSetStep;
import fr.ninesliced.shotcave.api.object.armor.set.IArmorSetStepObject;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.module.IModuleContainer;
import fr.ninesliced.shotcave.object.armor.Armor;
import fr.ninesliced.shotcave.object.armor.ArmorSlot;
import fr.ninesliced.shotcave.object.armor.set.ArmorSet;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import fr.ninesliced.shotcave.tool.Tuple;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nullable;
import java.util.*;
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
    private final HashMap<String, IArmorSet> armorSets = new HashMap<>();

    public void load() {
        loadArmorSets();
        loadArmors();
    }

    private void loadArmorSets() {
        LoggerUtil.info("loading armor sets...");
        YamlConfiguration config = Configs.getConfig("armor-sets");
        if (config == null) {
            LoggerUtil.warning("ArmorManager.load: no armor-sets.yml file found. Aborting loading of armor sets.");
            return;
        }
        armorSets.clear();
        for (String id : config.getKeys(false)) {
            ConfigurationSection configSection = config.getConfigurationSection(id);
            if (configSection == null)
                continue;

            IArmorSet armorSet = new ArmorSet(configSection);
            armorSets.put(id, armorSet);
        }
        LoggerUtil.info("loaded " + armorSets.size() + " armor sets");
    }

    private void loadArmors() {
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

    public List<IArmorSetStepObject> getArmorSetStep(IGameLivingEntity entity) {
        if (!(entity instanceof IGamePlayer player))
            return List.of();

        List<IArmorSetStepObject> armorSetSteps = new ArrayList<>();
        for (Tuple<IArmorSetStepObject, IArmorSetStepObject> armorSetStep : player.getArmorSetSteps().values()) {
            armorSetSteps.add(armorSetStep.getA());
            armorSetSteps.add(armorSetStep.getB());
        }

        return armorSetSteps;
    }

    public List<IArmorSet> getArmorSets() {
        return new ArrayList<>(armorSets.values());
    }

    public List<IArmorSetStep> getArmorSetSteps() {
        List<IArmorSetStep> armorSetSteps = new ArrayList<>();
        for (IArmorSet armorSet : armorSets.values()) {
            armorSetSteps.addAll(Arrays.asList(armorSet.getStep()));
            armorSetSteps.add(armorSet.getDefaultStep());
        }
        return armorSetSteps;
    }

    public IArmorSet getArmorSet(String armorSet) {
        return armorSets.get(armorSet);
    }

    private double getArmorPropertySum(IGameLivingEntity entity, Function<IArmorStat, Double> damageFunction) {
        double propertySum = 0;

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

        List<IArmorSetStepObject> armorSetSteps = getArmorSetStep(entity);
        for (IArmorSetStepObject armorSetStep : armorSetSteps)
            propertySum += damageFunction.apply(armorSetStep);

        return propertySum;
    }

    public double getBulletDamage(IGameLivingEntity entity) {
        return 1 + getArmorPropertySum(entity, IArmorStat::getBulletDamage);
    }

    public double getTotalDefense(IGameLivingEntity entity) {
        return getArmorPropertySum(entity, IArmorStat::getDefense);
    }

    public double getTotalDefenseToughness(IGameLivingEntity entity) {
        return getArmorPropertySum(entity, IArmorStat::getDefenseToughness);
    }

    public double getMeleeDamage(IGameLivingEntity entity) {
        return 1 + getArmorPropertySum(entity, IArmorStat::getMeleeDamage);
    }

    public double getCooldownReduction(IGameLivingEntity entity) {
        return getArmorPropertySum(entity, IArmorStat::getCooldownReduction);
    }

    public double getAttackSpeedIncrease(IGameLivingEntity entity) {
        return getArmorPropertySum(entity, IArmorStat::getAttackSpeed);
    }

    public double getSummonLifeDuration(IGameLivingEntity entity) {
        return getArmorPropertySum(entity, IArmorStat::getSummonLifeDuration);
    }

    public double getReviveReduction(IGameLivingEntity entity) {
        return getArmorPropertySum(entity, IArmorStat::getReviveReduction);
    }

    public double getFaintBonusMillis(IGameLivingEntity entity) {
        return getArmorPropertySum(entity, IArmorStat::getFaintBonusMillis);
    }

    public double getEffectDurationBonus(IGameLivingEntity entity) {
        return 1 + getArmorPropertySum(entity, IArmorStat::getEffectDurationBonus);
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
