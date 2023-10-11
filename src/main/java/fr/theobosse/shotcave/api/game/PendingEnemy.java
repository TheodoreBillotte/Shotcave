package fr.theobosse.shotcave.api.game;

import fr.theobosse.shotcave.objects.enemies.Enemy;
import org.bukkit.Location;

public record PendingEnemy(Enemy enemy, Location location) { }
