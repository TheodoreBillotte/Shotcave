package fr.theobosse.shotcave.objects.entities.zombie;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.manager.GameManager;
import fr.theobosse.shotcave.api.objects.DamageReason;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.tools.DataManager;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Random;

public class MushroomGuy extends MobConfig {
    private final String enemyToSpawnId = "MushroomSpore";
    private final double SPORE_SPAWN_CHANCE = 0.5;
    private final Random random;

    public MushroomGuy(ConfigurationSection config) {
        super(config);

        this.random = new Random();
    }

    @Override
    public void damage(@NotNull Damageable victim, @Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation, boolean isBonusDamage) {
        super.damage(victim, attacker, amount, reason, damageLocation, isBonusDamage);

        if (this.random.nextDouble() <= SPORE_SPAWN_CHANCE) {
            DataManager data = new DataManager(victim);
            MobConfig sporeEnemy = MobConfig.getConfigEntity(enemyToSpawnId);

            if (sporeEnemy == null) {
                LoggerUtil.warning("MushroomGuy.run: enemy to spawn cannot be found");
                return;
            }

            IGame game = data.containsString("game") ? GameManager.getGame(data.getString("game")) : null;
            boolean isImportant = data.containsString("important") && data.getBoolean("important");

            sporeEnemy.spawn(victim.getLocation(), game, false, null, isImportant);
        }
    }
}
