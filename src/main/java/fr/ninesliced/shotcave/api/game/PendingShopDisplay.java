package fr.ninesliced.shotcave.api.game;

import fr.ninesliced.shotcave.api.loots.ILootTableContainer;
import org.bukkit.Location;

public record PendingShopDisplay(Location location, ILootTableContainer lootTable, int price) { }
