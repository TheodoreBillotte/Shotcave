package fr.ninesliced.shotcave.object.armor;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.chemistry.GameEffect;
import fr.ninesliced.shotcave.api.chemistry.GameEffectParameters;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.armor.IArmor;
import fr.ninesliced.shotcave.api.object.armor.IArmorObject;
import fr.ninesliced.shotcave.api.object.module.ModuleContainer;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.manager.ChemistryManager;
import fr.ninesliced.shotcave.object.Ricochet;
import fr.ninesliced.shotcave.tool.*;
import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Armor extends ModuleContainer implements IArmor {
    private final ConfigurationSection configSection;
    private final double speed;
    private final double defense;
    private final double defenseToughness;
    private final double maxHealth;
    private final double bulletDamage;
    private final double meleeDamage;
    private final double cooldownReduction;
    private final double attackSpeed;
    private final double summonLifeDuration;
    private final double reviveReduction;
    private final double faintBonusMillis;
    private final double effectDurationBonus;
    private final double thornsPercentage;
    private final String id;
    private String name;
    private final List<String> lore;
    private final ArmorSlot slot;
    private final ArrayList<GameEffectParameters> revengeEffects;
    private final Ricochet revengeShock;


    public Armor(ConfigurationSection config) {
        this.configSection = config;
        this.id = config.getCurrentPath();

        Material material = Material.BARRIER;
        if (!config.contains("item.material"))
            LoggerUtil.warning("Armor.<init>: armor '" + config.getName() + "' has no material provided");
        try {
            material = Material.valueOf(config.getString("item.material", "BARRIER").toUpperCase());
        } catch (Exception e) {
            LoggerUtil.warning("Armor.<init>: armor '" + config.getName() + "' has invalid material.");
        }
        this.slot = ArmorManager.getInstance().getArmorSlot(material);
        if (this.slot == ArmorSlot.INVALID) {
            LoggerUtil.warning("Armor.<init>: armor with material '"+ material + "' is not wearable");
        }

        this.defense = config.getDouble("defense", 1);
        this.defenseToughness = config.getDouble("defense-toughness", 0);
        this.speed = config.getDouble("speed", 0);
        this.maxHealth = config.getDouble("max-health", 0);

        this.bulletDamage = config.getDouble("bullet-damage", 0) / 100;
        this.meleeDamage = config.getDouble("melee-damage", 0) / 100;
        this.cooldownReduction = config.getDouble("cooldown-reduction", 0);
        this.attackSpeed = config.getDouble("attack-speed", 0);
        this.summonLifeDuration = config.getDouble("summon-life-duration", 0);
        this.reviveReduction = config.getDouble("revive-reduction", 0.0);
        this.faintBonusMillis = GameUtil.ticksToMillis(config.getInt("faint-time-bonus", 0));
        this.effectDurationBonus = config.getDouble("effect-duration-bonus", 0.0) / 100.0;
        this.thornsPercentage = config.getDouble("thorns", 0.0) / 100.0;

        this.revengeEffects = ChemistryManager.getInstance().buildEffectParameterList(config.getConfigurationSection("revenge-effects"));
        this.revengeShock = config.contains("electric") ? new Ricochet(config.getConfigurationSection("electric")) : null;

        this.lore = config.getStringList("lore");

        ConfigurationSection itemSection = config.getConfigurationSection("item");

        if (itemSection == null) {
            String name = (config.getCurrentPath() == null) ? "[null]" : config.getCurrentPath();
            Shotcave.instance.getLogger().warning("WARNING: no item section found for '" +
                    name + "' armor. Aborting constructor of Armor."
            );
            return;
        }
        this.name = itemSection.getString("name");
    }

    public IArmorObject build(@Nullable IGame game) {
        ConfigurationSection itemSection = configSection.getConfigurationSection("item");

        ItemBuilder itemBuilder = new ItemBuilder(Objects.requireNonNull(itemSection));

        itemBuilder.setName(itemBuilder.getName());
        itemBuilder.setUnbreakable(true);

        ItemLore itemLore = new ItemLore();
        if (defense != 0) {
//            itemLore.add("§e\uD83D\uDEE1 Defense: §a" + defense, 2);
            itemLore.add(Text.format("armor.lore.defense", defense), 2);
            itemBuilder.setDefense(defense);
        }
        if (defenseToughness != 0) {
//            itemLore.add("§e⛨ Defense Toughness: §a" + defenseToughness, 2);
            itemLore.add(Text.format("armor.lore.defense-toughness", defenseToughness), 2);
            itemBuilder.setDefenseToughness(defenseToughness);
        }
        if (maxHealth != 0) {
//            itemLore.add("§c❤ Max Health: §a" + maxHealth + " ❤", 3);
            itemLore.add(Text.format("armor.lore.max-health", maxHealth), 3);
            itemBuilder.setmaxHealth(maxHealth);
        }
        if (bulletDamage != 0) {
//            itemLore.add("§4\uD83C\uDFF9 Bullet Damage: §a +" + bulletDamage + "%", 4);
            itemLore.add(Text.format("armor.lore.bullet-damage", bulletDamage * 100), 4);
        }
        if (meleeDamage != 0) {
            itemLore.add(Text.format("armor.lore.melee-damage", meleeDamage * 100), 4);
        }
        if (cooldownReduction != 0) {
            itemLore.add(Text.format("armor.lore.cooldown-reduction", cooldownReduction), 4);
        }
        if (effectDurationBonus != 0) {
            itemLore.add(Text.format("armor.lore.effect-duration-bonus", effectDurationBonus*100), 4);
        }
        if (attackSpeed != 0) {
            itemLore.add(Text.format("armor.lore.attack-speed", attackSpeed), 4);
        }
        if (summonLifeDuration != 0) {
            itemLore.add(Text.format("armor.lore.ally-lifespan", summonLifeDuration), 4);
        }
        if (thornsPercentage != 0) {
            itemLore.add(Text.format("armor.lore.thorns", thornsPercentage * 100), 4);
        }
        if (speed != 0) {
            itemLore.add(Text.format("armor.lore.speed", speed), 5);
            itemBuilder.setSpeed((speed / 100) * 0.2);
        }
        if (reviveReduction != 0) {
            itemLore.add(Text.format("armor.lore.revive-reduction", 100*reviveReduction), 6);
        }
        if (reviveReduction != 0) {
            itemLore.add(Text.format("armor.lore.faint-time-bonus", faintBonusMillis/1000.0), 6);
        }
        if (!this.revengeEffects.isEmpty()) {
            for (GameEffectParameters effectParams: this.revengeEffects) {
                itemLore.add(Text.format("armor.lore.revenge-effect", effectParams.probability()*100), 7);
                if (effectParams.probability() < 1.0) {
                    GameEffect effect = effectParams.effect();
                    itemLore.add("  " + effect.getLoreText(effectParams), 7);
                }
            }
        }
        if (this.revengeShock != null) {
            itemLore.add(Text.get("weapon.lore.revenge-shock.title"), 8);
            itemLore.add(Text.format("weapon.lore.revenge-shock.damage", this.revengeShock.getDamage()), 8);
            itemLore.add(Text.format("weapon.lore.revenge-shock.number", this.revengeShock.getRicochetNumber()), 8);
            itemLore.add(Text.format("weapon.lore.revenge-shock.range", this.revengeShock.getRicochetRange()), 8);
        }

        itemBuilder.getFlags().add(ItemFlag.HIDE_ATTRIBUTES);
        itemBuilder.getFlags().add(ItemFlag.HIDE_UNBREAKABLE);
        itemBuilder.getFlags().add(ItemFlag.HIDE_ARMOR_TRIM);
        itemBuilder.getFlags().add(ItemFlag.HIDE_DYE);
        ItemStack itemStack = itemBuilder.getItem();

        itemLore.applyLore(itemStack);

        IArmorObject armorObject = new ArmorObject(game, this, itemStack);

        IDataContainer dataContainer = new DataContainer(itemStack);
        dataContainer.setString("type", "armor");
        dataContainer.setString("armor_id", armorObject.getObjectId().toString());
        dataContainer.setBoolean("picked-up", false);

        if (game != null) {
            dataContainer.setString("game", game.getName());
            game.addArmor(armorObject);
        }

        return armorObject;
    }

    @Override
    public ConfigurationSection getSection() {
        return configSection;
    }

    @Override
    public double getDefense() {
        return defense;
    }

    @Override
    public double getDefenseToughness() {
        return defenseToughness;
    }

    @Override
    public double getBulletDamage() {
        return bulletDamage;
    }

    @Override
    public double getSummonLifeDuration() {
        return summonLifeDuration;
    }

    @Override
    public double getMeleeDamage() {
        return meleeDamage;
    }

    @Override
    public double getCooldownReduction() {
        return cooldownReduction;
    }

    @Override
    public double getAttackSpeed() {
        return attackSpeed;
    }

    @Override
    public double getMaxHealth() {
        return maxHealth;
    }

    @Override
    public List<String> getLore() {
        return lore;
    }

    @Override
    public double getSpeed() {
        return speed;
    }

    @Override
    public double getReviveReduction() {
        return reviveReduction;
    }
    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public ArmorSlot getSlot() {
        return slot;
    }

    @Override
    public ArrayList<GameEffectParameters> getRevengeEffects() {
        return revengeEffects;
    }

    @Override
    public double getFaintBonusMillis() {
        return faintBonusMillis;
    }

    @Override
    public double getEffectDurationBonus() {
        return effectDurationBonus;
    }

    @Override
    public double getThornsPercentage() {
        return thornsPercentage;
    }

    @Override
    public Ricochet getRevengeShock() {
        return revengeShock;
    }
}
