package fr.ninesliced.shotcave.object.module.tools;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.game.loot.LootTableManager;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

public class GameEntityEquipment {

    private ConfigurationSection helmet = null;
    private ConfigurationSection chestplate = null;
    private ConfigurationSection leggings = null;
    private ConfigurationSection boots = null;
    private ConfigurationSection mainHand = null;
    private ConfigurationSection offHand = null;

    @Nullable
    public ItemStack getHelmet(IGame game) {
        return LootTableManager.getItemFromLootEntry(game, helmet);
    }

    @Nullable
    public ItemStack getChestplate(IGame game) {
        return LootTableManager.getItemFromLootEntry(game, chestplate);
    }

    @Nullable
    public ItemStack getLeggings(IGame game) {
        return LootTableManager.getItemFromLootEntry(game, leggings);
    }

    @Nullable
    public ItemStack getBoots(IGame game) {
        return LootTableManager.getItemFromLootEntry(game, boots);
    }

    @Nullable
    public ItemStack getMainHand(IGame game) {
        return LootTableManager.getItemFromLootEntry(game, mainHand);
    }

    @Nullable
    public ItemStack getOffHand(IGame game) {
        return LootTableManager.getItemFromLootEntry(game, offHand);
    }

    public void setHelmet(ConfigurationSection helmet) {
        this.helmet = helmet;
    }

    public void setChestplate(ConfigurationSection chestplate) {
        this.chestplate = chestplate;
    }

    public void setLeggings(ConfigurationSection leggings) {
        this.leggings = leggings;
    }

    public void setBoots(ConfigurationSection boots) {
        this.boots = boots;
    }

    public void setMainHand(ConfigurationSection mainHand) {
        this.mainHand = mainHand;
    }

    public void setOffHand(ConfigurationSection offHand) {
        this.offHand = offHand;
    }

    public void setItem(ConfigurationSection item, EquipmentSlot slot) {
        switch (slot) {
            case HEAD:
                setHelmet(item);
                break;
            case CHEST:
                setChestplate(item);
                break;
            case LEGS:
                setLeggings(item);
                break;
            case FEET:
                setBoots(item);
                break;
            case HAND:
                setMainHand(item);
                break;
            case OFF_HAND:
                setOffHand(item);
                break;
        }
    }

    public void equip(IGameLivingEntity entity) {
        EntityEquipment equipment = entity.getLivingEntity().getEquipment();
        if (equipment == null)
            return;

        IGame game = entity.getGame();

        if (helmet != null)
            equipment.setHelmet(LootTableManager.getItemFromLootEntry(game, helmet));
        if (chestplate != null)
            equipment.setChestplate(LootTableManager.getItemFromLootEntry(game, chestplate));
        if (leggings != null)
            equipment.setLeggings(LootTableManager.getItemFromLootEntry(game, leggings));
        if (boots != null)
            equipment.setBoots(LootTableManager.getItemFromLootEntry(game, boots));
        if (mainHand != null)
            equipment.setItemInMainHand(LootTableManager.getItemFromLootEntry(game, mainHand));
        if (offHand != null)
            equipment.setItemInOffHand(LootTableManager.getItemFromLootEntry(game, offHand));
    }

    public void clear() {
        helmet = null;
        chestplate = null;
        leggings = null;
        boots = null;
        mainHand = null;
        offHand = null;
    }
}
