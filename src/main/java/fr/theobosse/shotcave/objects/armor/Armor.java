package fr.theobosse.shotcave.objects.armor;

import fr.theobosse.shotcave.ArmorManager;
import fr.theobosse.shotcave.Shotcave;
import fr.theobosse.shotcave.api.tools.DataContainer;
import fr.theobosse.shotcave.api.objects.IArmor;
import fr.theobosse.shotcave.tools.ItemBuilder;
import fr.theobosse.shotcave.tools.ItemLore;
import fr.theobosse.shotcave.tools.LoggerUtil;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Objects;

public class Armor extends ItemStack implements IArmor {
    private final ConfigurationSection configSection;
    private final ItemStack itemStack;
    private final double speed;
    private final double defense;
    private final double defenseToughness;
    private final double maxHealth;
    private final double bulletDamage;
    private final double meleeDamage;
    private final double cooldownReduction;
    private final double attackSpeed;
    private final double summonLifeDuration;
    private final String id;
    private String name;
    private final List<String> lore;
    private final ArmorSlot slot;


    public Armor(ConfigurationSection config) {
        this.configSection = config;
        this.id = config.getCurrentPath();
        this.itemStack = this.getItemStack();
        this.slot = ArmorManager.getArmorSlot(this.itemStack.getType());
        if (this.slot == ArmorSlot.INVALID) {
            LoggerUtil.warning("Armor.<init>: armor with material '"+ this.itemStack.getType() + "' is not valid");
        }

        this.defense = config.getDouble("defense", 1);
        this.defenseToughness = config.getDouble("defense-toughness", 0);
        this.speed = config.getDouble("speed", 0);
        this.maxHealth = config.getDouble("max-health", 0);

        this.bulletDamage = config.getDouble("bullet-damage", 0);
        this.meleeDamage = config.getDouble("melee-damage", 0);
        this.cooldownReduction = config.getDouble("cooldown-reduction", 0);
        this.attackSpeed = config.getDouble("attack-speed", 0);
        this.summonLifeDuration = config.getDouble("summon-life-duration", 0);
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

    public ItemStack build() {
        return this.itemStack.clone();
    }

    public ItemStack getItemStack() {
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
            itemLore.add(Text.format("armor.lore.bullet-damage", bulletDamage), 4);
        }
        if (meleeDamage != 0) {
            itemLore.add(Text.format("armor.lore.melee-damage", meleeDamage), 4);
        }
        if (cooldownReduction != 0) {
            itemLore.add(Text.format("armor.lore.cooldown-reduction", cooldownReduction), 4);
        }
        if (attackSpeed != 0) {
            itemLore.add(Text.format("armor.lore.attack-speed", attackSpeed), 4);
        }
        if (summonLifeDuration != 0) {
            itemLore.add(Text.format("armor.lore.ally-lifespan", summonLifeDuration), 4);
        }
        if (speed != 0) {
            itemLore.add(Text.format("armor.lore.speed", speed), 5);
            itemBuilder.setSpeed((speed / 100) * 0.2);
        }

        itemBuilder.getFlags().add(ItemFlag.HIDE_ATTRIBUTES);
        itemBuilder.getFlags().add(ItemFlag.HIDE_UNBREAKABLE);
        itemBuilder.getFlags().add(ItemFlag.HIDE_ARMOR_TRIM);
        itemBuilder.getFlags().add(ItemFlag.HIDE_DYE);
        ItemStack itemStack = itemBuilder.getItem();

        itemLore.applyLore(itemStack);

        DataContainer dataContainer = new DataContainer(itemStack);
        dataContainer.setString("type", "armor");
        dataContainer.setString("id", id);
        dataContainer.setBoolean("picked-up", false);

        return itemStack;
    }

    public double getDefense() {
        return defense;
    }

    public double getDefenseToughness() {
        return defenseToughness;
    }

    public double getBulletDamage() {
        return bulletDamage;
    }

    public double getSummonLifeDuration() {
        return summonLifeDuration;
    }

    public double getMeleeDamage() {
        return meleeDamage;
    }

    public double getCooldownReduction() {
        return cooldownReduction;
    }

    public double getAttackSpeed() {
        return attackSpeed;
    }

    public double getMaxHealth() {
        return maxHealth;
    }

    public List<String> getLore() {
        return lore;
    }

    public double getSpeed() {
        return speed;
    }

    public String getName() {
        return name;
    }

    public String getId() {
        return id;
    }

    public ArmorSlot getSlot() {
        return slot;
    }
}
