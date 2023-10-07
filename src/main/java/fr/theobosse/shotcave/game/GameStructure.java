package fr.theobosse.shotcave.game;

import fr.theobosse.shotcave.generation.Level;
import fr.theobosse.shotcave.loot.LootTableManager;
import fr.theobosse.shotcave.objects.weapons.WeaponSlot;
import fr.theobosse.shotcave.tools.ConfigUtils;
import fr.theobosse.shotcave.tools.Configs;
import fr.theobosse.shotcave.tools.DebugUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class GameStructure {

    private static final HashMap<String, GameStructure> structures = new HashMap<>();
    private final ArrayList<Level> levels;
    private final boolean canRegen;
    private final boolean friendlyFire;
    private final GameDifficulty difficulty;
    private final GameEquipment equipments;
    private final String name;
    @NotNull
    private final World world;
    private final Location lobby;
    private final int dungeonSize;
    private final double endKillPercentage;
    private final int dungeonHeight;
    private final int mobSpawnProtection;
    private final int maxWeapons;

    public GameStructure(ConfigurationSection section) {
        this.name = section.getName();
        this.levels = new ArrayList<>();
        this.canRegen = section.getBoolean("regeneration", false);
        this.friendlyFire = section.getBoolean("friendly-fire", false);
        this.dungeonSize = section.getInt("dungeon-size", 200);
        this.endKillPercentage = section.getDouble("end-kill-percentage", 95);
        this.dungeonHeight = section.getInt("dungeon-height", 120);
        this.mobSpawnProtection = section.getInt("mob-spawn-protection", 2);
        this.maxWeapons = section.getInt("max-weapons", 3);

        this.difficulty = new GameDifficulty(section.getConfigurationSection("difficulty"));
        this.equipments = new GameEquipment(this, section.getConfigurationSection("equipment"));

        String worldName = section.getString("world");
        World levelWorld;
        if (worldName == null)
            levelWorld = Bukkit.getWorlds().get(0);
        else
            levelWorld = Bukkit.getWorld(worldName);

        if (levelWorld == null) {
            DebugUtil.warning("GameStructure.<init>: cannot find world '" + worldName + "'");
            levelWorld = Bukkit.getWorlds().get(0);
        }
        this.world = levelWorld;
        this.lobby = ConfigUtils.getLocation(section.getConfigurationSection("lobby"));

        for (String levelName : section.getStringList("levels"))
            levels.add(Level.getLevel(levelName));
    }

    public static void load() {
        YamlConfiguration gameConfig = Configs.getConfig("games");
        if (gameConfig == null) {
            DebugUtil.warning("GameStructure.load: Unable to load game config");
            return;
        }
        structures.clear();
        for (String game : gameConfig.getKeys(false)) {
            ConfigurationSection gameSection = gameConfig.getConfigurationSection(game);
            if (gameSection == null) continue;
            addStructure(new GameStructure(gameSection));
        }
    }

    public static void addStructure(GameStructure structure) {
        structures.put(structure.name, structure);
    }

    public static GameStructure getStructure(String name) {
        return structures.get(name);
    }

    public ArrayList<Level> getLevels() {
        return levels;
    }

    public GameDifficulty getDifficulty() {
        return difficulty;
    }

    public GameEquipment getEquipments() {
        return equipments;
    }

    public String getName() {
        return name;
    }

    public boolean canRegen() {
        return canRegen;
    }

    public @NotNull World getWorld() {
        return world;
    }

    public Location getLobby() {
        return lobby;
    }

    public int getDungeonSize() {
        return dungeonSize;
    }

    public double getEndKillPercentage() {
        return endKillPercentage;
    }

    public boolean isFriendlyFire() {
        return friendlyFire;
    }

    public int getDungeonHeight() {
        return dungeonHeight;
    }

    public int getMobSpawnProtection() {
        return mobSpawnProtection;
    }

    public int getMaxWeapons() {
        return maxWeapons;
    }

    public static class GameDifficulty {
        private final double healthMultiplier;
        private final double damageMultiplier;
        private final double speedMultiplier;

        public GameDifficulty(ConfigurationSection section) {
            if (section == null) {
                this.healthMultiplier = 1.0;
                this.damageMultiplier = 1.0;
                this.speedMultiplier = 1.0;
                return;
            }
            this.healthMultiplier = section.getDouble("health-multiplier", 0.0);
            this.damageMultiplier = section.getDouble("damage-multiplier", 0.0);
            this.speedMultiplier = section.getDouble("speed-multiplier", 0.0);
        }

        public double getDamageMultiplier() {
            return damageMultiplier;
        }

        public double getHealthMultiplier() {
            return healthMultiplier;
        }

        public double getSpeedMultiplier() {
            return speedMultiplier;
        }
    }

    public static class GameEquipment {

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

}
