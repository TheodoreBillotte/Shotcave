package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.DamageReason;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Random;
import java.util.UUID;

public class MushroomGuy extends Enemy {
    private int SPAWN_TIMER = 10;
    private String enemyToSpawnId = "MushroomSpore";
    private double SPORE_SPAWN_CHANCE = 0.5;
    private Random random;

    public MushroomGuy(ConfigurationSection config) {
        super(config);

        this.random = new Random();
    }

//    @Override
//    public Entity spawn(Location loc, Game game, boolean isBoss, LivingEntity summoner) {
//        Entity entity = super.spawn(loc, game, isBoss, summoner);
//
//        DataManager data = new DataManager(entity);
//
//        return entity;
//    }

    @Override
    public void onDamage(@NotNull Damageable victim, @Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation) {
        super.onDamage(victim, attacker, amount, reason, damageLocation);

        if (this.random.nextDouble() <= SPORE_SPAWN_CHANCE) {
            DataManager data = new DataManager(victim);
            Enemy sporeEnemy = Enemy.getEnemy(enemyToSpawnId);

            if (sporeEnemy == null) {
                DebugUtil.warning("MushroomGuy.run: enemy to spawn cannot be found");
                return;
            }

            Entity newSpore = sporeEnemy.spawn(victim.getLocation());
        }
    }
}
