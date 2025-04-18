package fr.ninesliced.shotcave.tool;

import fr.ninesliced.shotcave.Shotcave;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.*;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.profile.PlayerTextures;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.*;

public class ItemBuilder {
    private final ConfigurationSection section;
    private HashMap<Enchantment, Integer> enchants;
    private List<ItemFlag> flags;
    private boolean unbreakable;
    private List<String> lore;
    private Material material;
    private String name;
    private int amount;
    private double defense;
    private double defenseToughness;
    private double maxHealth;
    private short durability;
    private double damage;
    private double attackSpeed;
    private double speed;
    private double sneakSpeed;
    private double kbResistance; // entity and explosion
    private double knockback;
    private double scale;
    private double stepHeight;
    private double gravity;
    private double jumpStrength;
    private double burnTime;
    private double reach;

    public ItemBuilder(ConfigurationSection section) {
        assert section != null;
        this.section = section;
        lore = new ArrayList<>();
        flags = new ArrayList<>();
        enchants = new HashMap<>();
        damage = -1;
        attackSpeed = 0;
        speed = 0;
        amount = 1;
        durability = 0;
        sneakSpeed = -1;
        kbResistance = -1;
        knockback = -1;
        scale = -1;
        stepHeight = -1;
        gravity = -1;
        jumpStrength = -1;
        burnTime = -1;
        reach = -1;

        if (section.contains("material"))
            material = Material.getMaterial(Objects.requireNonNull(section.getString("material")));

        if (section.contains("name"))
            name = section.getString("name");

        if (section.contains("amount"))
            amount = section.getInt("amount");

        if (section.contains("defense"))
            defense = section.getDouble("defense");

        if (section.contains("defense-toughness"))
            defenseToughness = section.getDouble("defense-toughness");

        if (section.contains("max-health"))
            maxHealth = section.getDouble("max-health");

        if (section.contains("sneak-speed"))
            sneakSpeed = section.getDouble("sneak-speed");

        if (section.contains("knockback-resistance"))
            kbResistance = section.getDouble("knockback-resistance");

        if (section.contains("knockback"))
            knockback = section.getDouble("knockback");

        if (section.contains("scale"))
            scale = section.getDouble("scale");

        if (section.contains("step-height"))
            stepHeight = section.getDouble("step-height");

        if (section.contains("gravity"))
            gravity = section.getDouble("gravity");

        if (section.contains("jump-strength"))
            jumpStrength = section.getDouble("jump-strength");

        if (section.contains("burn-time"))
            burnTime = section.getDouble("burn-time");

        if (section.contains("reach"))
            reach = section.getDouble("reach");

        if (section.contains("lore"))
            lore.addAll(section.getStringList("lore"));

        if (section.contains("flags"))
            for (String f : section.getStringList("flags")) {
                flags.add(ItemFlag.valueOf(f.toUpperCase()));
            }

        if (section.contains("enchantments")) {
            for (String enchant : Objects.requireNonNull(section.getConfigurationSection("enchantments")).getKeys(false)) {
                int level = section.getInt("enchantments." + enchant);
                enchants.put(GameUtil.getEnchantment(enchant), level);
            }
        }

        if (section.contains("unbreakable"))
            unbreakable = section.getBoolean("unbreakable");

        if (section.contains("durability"))
            durability = (short) section.getInt("durability");
    }

    public static ItemStack getCustomHead(String textureUrl) {
        return getCustomHead(textureUrl, "Player Head");
    }

    public static ItemStack getCustomHead(String textureUrl, String displayName) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        if (meta == null)
            return null;

        PlayerProfile profile = Bukkit.createPlayerProfile(UUID.randomUUID());

        PlayerTextures textures = profile.getTextures();
        try {
            URL url = URI.create(textureUrl).toURL();
            textures.setSkin(url);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid texture URL: " + textureUrl, e);
        }
        profile.setTextures(textures);

        meta.setDisplayName(displayName);
        meta.setOwnerProfile(profile);

