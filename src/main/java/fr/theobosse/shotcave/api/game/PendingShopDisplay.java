package fr.theobosse.shotcave.api.game;

import fr.theobosse.shotcave.api.loots.ILootTableManager;
import org.bukkit.Location;

public record PendingShopDisplay(Location location, ILootTableManager lootTable, int price) { }
