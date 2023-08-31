package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.manager.GameManager;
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

import java.util.UUID;

public class MushroomGuy extends Enemy {
    private int SPAWN_TIMER = 10;
    private String enemyToSpawnId = "MushroomSpore";

    public MushroomGuy(ConfigurationSection config) {
        super(config);
    }

    @Override
    public Entity spawn(Location loc, Game game, boolean isBoss, LivingEntity summoner) {
        Entity entity = super.spawn(loc, game, isBoss, summoner);
        return entity;
    }

    @Override
    public void onDamage(@NotNull Damageable hitEntity, @Nullable Entity damager, double amount, DamageReason reason) {
        super.onDamage(hitEntity, damager, amount, reason);

        DataManager data = new DataManager(hitEntity);
        Enemy sporeEnemy = Enemy.getEnemy(enemyToSpawnId);

        if (sporeEnemy == null) {
            DebugUtil.warning("MushroomGuy.run: enemy to spawn cannot be found");
            return;
        }

        Game game = data.containsString("game") ? GameManager.getGame(data.getString("game")) : null;
        boolean isImportant = data.containsString("important") && data.getBoolean("important");

        Entity newSpore = sporeEnemy.spawn(hitEntity.getLocation(), game, false, null, isImportant);
    }
}
