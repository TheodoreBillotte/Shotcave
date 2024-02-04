package fr.bytebroth.shotcave.tool;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;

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
    private short dura;
    private double damage;
    private double attackSpeed;
    private double speed;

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
        dura = 0;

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

        if (section.contains("lore"))
            lore.addAll(section.getStringList("lore"));

        if (section.contains("flags"))
            for (String f : section.getStringList("flags")) {
                flags.add(ItemFlag.valueOf(f.toUpperCase()));
            }

        if (section.contains("enchantments")) {
            for (String enchant : Objects.requireNonNull(section.getConfigurationSection("enchantments")).getKeys(false)) {
                int level = section.getInt("enchantments." + enchant);
                enchants.put(Enchantment.getByName(enchant), level);
            }
        }

        if (section.contains("unbreakable"))
            unbreakable = section.getBoolean("unbreakable");

        if (section.contains("durability"))
            dura = (short) section.getInt("durability");
    }

    public static ItemStack getCustomHead(String skullOwnerData) {
        return getCustomHead(skullOwnerData, "Player Head");
    }

    public static ItemStack getCustomHead(String skullOwnerData, String name) {//}, List<String> lore) {
        // https://www.spigotmc.org/threads/custom-player-heads.553341/
//        if (lore == null)
//            lore = new ArrayList<>();
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        head = Bukkit.getUnsafe().modifyItemStack(head, "{display:{Name:\"{\\\"text\\\":\\\"" + name + "\\\"}\"},SkullOwner:{" + skullOwnerData + "}");
        ItemMeta meta = head.getItemMeta();
        if (meta == null)
            return null;
        meta.setDisplayName(name);
//        meta.setLore(lore);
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

        item.setDurability(dura);
        item.setAmount(amount);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setUnbreakable(unbreakable);
        meta.setDisplayName(name);
        meta.setLore(lore);

        if (damage != -1) {
            AttributeModifier modifier = new AttributeModifier(UUID.randomUUID(), "Damage", damage, AttributeModifier.Operation.ADD_NUMBER);
            meta.addAttributeModifier(Attribute.GENERIC_ATTACK_DAMAGE, modifier);
        }

        if (attackSpeed > 0) {
            AttributeModifier modifier = new AttributeModifier(UUID.randomUUID(), "Attack Speed", attackSpeed, AttributeModifier.Operation.ADD_NUMBER);
            meta.addAttributeModifier(Attribute.GENERIC_ATTACK_SPEED, modifier);
        }

        if (speed > 0) {
            AttributeModifier modifier = new AttributeModifier(UUID.randomUUID(), "Speed", speed, AttributeModifier.Operation.ADD_NUMBER, item.getType().getEquipmentSlot());
            meta.addAttributeModifier(Attribute.GENERIC_MOVEMENT_SPEED, modifier);
        }

        if (defense > 0) {
            AttributeModifier modifier = new AttributeModifier(UUID.randomUUID(), "Defense", defense, AttributeModifier.Operation.ADD_NUMBER, item.getType().getEquipmentSlot());
            meta.addAttributeModifier(Attribute.GENERIC_ARMOR, modifier);
        }

        if (defenseToughness > 0) {
            AttributeModifier modifier = new AttributeModifier(UUID.randomUUID(), "Defense Toughness", defenseToughness, AttributeModifier.Operation.ADD_NUMBER, item.getType().getEquipmentSlot());
            meta.addAttributeModifier(Attribute.GENERIC_ARMOR_TOUGHNESS, modifier);
        }

        if (maxHealth > 0) {
            AttributeModifier modifier = new AttributeModifier(UUID.randomUUID(), "Max Health", maxHealth, AttributeModifier.Operation.ADD_NUMBER, item.getType().getEquipmentSlot());
            meta.addAttributeModifier(Attribute.GENERIC_MAX_HEALTH, modifier);
        }

        for (Map.Entry<Enchantment, Integer> entry : enchants.entrySet()) {
            Enchantment enchantment = entry.getKey();
            Integer level = entry.getValue();
            meta.addEnchant(enchantment, level, true);
        }

        for (ItemFlag flag : flags)
            meta.addItemFlags(flag);

        if (material == Material.PLAYER_HEAD && meta instanceof SkullMeta) {
            if (section.contains("skull-owner")) {
                ((SkullMeta) meta).setOwner(section.getString("skull-owner"));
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
        return dura;
    }

    public ItemBuilder setDurability(short dura) {
        this.dura = dura;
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
}
