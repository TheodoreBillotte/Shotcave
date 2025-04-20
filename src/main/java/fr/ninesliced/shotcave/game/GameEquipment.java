package fr.ninesliced.shotcave.game;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.game.IGameEquipment;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.game.loot.LootTableManager;
import fr.ninesliced.shotcave.object.weapon.WeaponSlot;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.PlayerInventory;

import java.util.HashMap;
import java.util.Map;

public class GameEquipment implements IGameEquipment {

    private final ConfigurationSection helmet;
    private final ConfigurationSection chestplate;
    private final ConfigurationSection leggings;
    private final ConfigurationSection boots;
    private final HashMap<Integer, ConfigurationSection> inventory;

    public GameEquipment(ConfigurationSection section) {
        this.inventory = new HashMap<>();
        if (section == null) {
            this.helmet = null;
            this.chestplate = null;
            this.leggings = null;
            this.boots = null;
            return;
        }

        this.helmet = section.getConfigurationSection("helmet");
        this.chestplate = section.getConfigurationSection("chestplate");
        this.leggings = section.getConfigurationSection("leggings");
        this.boots = section.getConfigurationSection("boots");

        ConfigurationSection inventorySection = section.getConfigurationSection("inventory");
        if (inventorySection == null)
            return;

        for (String key : inventorySection.getKeys(false)) {
            this.inventory.put(Integer.parseInt(key), inventorySection.getConfigurationSection(key));
        }
    }

    public void giveItems(IGamePlayer player) {
        PlayerInventory inventory = player.getPlayer().getInventory();
        IGame game = player.getGame();

        if (this.helmet != null)
            inventory.setHelmet(LootTableManager.getItemFromLootEntry(game, this.helmet));
        if (this.chestplate != null)
            inventory.setChestplate(LootTableManager.getItemFromLootEntry(game, this.chestplate));
        if (this.leggings != null)
            inventory.setLeggings(LootTableManager.getItemFromLootEntry(game, this.leggings));
        if (this.boots != null)
            inventory.setBoots(LootTableManager.getItemFromLootEntry(game, this.boots));

        for (int i = 0; i < game.getStructure().getMaxWeapons(); i++)
            inventory.setItem(i, WeaponSlot.getItem(i));

        for (Map.Entry<Integer, ConfigurationSection> entry : this.inventory.entrySet())
            inventory.setItem(entry.getKey(), LootTableManager.getItemFromLootEntry(game, entry.getValue()));
    }
}
