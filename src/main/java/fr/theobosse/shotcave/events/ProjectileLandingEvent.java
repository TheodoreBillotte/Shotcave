package fr.theobosse.shotcave.events;

import fr.theobosse.shotcave.api.entities.IGameEntity;
import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.manager.DataContainer;
import fr.theobosse.shotcave.api.manager.EntityManager;
import fr.theobosse.shotcave.api.manager.MobConfigManager;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.objects.entities.GameLivingEntity;
import fr.theobosse.shotcave.objects.lootcrates.LootCrate;
import fr.theobosse.shotcave.tools.GameManager;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.util.Vector;

import java.util.Objects;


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

        DataContainer projData = new DataContainer(projectileEntity);

        if (!projData.containsString("type")) return;
        if (!projData.getString("type").equals("projectile")) return;

        if (projData.containsDouble("damage")) {
            double damage = projData.getDouble("damage");
            Entity hitEntity = event.getHitEntity();
            IGameEntity hitEnemy = EntityManager.getGameEntity(hitEntity);
            if (hitEnemy instanceof GameLivingEntity livingEnemy) {
                if (hitEntity instanceof Damageable damageable && livingEnemy.isDamageInteractionLegal(shooter, location)) {
                    if (livingEnemy.isEnemy()) {
                        livingEnemy.damage(shooter, damage, DamageReason.PROJECTILE, location);
                    } else {
                        damageable.damage(damage);
                    }
                }
            }
        }

        if (!projData.containsString("summon-mob")) return;

        MobConfig enemy = MobConfigManager.getConfigEntity(projData.getString("summon-mob"));
        Player player = shooter instanceof Player ? (Player) shooter : null;

        if (player == null) return;
        if (enemy == null) return;

        IGame game = GameManager.getGame(player);
        IGameEntity ally = enemy.spawn(location, game, player);

        if (ally != null && ally.getEntity() instanceof Tameable tameable) {
            tameable.setOwner(player);
        }

        projectileEntity.remove();
    }
}
