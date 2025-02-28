package fr.ninesliced.shotcave.api.generation;


import fr.ninesliced.shotcave.api.object.entity.IMobConfig;

public record MobSpawn(IMobConfig enemy, int chance) {
}
