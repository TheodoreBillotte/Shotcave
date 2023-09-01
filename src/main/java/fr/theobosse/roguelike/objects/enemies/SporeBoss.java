package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.enemies.custom_entities.ClimblessSpider;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.objects.weapons.raycast_gun.RaycastGun;
import fr.theobosse.roguelike.objects.weapons.raycast_gun.RaycastTravellingBullet;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.GameUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class SporeBoss extends RunnableEnemy {

    public SporeBoss(ConfigurationSection config) {
        super(config);
    }

    @Override
    public Entity spawn(Location loc, Game game, boolean isBoss, LivingEntity summoner) {
        Entity mob = super.spawn(loc, game, isBoss, summoner);

        DataManager dataManager = new DataManager(mob);

        dataManager.setDouble("wave-cooldown", 20*7);
        dataManager.setDouble("slime-cooldown", 20*10);

        return mob;
    }

    @Override
    public void run(int deltaTimeTicks, Entity entity){
        Location location = entity.getLocation();
        Enemy enemy = Enemy.getEnemy(entity);
        if (enemy == null)return;

        if (((Mob)entity).getTarget() == null)return;

        if (!(entity instanceof Mob mob))return;

        Entity target = ((Mob)entity).getTarget();

        DataManager dataManager = new DataManager(entity);

        if (location.distance(target.getLocation()) <= 15 && dataManager.getDouble("wave-cooldown") <= 0){
            int cooldown = 20*7;
            if (enemy.getLife()/2 >= dataManager.getDouble("life")){
                cooldown = 20*4;
            }

            dataManager.setDouble("wave-cooldown", cooldown);

            int nbBullet = 50;
            Double step = (Math.PI*2)/nbBullet;
            for (int i = 0; i < nbBullet; i++) {
                Double angle = step * i;
                Vector shootDirection = new Vector( Math.cos(angle), 0, Math.sin(angle));
                Weapon weapon = Weapon.getWeapon("EnemyShotgun");
                if (weapon == null || !(weapon instanceof RaycastGun)){
                    DebugUtil.broadcast("not a valid weapon");
                    return;
                }
                if (!(entity instanceof LivingEntity)){
                    DebugUtil.broadcast("need LivingEntity");
                    return;
                }
                BukkitRunnable runnable = new RaycastTravellingBullet(GameUtil.findLowestSolidBlock(location).add(0,0.3,0), shootDirection, 15 , (RaycastGun)Weapon.getWeapon("EnemyShotgun"), (LivingEntity) entity);
                runnable.runTaskTimer(RogueLike.instance, 0, 1);
            }
        }

        if (dataManager.getDouble("slime-cooldown") <= 0 && enemy.getLife()*2/3 >= dataManager.getDouble("life")){
            dataManager.setDouble("slime-cooldown", 20*10);
            DebugUtil.broadcast("SPAWN !");
            for (Entity nearbyEntity : entity.getNearbyEntities(15, 2, 15)) {
                if (nearbyEntity instanceof Player player){
                    DebugUtil.broadcast("Player found");
                    int nbspawn = 3;
                    if (enemy.getLife()/3 >= dataManager.getDouble("life"))nbspawn = 5;
                    Double step = (Math.PI*2)/nbspawn;
                    for (int i = 0; i < nbspawn; i++) {
                        Double angle = step * i;
                        Vector spawnDirection = new Vector( Math.cos(angle), 0, Math.sin(angle));

                        Entity slime = Enemy.getEnemy("BabySpiderBroodmother").spawn(player.getLocation().clone().add(spawnDirection.multiply(3.5)));
                        DebugUtil.broadcast("1 spawn");
                        ((Mob)slime).setTarget(player);

                    }
                }
            }

        }

        dataManager.add("wave-cooldown", -deltaTimeTicks);
        dataManager.add("slime-cooldown", -deltaTimeTicks);

    }

}