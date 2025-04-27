package fr.ninesliced.shotcave.event;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletHitEvent;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import fr.ninesliced.shotcave.api.object.weapons.IBullet;
import fr.ninesliced.shotcave.api.object.weapons.IWeapon;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.manager.BulletManager;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.manager.MobConfigManager;
import fr.ninesliced.shotcave.tool.DataContainer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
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
        IBullet bullet = BulletManager.getInstance().getBullet(projectileEntity.getUniqueId());

        if (bullet == null)
            return;

        GameBulletHitEvent hitEvent;
        Location location = projectileEntity.getLocation();
        LivingEntity shooter = null;
        if (projectileEntity.getShooter() instanceof LivingEntity entity)
            shooter = entity;
        IGameEntity shooterGameEnt = GameManager.getInstance().getGameEntity(shooter);
        if (shooterGameEnt == null)
            return;

        if (event.getHitBlock() != null) {
            location = event.getHitBlock().getLocation()
                    .add(Objects.requireNonNull(event.getHitBlockFace()).getDirection())
                    .add(new Vector(.5, 0, .5));
            Block block = event.getHitBlock();
            IGame game = shooterGameEnt.getGame();
            ILootCrate lootCrate = game.getLootCrate(block);
            if (lootCrate != null) {
                lootCrate.open(shooterGameEnt);
            }

            hitEvent = new GameBulletHitEvent(bullet, null, block);
            Bukkit.getPluginManager().callEvent(hitEvent);
        }

        DataContainer projData = new DataContainer(projectileEntity);

        // Sanity checks
        if (!projData.getString("type", "").equals("projectile")) return;

        if (projData.containsDouble("damage")) {
            double damage = projData.getDouble("damage");
            Entity hitEntity = event.getHitEntity();
            IGameEntity hitGameEnt = GameManager.getInstance().getGameEntity(hitEntity);

            if (hitGameEnt == null)
                return;

            hitEvent = new GameBulletHitEvent(bullet, hitGameEnt, null);
            Bukkit.getPluginManager().callEvent(hitEvent);

            if (hitGameEnt instanceof IGameLivingEntity hitLivingGameEnt) {
                if (hitLivingGameEnt.isDamageInteractionLegal(shooterGameEnt, location)) {
                    hitLivingGameEnt.damage(shooterGameEnt, damage, DamageReason.PROJECTILE, location);

                    IWeaponObject sourceWeapon = bullet.getWeapon();
                    if (sourceWeapon != null)
                        sourceWeapon.onHit(shooterGameEnt, hitLivingGameEnt, location);
                }
            }
        }

        if (!projData.containsString("summon-mob"))
            return;

        IMobConfig enemy = MobConfigManager.getInstance().getMobConfig(projData.getString("summon-mob"));
        Player player = shooter instanceof Player ? (Player) shooter : null;

        if (player == null || enemy == null)
            return;

        IGameConfigurableEntity ally = enemy.spawn(location, shooterGameEnt.getGame(), shooterGameEnt);

        if (ally != null && ally.getEntity() instanceof Tameable tameable)
            tameable.setOwner(player);
        projectileEntity.remove();
    }
}
