package fr.theobosse.shotcave.game;

import fr.theobosse.shotcave.api.game.IGameEquipment;
import fr.theobosse.shotcave.game.loot.LootTableContainer;
import fr.theobosse.shotcave.game.loot.LootTableManager;
import fr.theobosse.shotcave.object.weapon.WeaponSlot;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.HashMap;
import java.util.Map;

public class GameEquipment implements IGameEquipment {

    private final ItemStack helmet;
    private final ItemStack chestplate;
    private final ItemStack leggings;
    private final ItemStack boots;
    private final HashMap<Integer, ItemStack> inventory;
    private final GameStructure structure;

    public GameEquipment(GameStructure structure, ConfigurationSection section) {
        this.inventory = new HashMap<>();
        this.structure = structure;
        if (section == null) {
            this.helmet = null;
            this.chestplate = null;
            this.leggings = null;
            this.boots = null;
            return;
        }

        ConfigurationSection inventorySection = section.getConfigurationSection("helmet");
        if (inventorySection != null)
            this.helmet = LootTableManager.getItemFromLootEntry(inventorySection);
        else
            this.helmet = null;
        inventorySection = section.getConfigurationSection("chestplate");
        if (inventorySection != null)
            this.chestplate = LootTableManager.getItemFromLootEntry(inventorySection);
        else
            this.chestplate = null;
        inventorySection = section.getConfigurationSection("leggings");
        if (inventorySection != null)
            this.leggings = LootTableManager.getItemFromLootEntry(inventorySection);
        else
            this.leggings = null;
        inventorySection = section.getConfigurationSection("boots");
        if (inventorySection != null)
            this.boots = LootTableManager.getItemFromLootEntry(inventorySection);
        else
            this.boots = null;
        inventorySection = section.getConfigurationSection("inventory");
        if (inventorySection == null) return;
        for (String key : inventorySection.getKeys(false)) {
            ConfigurationSection itemSection = inventorySection.getConfigurationSection(key);
            assert itemSection != null;
            this.inventory.put(Integer.parseInt(key), LootTableManager.getItemFromLootEntry(itemSection));
        }
    }

    public void giveItems(Player player) {
        PlayerInventory inventory = player.getInventory();
        if (this.helmet != null) inventory.setHelmet(this.helmet);
        if (this.chestplate != null) inventory.setChestplate(this.chestplate);
        if (this.leggings != null) inventory.setLeggings(this.leggings);
        if (this.boots != null) inventory.setBoots(this.boots);
        for (int i = 0; i < structure.getMaxWeapons(); i++)
            inventory.setItem(i, WeaponSlot.getItem(i));
        for (Map.Entry<Integer, ItemStack> entry : this.inventory.entrySet())
            inventory.setItem(entry.getKey(), entry.getValue());
    }
}
