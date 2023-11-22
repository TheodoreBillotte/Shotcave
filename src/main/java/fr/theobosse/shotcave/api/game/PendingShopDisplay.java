package fr.theobosse.shotcave.api.game;

import fr.theobosse.shotcave.api.loots.ILootTableContainer;
import org.bukkit.Location;

public record PendingShopDisplay(Location location, ILootTableContainer lootTable, int price) { }
