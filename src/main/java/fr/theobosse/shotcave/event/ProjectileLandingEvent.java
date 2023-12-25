package fr.theobosse.shotcave.event;

import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.object.entity.IMobConfig;
import fr.theobosse.shotcave.api.object.lootcrate.ILootCrate;
import fr.theobosse.shotcave.api.object.weapons.IWeapon;
import fr.theobosse.shotcave.manager.MobConfigManager;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.manager.WeaponConfigManager;
import fr.theobosse.shotcave.object.lootcrate.LootCrateConfig;
import fr.theobosse.shotcave.object.lootcrate.LootCrateManager;
import fr.theobosse.shotcave.tool.DataContainer;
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

        Location location = projectileEntity.getLocation();
        LivingEntity shooter = null;
        if (projectileEntity.getShooter() instanceof LivingEntity entity)
            shooter = entity;
        IGameEntity shooterGameEnt = ShotcaveGameManager.getGameEntityStatic(shooter);
        if (shooterGameEnt == null)
            return;

        if (event.getHitBlock() != null) {
            location = event.getHitBlock().getLocation()
                    .add(Objects.requireNonNull(event.getHitBlockFace()).getDirection())
                    .add(new Vector(.5, 0, .5));
            Block block = event.getHitBlock();
            IGame game = shooterGameEnt.getGame();
            ILootCrate lootCrate = LootCrateManager.getLootCrate(game, block);
            if (lootCrate != null) {
                lootCrate.open(shooterGameEnt);
            }
        }

        DataContainer projData = new DataContainer(projectileEntity);

        // Sanity checks
        if (!projData.getString("type", "").equals("projectile")) return;

        if (projData.containsDouble("damage")) {
            double damage = projData.getDouble("damage");
            Entity hitEntity = event.getHitEntity();
            IGameEntity hitGameEnt = ShotcaveGameManager.getGameEntityStatic(hitEntity);
            if (hitGameEnt instanceof IGameLivingEntity hitLivingGameEnt) {
                if (hitLivingGameEnt.isDamageInteractionLegal(shooterGameEnt, location)) {
                    hitLivingGameEnt.damage(shooterGameEnt, damage, DamageReason.PROJECTILE, location);

                    if (projData.containsString("weapon-id")) {
                        IWeapon sourceWeapon = WeaponConfigManager.getWeaponStatic(projData.getString("weapon-id"));
                        if (sourceWeapon != null)
                            sourceWeapon.onHit(shooterGameEnt, hitLivingGameEnt, location);
                    }
                }
            }
        }

        if (!projData.containsString("summon-mob"))
            return;

        IMobConfig enemy = MobConfigManager.getMobConfigStatic(projData.getString("summon-mob"));
        Player player = shooter instanceof Player ? (Player) shooter : null;

        if (player == null || enemy == null)
            return;

        IGameConfigurableEntity ally = enemy.spawn(location, shooterGameEnt.getGame(), shooterGameEnt);

        if (ally != null && ally.getEntity() instanceof Tameable tameable)
            tameable.setOwner(player);
        projectileEntity.remove();
    }
}
