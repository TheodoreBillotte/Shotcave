package fr.theobosse.shotcave.ui;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class GameMenu {
    private final Inventory inventory;

    public GameMenu(Player player, int numberLines) {
        this.inventory = Bukkit.createInventory(player, numberLines * 9);
    }

    public Inventory getInventory() {
        return inventory;
    }
}
