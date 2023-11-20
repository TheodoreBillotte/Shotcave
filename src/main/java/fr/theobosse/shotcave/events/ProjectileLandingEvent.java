package fr.theobosse.shotcave.events;

import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.objects.entities.IMobConfig;
import fr.theobosse.shotcave.api.objects.weapons.IWeapon;
import fr.theobosse.shotcave.manager.EntityManager;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.manager.MobConfigManager;
import fr.theobosse.shotcave.manager.WeaponConfigManager;
import fr.theobosse.shotcave.objects.entities.GameLivingEntity;
import fr.theobosse.shotcave.objects.lootcrates.LootCrate;
import fr.theobosse.shotcave.tools.DataContainer;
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

        // Sanity checks
        if (!projData.containsString("type")) return;
        if (!projData.getString("type").equals("projectile")) return;
        assert projData.containsString("weapon-id"): "Projectile doesn't have weapon-id property";
        IWeapon sourceWeapon = WeaponConfigManager.getWeaponStatic(projData.getString("weapon-id"));
        assert (sourceWeapon != null): "Projectile doesn't have a valid Weapon associated with it";

        if (projData.containsDouble("damage")) {
            double damage = projData.getDouble("damage");
            Entity hitEntity = event.getHitEntity();
            IGameEntity hitGameEnt = EntityManager.getGameEntityStatic(hitEntity);
            if (hitGameEnt instanceof GameLivingEntity hitLivingGameEnt) {
                if (hitEntity instanceof Damageable hitDamageable && hitLivingGameEnt.isDamageInteractionLegal(shooter, location)) {
                    hitLivingGameEnt.damage(shooter, damage, DamageReason.PROJECTILE, location);
                    sourceWeapon.onHit(shooter, hitDamageable, location);
//                    if (hitLivingGameEnt.isEnemy()) {
//                        hitLivingGameEnt.damage(shooter, damage, DamageReason.PROJECTILE, location);
//                    } else {
//                        hitDamageable.damage(damage);
//                    }
                }
            }
        }

        if (!projData.containsString("summon-mob"))
            return;

        IMobConfig enemy = MobConfigManager.getConfigEntityStatic(projData.getString("summon-mob"));
        Player player = shooter instanceof Player ? (Player) shooter : null;

        if (player == null || enemy == null)
            return;

        IGame game = ShotcaveGameManager.getGameStatic(player);
        IGameEntity ally = enemy.spawn(location, game, player);

        if (ally != null && ally.getEntity() instanceof Tameable tameable)
            tameable.setOwner(player);
        projectileEntity.remove();
    }
}
