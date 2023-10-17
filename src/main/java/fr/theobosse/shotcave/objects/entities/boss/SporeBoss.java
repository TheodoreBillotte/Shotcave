package fr.theobosse.shotcave.objects.entities.boss;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.objects.entities.RunnableEnemy;
import fr.theobosse.shotcave.objects.weapons.Weapon;
import fr.theobosse.shotcave.objects.weapons.raycast_gun.RaycastGun;
import fr.theobosse.shotcave.tools.DataManager;
import fr.theobosse.shotcave.tools.GameUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class SporeBoss extends RunnableEnemy {

    public SporeBoss(ConfigurationSection config) {
        super(config);
    }

    @Override
    public Entity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity mob = super.spawn(loc, game, isBoss, summoner, isImportant);

        DataManager dataManager = new DataManager(mob);

        dataManager.setDouble("wave-cooldown", 20 * 7);
        dataManager.setDouble("slime-cooldown", 20 * 10);

        return mob;
    }

    @Override
    public void run(int deltaTimeTicks, IGame game, Entity entity){
        Location location = entity.getLocation();
        MobConfig enemy = MobConfig.getConfigEntity(entity);
        MobConfig baby = MobConfig.getConfigEntity("BabySlimeSpore");

        if (enemy == null || baby == null || !(entity instanceof Mob mob) || mob.getTarget() == null)
            return;

        Entity target = mob.getTarget();
        DataManager dataManager = new DataManager(entity);

        if (location.distance(target.getLocation()) <= 15 && dataManager.getDouble("wave-cooldown") <= 0){
            int cooldown = 20 * 7;

            if (enemy.getMaxHealth() / 2 >= dataManager.getDouble("life"))
                cooldown = 20 * 4;

            dataManager.setDouble("wave-cooldown", cooldown);

            int nbBullet = 50;
            double step = (Math.PI * 2) / nbBullet;
            for (int i = 0; i < nbBullet; i++) {
                double angle = step * i;
                Vector shootDirection = new Vector( Math.cos(angle), 0, Math.sin(angle));

                Weapon weapon = Weapon.getWeapon("EnemyShotgun");
                if (!(weapon instanceof RaycastGun))
                    return;

                game.newTravellingBullet(
                        GameUtil.findLowestSolidBlock(location).add(0,0.3,0),
                        shootDirection,
                        15,
                        (RaycastGun) Weapon.getWeapon("SlimeShockwaveGun"),
                        (LivingEntity) entity
                );
            }
        }

        if (dataManager.getDouble("slime-cooldown") <= 0 && enemy.getMaxHealth()*2/3 >= dataManager.getDouble("life")){
            dataManager.setDouble("slime-cooldown", 20*10);

            for (Entity nearbyEntity : entity.getNearbyEntities(15, 2, 15)) {
                if (nearbyEntity instanceof Player player){
                    int nbspawn = 3;
                    if (enemy.getMaxHealth()/3 >= dataManager.getDouble("life"))
                        nbspawn = 5;

                    double step = (Math.PI * 2) / nbspawn;
                    double spawnDist = 3.5;

                    for (int i = 0; i < nbspawn; i++) {
                        double angle = step * i;
                        Vector spawnDirection = new Vector(Math.cos(angle), 0, Math.sin(angle));

                        Entity slime = baby.spawn(player.getLocation().clone().add(spawnDirection.multiply(spawnDist)));
                        ((Mob)slime).setTarget(player);

                    }
                }
            }

        }

        dataManager.add("wave-cooldown", -deltaTimeTicks);
        dataManager.add("slime-cooldown", -deltaTimeTicks);

    }

}