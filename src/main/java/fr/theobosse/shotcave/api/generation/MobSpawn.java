package fr.theobosse.shotcave.api.generation;


import fr.theobosse.shotcave.api.object.entity.IMobConfig;

public record MobSpawn(IMobConfig enemy, int chance) {
}
