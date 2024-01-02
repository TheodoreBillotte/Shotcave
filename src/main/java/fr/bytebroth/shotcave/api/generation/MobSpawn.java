package fr.bytebroth.shotcave.api.generation;


import fr.bytebroth.shotcave.api.object.entity.IMobConfig;

public record MobSpawn(IMobConfig enemy, int chance) {
}
