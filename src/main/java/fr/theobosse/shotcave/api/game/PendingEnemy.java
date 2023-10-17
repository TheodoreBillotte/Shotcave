package fr.theobosse.shotcave.api.game;

import fr.theobosse.shotcave.configs.MobConfig;
import org.bukkit.Location;

public record PendingEnemy(MobConfig enemy, Location location) { }
