package fr.theobosse.shotcave.objects.enemies.zombie;

import fr.theobosse.shotcave.game.Game;
import fr.theobosse.shotcave.manager.GameManager;
import fr.theobosse.shotcave.objects.DamageReason;
import fr.theobosse.shotcave.objects.enemies.Enemy;
import fr.theobosse.shotcave.tools.DataManager;
import fr.theobosse.shotcave.tools.DebugUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Random;

public class MushroomGuy extends Enemy {
    private final String enemyToSpawnId = "MushroomSpore";
    private final double SPORE_SPAWN_CHANCE = 0.5;
    private final Random random;

    public MushroomGuy(ConfigurationSection config) {
        super(config);

        this.random = new Random();
    }

    @Override
    public void onDamage(@NotNull Damageable victim, @Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation, boolean isBonusDamage) {
        super.onDamage(victim, attacker, amount, reason, damageLocation, isBonusDamage);

        if (this.random.nextDouble() <= SPORE_SPAWN_CHANCE) {
            DataManager data = new DataManager(victim);
            Enemy sporeEnemy = Enemy.getEnemy(enemyToSpawnId);

            if (sporeEnemy == null) {
                DebugUtil.warning("MushroomGuy.run: enemy to spawn cannot be found");
                return;
            }

            Game game = data.containsString("game") ? GameManager.getGame(data.getString("game")) : null;
            boolean isImportant = data.containsString("important") && data.getBoolean("important");

            sporeEnemy.spawn(victim.getLocation(), game, false, null, isImportant);
        }
    }
}