        head.setItemMeta(meta);
        return head;
    }

    @SuppressWarnings("deprecated")
    public ItemStack getItem() {
        ItemStack item;
        item = new ItemStack(Objects.requireNonNullElse(material, Material.BARRIER));
        if (material == Material.PLAYER_HEAD && section.contains("head-url")) {
            String url = section.getString("head-url");
            if (!url.matches("https://textures\\.minecraft\\.net/texture/.+")) {
                url = "https://textures.minecraft.net/texture/" + url;
            }
            item = SkullCreator.itemFromUrl(url);
        }
        if (material == Material.PLAYER_HEAD && section.contains("head-base64")) {
            item = SkullCreator.itemFromBase64(section.getString("head-base64"));
        }

        item.setAmount(amount);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        if (meta instanceof Damageable damageable)
            damageable.setDamage(durability);

        meta.setUnbreakable(unbreakable);
        meta.setDisplayName(name);
        meta.setLore(lore);

        EquipmentSlotGroup group = item.getType().getEquipmentSlot().getGroup();

        if (damage != -1) {
            AttributeModifier modifier = new AttributeModifier(getKey("damage." + group), damage, AttributeModifier.Operation.ADD_NUMBER, item.getType().getEquipmentSlot().getGroup());
            meta.addAttributeModifier(Attribute.ATTACK_DAMAGE, modifier);
        }

        if (attackSpeed > 0) {
            AttributeModifier modifier = new AttributeModifier(getKey("attack-speed." + group), attackSpeed, AttributeModifier.Operation.ADD_NUMBER, item.getType().getEquipmentSlot().getGroup());
            meta.addAttributeModifier(Attribute.ATTACK_SPEED, modifier);
        }

        if (speed > 0) {
            AttributeModifier modifier = new AttributeModifier(getKey("speed." + group), speed, AttributeModifier.Operation.ADD_NUMBER, item.getType().getEquipmentSlot().getGroup());
            meta.addAttributeModifier(Attribute.MOVEMENT_SPEED, modifier);
        }

        if (defense > 0) {
            AttributeModifier modifier = new AttributeModifier(getKey("defense." + group), defense, AttributeModifier.Operation.ADD_NUMBER, item.getType().getEquipmentSlot().getGroup());
            meta.addAttributeModifier(Attribute.ARMOR, modifier);
        }

        if (defenseToughness > 0) {
            AttributeModifier modifier = new AttributeModifier(getKey("defense-toughness." + group), defenseToughness, AttributeModifier.Operation.ADD_NUMBER, item.getType().getEquipmentSlot().getGroup());
            meta.addAttributeModifier(Attribute.ARMOR_TOUGHNESS, modifier);
        }

        if (maxHealth > 0) {
            AttributeModifier modifier = new AttributeModifier(getKey("max-health." + group), maxHealth, AttributeModifier.Operation.ADD_NUMBER, item.getType().getEquipmentSlot().getGroup());
            meta.addAttributeModifier(Attribute.MAX_HEALTH, modifier);
        }

        if (sneakSpeed != -1) {
            AttributeModifier modifier = new AttributeModifier(getKey("sneak-speed." + group), sneakSpeed, AttributeModifier.Operation.ADD_NUMBER, item.getType().getEquipmentSlot().getGroup());
            meta.addAttributeModifier(Attribute.SNEAKING_SPEED, modifier);
        }

        if (kbResistance != -1) {
            AttributeModifier modifier = new AttributeModifier(getKey("knockback-resistance." + group), kbResistance, AttributeModifier.Operation.ADD_NUMBER, item.getType().getEquipmentSlot().getGroup());
            meta.addAttributeModifier(Attribute.KNOCKBACK_RESISTANCE, modifier);
        }

        if (knockback != -1) {
            AttributeModifier modifier = new AttributeModifier(getKey("knockback." + group), knockback, AttributeModifier.Operation.ADD_NUMBER, item.getType().getEquipmentSlot().getGroup());
            meta.addAttributeModifier(Attribute.ATTACK_KNOCKBACK, modifier);
        }

        if (scale != -1) {
            AttributeModifier modifier = new AttributeModifier(getKey("scale." + group), scale, AttributeModifier.Operation.ADD_NUMBER, item.getType().getEquipmentSlot().getGroup());
            meta.addAttributeModifier(Attribute.SCALE, modifier);
        }

        if (stepHeight != -1) {
            AttributeModifier modifier = new AttributeModifier(getKey("step-height." + group), stepHeight, AttributeModifier.Operation.ADD_NUMBER, item.getType().getEquipmentSlot().getGroup());
            meta.addAttributeModifier(Attribute.STEP_HEIGHT, modifier);
        }

        if (gravity != -1) {
            AttributeModifier modifier = new AttributeModifier(getKey("gravity." + group), gravity, AttributeModifier.Operation.ADD_NUMBER, item.getType().getEquipmentSlot().getGroup());
            meta.addAttributeModifier(Attribute.GRAVITY, modifier);
        }

        if (jumpStrength != -1) {
            AttributeModifier modifier = new AttributeModifier(getKey("jump-strength." + group), jumpStrength, AttributeModifier.Operation.ADD_NUMBER, item.getType().getEquipmentSlot().getGroup());
            meta.addAttributeModifier(Attribute.JUMP_STRENGTH, modifier);
        }

        if (burnTime != -1) {
            AttributeModifier modifier = new AttributeModifier(getKey("burn-time." + group), burnTime, AttributeModifier.Operation.ADD_NUMBER, item.getType().getEquipmentSlot().getGroup());
            meta.addAttributeModifier(Attribute.BURNING_TIME, modifier);
        }

        if (reach != -1) {
            AttributeModifier modifier = new AttributeModifier(getKey("reach." + group), reach, AttributeModifier.Operation.ADD_NUMBER, item.getType().getEquipmentSlot().getGroup());
            meta.addAttributeModifier(Attribute.ENTITY_INTERACTION_RANGE, modifier);
        }

        for (Map.Entry<Enchantment, Integer> entry : enchants.entrySet()) {
            Enchantment enchantment = entry.getKey();
            Integer level = entry.getValue();
            meta.addEnchant(enchantment, level, true);
        }

        for (ItemFlag flag : flags)
            meta.addItemFlags(flag);

        if (material == Material.PLAYER_HEAD && meta instanceof SkullMeta skullMeta) {
            if (section.contains("skull-owner")) {
                String ownerName = section.getString("skull-owner", "");
                @SuppressWarnings("deprecation")
                OfflinePlayer owner = Bukkit.getOfflinePlayer(ownerName);
                skullMeta.setOwningPlayer(owner);
            }
        }

        if (section.contains("color")) {
            if (material == Material.LEATHER_BOOTS || material == Material.LEATHER_CHESTPLATE || material == Material.LEATHER_HELMET || material == Material.LEATHER_LEGGINGS || material == Material.LEATHER_HORSE_ARMOR) {
                if (section.contains("color.r") && section.contains("color.g") && section.contains("color.b")) {
                    ((LeatherArmorMeta) meta).setColor(Color.fromBGR(section.getInt("color.b"), section.getInt("color.g"), section.getInt("color.r")));
                }
                if (section.contains("color.dec")) {
                    ((LeatherArmorMeta) meta).setColor(Color.fromRGB(section.getInt("color.dec")));
                }
            }
        }

        if (section.contains("trim") && meta instanceof ArmorMeta armorMeta) {
            armorMeta.setTrim(
                    new ArmorTrim(
                            ConfigUtils.getTrimMaterial(Objects.requireNonNull(Objects.requireNonNull(section.getString("trim.material")))),
                            ConfigUtils.getTrimPattern(Objects.requireNonNull(Objects.requireNonNull(section.getString("trim.pattern"))))
                    )
            );
        }

        if (section.contains("custom-model-data")) {
            meta.setCustomModelData(section.getInt("custom-model-data", 0));
        }

        item.setItemMeta(meta);
        return item;
    }

    private NamespacedKey getKey(String key) {
        return new NamespacedKey(Shotcave.instance, key);
    }

    public String getName() {
        return name;
    }

    public ItemBuilder setName(String name) {
        this.name = name;
        return this;
    }

    public Material getMaterial() {
        return material;
    }

    public ItemBuilder setMaterial(Material material) {
        this.material = material;
        return this;
    }

    public int getAmount() {
        return amount;
    }

    public short getDurability() {
        return durability;
    }

    public ItemBuilder setDurability(short dura) {
        this.durability = dura;
        return this;
    }

    public HashMap<Enchantment, Integer> getEnchants() {
        return enchants;
    }

    public ItemBuilder setEnchants(HashMap<Enchantment, Integer> enchants) {
        this.enchants = enchants;
        return this;
    }

    public List<ItemFlag> getFlags() {
        return flags;
    }

    public ItemBuilder setFlags(List<ItemFlag> flags) {
        this.flags = flags;
        return this;
    }

    public List<String> getLore() {
        return lore;
    }

    public ItemBuilder setLore(List<String> lore) {
        this.lore = lore;
        return this;
    }

    public double getAttackSpeed() {
        return attackSpeed;
    }

    public ItemBuilder setAttackSpeed(double attackSpeed) {
        this.attackSpeed = attackSpeed;
        return this;
    }

    public double getDamage() {
        return damage;
    }

    public ItemBuilder setDamage(double damage) {
        this.damage = damage;
        return this;
    }

    public double getSpeed() {
        return speed;
    }

    public ItemBuilder setSpeed(double speed) {
        this.speed = speed;
        return this;
    }

    public boolean isUnbreakable() {
        return unbreakable;
    }

    public ItemBuilder setUnbreakable(boolean unbreakable) {
        this.unbreakable = unbreakable;
        return this;
    }

    public ItemBuilder setQuantity(int quantity) {
        this.amount = quantity;
        return this;
    }

    public ItemBuilder setDefense(double defense) {
        this.defense = defense;
        return this;
    }

    public ItemBuilder setDefenseToughness(double defenseToughness) {
        this.defenseToughness = defenseToughness;
        return this;
    }

    public ItemBuilder setmaxHealth(double maxHealth) {
        this.maxHealth = maxHealth;
        return this;
    }

    public ItemBuilder setSneakSpeed(double sneakSpeed) {
        this.sneakSpeed = sneakSpeed;
        return this;
    }

    public ItemBuilder setKnockbackResistance(double kbResistance) {
        this.kbResistance = kbResistance;
        return this;
    }

    public ItemBuilder setKnockback(double knockback) {
        this.knockback = knockback;
        return this;
    }

    public ItemBuilder setScale(double scale) {
        this.scale = scale;
        return this;
    }

    public ItemBuilder setStepHeight(double stepHeight) {
        this.stepHeight = stepHeight;
        return this;
    }

    public ItemBuilder setGravity(double gravity) {
        this.gravity = gravity;
        return this;
    }

    public ItemBuilder setJumpStrength(double jumpStrength) {
        this.jumpStrength = jumpStrength;
        return this;
    }

    public ItemBuilder setBurnTime(double burnTime) {
        this.burnTime = burnTime;
        return this;
    }

    public ItemBuilder setReach(double reach) {
        this.reach = reach;
        return this;
    }
}
