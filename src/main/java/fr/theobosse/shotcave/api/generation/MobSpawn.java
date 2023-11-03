package fr.theobosse.shotcave.api.generation;


import fr.theobosse.shotcave.api.objects.entities.IMobConfig;

public record MobSpawn(IMobConfig enemy, int chance) {
}
