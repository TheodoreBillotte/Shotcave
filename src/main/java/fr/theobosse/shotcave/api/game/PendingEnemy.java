package fr.theobosse.shotcave.api.game;

import fr.theobosse.shotcave.api.objects.entities.IMobConfig;
import org.bukkit.Location;

public record PendingEnemy(IMobConfig enemy, Location location) { }
