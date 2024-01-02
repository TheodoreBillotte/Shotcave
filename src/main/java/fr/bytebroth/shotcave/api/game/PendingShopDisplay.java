package fr.bytebroth.shotcave.api.game;

import fr.bytebroth.shotcave.api.loots.ILootTableContainer;
import org.bukkit.Location;

public record PendingShopDisplay(Location location, ILootTableContainer lootTable, int price) { }
