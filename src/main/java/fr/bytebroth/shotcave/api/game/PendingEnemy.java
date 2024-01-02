package fr.bytebroth.shotcave.api.game;

import fr.bytebroth.shotcave.api.object.entity.IMobConfig;
import org.bukkit.Location;

public record PendingEnemy(IMobConfig enemy, Location location) { }
