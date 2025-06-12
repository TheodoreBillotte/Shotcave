package fr.ninesliced.shotcave.listener;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletHitEvent;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.event.lootcrate.GameLootCrateDamagedEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import fr.ninesliced.shotcave.api.object.weapons.IBullet;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.manager.BulletManager;
import fr.ninesliced.shotcave.manager.GameManager;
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


public class ProjectileLandingListener implements Listener {

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectileEntity = event.getEntity();
        DataContainer projData = new DataContainer(projectileEntity);

        // Only shulkers or entity that shoot projectiles can contains damage
        // Use another logic because shulkers don't use bullets, because they are not weapons
        if (projData.containsDouble("damage")) {
            LivingEntity shooter = null;
            if (projectileEntity.getShooter() instanceof LivingEntity entity)
                shooter = entity;
            IGameEntity shooterGameEnt = GameManager.getInstance().getGameEntity(shooter);
            if (shooterGameEnt == null)
                return;

            Entity hitEntity = event.getHitEntity();
            Location location = projectileEntity.getLocation();
            IGameEntity hitGameEnt = GameManager.getInstance().getGameEntity(hitEntity);
            if (!(hitGameEnt instanceof IGameLivingEntity hitLivingGameEnt)
                    || !hitLivingGameEnt.isDamageInteractionLegal(shooterGameEnt, location))
                return;

            double damage = projData.getDouble("damage");

            hitLivingGameEnt.damage(shooterGameEnt, damage, DamageReason.PROJECTILE, location);
        }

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
                IWeaponObject weapon = null;
                if (bullet.getWeapon() instanceof IWeaponObject weaponObject)
                    weapon = weaponObject;

                lootCrate.open(shooterGameEnt, bullet.getDamage(), GameLootCrateDamagedEvent.Cause.PROJECTILE, weapon);
            }

            hitEvent = new GameBulletHitEvent(bullet, null, block);
            Bukkit.getPluginManager().callEvent(hitEvent);
        }

        // Sanity checks
        if (!projData.getString("type", "").equals("projectile"))
            return;


        Entity hitEntity = event.getHitEntity();
        IGameEntity hitGameEnt = GameManager.getInstance().getGameEntity(hitEntity);
        if (!(hitGameEnt instanceof IGameLivingEntity hitLivingGameEnt)
                || !hitLivingGameEnt.isDamageInteractionLegal(shooterGameEnt, location))
            return;

        bullet.hit(hitGameEnt, location);
    }
}
