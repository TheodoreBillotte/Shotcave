package fr.ninesliced.shotcave.api.game;

import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import org.bukkit.Location;

public record PendingEnemy(IMobConfig enemy, Location location) { }
