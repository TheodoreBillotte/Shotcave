package fr.theobosse.shotcave.object.entity.module.custom;

import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

public class GameEntityEquipment {

    private ItemStack helmet = null;
    private ItemStack chestplate = null;
    private ItemStack leggings = null;
    private ItemStack boots = null;
    private ItemStack mainHand = null;
    private ItemStack offHand = null;

    @Nullable
    public ItemStack getHelmet() {
        return helmet;
    }

    @Nullable
    public ItemStack getChestplate() {
        return chestplate;
    }

    @Nullable
    public ItemStack getLeggings() {
        return leggings;
    }

    @Nullable
    public ItemStack getBoots() {
        return boots;
    }

    @Nullable
    public ItemStack getMainHand() {
        return mainHand;
    }

    @Nullable
    public ItemStack getOffHand() {
        return offHand;
    }

    public void setHelmet(ItemStack helmet) {
        this.helmet = helmet;
    }

    public void setChestplate(ItemStack chestplate) {
        this.chestplate = chestplate;
    }

    public void setLeggings(ItemStack leggings) {
        this.leggings = leggings;
    }

    public void setBoots(ItemStack boots) {
        this.boots = boots;
    }

    public void setMainHand(ItemStack mainHand) {
        this.mainHand = mainHand;
    }

    public void setOffHand(ItemStack offHand) {
        this.offHand = offHand;
    }

    public void setItem(ItemStack item, EquipmentSlot slot) {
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

    public void equip(LivingEntity entity) {
        EntityEquipment equipment = entity.getEquipment();
        if (equipment == null)
            return;

        if (helmet != null)
            equipment.setHelmet(helmet);
        if (chestplate != null)
            equipment.setChestplate(chestplate);
        if (leggings != null)
            equipment.setLeggings(leggings);
        if (boots != null)
            equipment.setBoots(boots);
        if (mainHand != null)
            equipment.setItemInMainHand(mainHand);
        if (offHand != null)
            equipment.setItemInOffHand(offHand);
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
