package fr.theobosse.shotcave.api.game;

import fr.theobosse.shotcave.loot.LootTableManager;
import org.bukkit.Location;

public record PendingShopDisplay(Location location, LootTableManager lootTable, int price) { }
