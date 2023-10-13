package fr.theobosse.shotcave.events;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.manager.GameManager;
import fr.theobosse.shotcave.api.objects.DamageReason;
import fr.theobosse.shotcave.objects.enemies.Enemy;
import fr.theobosse.shotcave.objects.lootcrates.LootCrate;
import fr.theobosse.shotcave.tools.DataManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.util.Vector;

import java.util.Objects;
import java.util.UUID;


public class ProjectileLandingEvent implements Listener {


    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {

        Projectile projectileEntity = event.getEntity();

        Location location = projectileEntity.getLocation();
        LivingEntity shooter = null;
        if (projectileEntity.getShooter() instanceof LivingEntity entity)
            shooter = entity;

        if (event.getHitBlock() != null) {
            location = event.getHitBlock().getLocation()
                    .add(Objects.requireNonNull(event.getHitBlockFace()).getDirection())
                    .add(new Vector(.5, 0, .5));
            Block block = event.getHitBlock();
            if (block.getState() instanceof TileState tile) {
                LootCrate lootCrate = LootCrate.getLootCrate(tile);
                if (lootCrate != null)
                    lootCrate.open(block, shooter);
            }
        }

        DataManager projData = new DataManager(projectileEntity);

        if (!projData.containsString("type")) return;
        if (!projData.getString("type").equals("projectile")) return;

        if (projData.containsDouble("damage")) {
            double damage = projData.getDouble("damage");
            Entity hitEntity = event.getHitEntity();
            Entity attacker = Bukkit.getEntity(UUID.fromString(projData.getString("shooter-id")));

            if (hitEntity instanceof Damageable damageable && Enemy.isDamageInteractionLegal(attacker, hitEntity, location)) {
                Enemy hitEnemy = Enemy.getEnemy(hitEntity);
                if (Enemy.isMean(hitEntity) && hitEnemy != null) {
                    hitEnemy.damage(hitEntity, attacker, damage, DamageReason.PROJECTILE, location);
                } else {
                    damageable.damage(damage);
                }
            }
        }

        if (!projData.containsString("summon-mob")) return;

        Enemy enemy = Enemy.getEnemy(projData.getString("summon-mob"));
        Player player = Bukkit.getPlayer(UUID.fromString(projData.getString("shooter-id")));

        if (player == null) return;
        if (enemy == null) return;

        IGame game = GameManager.getGame(player);
        Entity ally = enemy.spawn(location, game, player);

        if (ally instanceof Tameable tameable) {
            tameable.setOwner(player);
        }

        projectileEntity.remove();

    }
}
