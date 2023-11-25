package fr.theobosse.shotcave.api.game;

import fr.theobosse.shotcave.api.object.entity.IMobConfig;
import org.bukkit.Location;

public record PendingEnemy(IMobConfig enemy, Location location) { }
