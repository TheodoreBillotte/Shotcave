package fr.theobosse.shotcave.api.generation;


import fr.theobosse.shotcave.objects.enemies.Enemy;

public record MobSpawn(Enemy enemy, int chance) {
}
