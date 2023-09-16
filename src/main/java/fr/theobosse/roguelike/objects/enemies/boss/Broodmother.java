package fr.theobosse.roguelike.objects.enemies.boss;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.objects.enemies.RunnableEnemy;
import fr.theobosse.roguelike.objects.enemies.custom_entities.ClimblessSpider;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;

public class Broodmother extends RunnableEnemy {

    public Broodmother(ConfigurationSection config) {
        super(config);
    }

    @Override
    public Entity spawn(Location loc, Game game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity spider = ClimblessSpider.spawn(loc);
        assignProperties(spider, game, isBoss, summoner, isImportant);

        DataManager dataManager = new DataManager(spider);

        dataManager.setDouble("leap-cooldown", 20*7);

        return spider;
    }

    @Override
    public void run(int deltaTimeTicks, Game game, Entity entity){
        Location location = entity.getLocation();


        if (!(entity instanceof Mob mob))return;
        if (mob.getTarget() == null)return;

        Entity target = ((Mob)entity).getTarget();

        DataManager dataManager = new DataManager(entity);

        if (location.distance(target.getLocation()) > 5 && dataManager.getDouble("leap-cooldown") <= 0){
            dataManager.setDouble("leap-cooldown", 20*6);
            entity.setVelocity(target.getLocation().clone().add(0,2,0).subtract(location).toVector().normalize().multiply(1.4));
            Enemy enemy = Enemy.getEnemy(entity);


            if (dataManager.getDouble("life")>=enemy.getLife()/2){
                for (int i = 1; i <= 3; i++) {
                    Entity spider = Enemy.getEnemy("BabySpiderBroodmother").spawn(entity.getLocation().clone().add(0,.5,0));
                    spider.setVelocity(target.getLocation().clone().add(0,2.2,0).subtract(location).toVector().normalize().multiply(1.4));
                    if (target instanceof LivingEntity livingTarget)
                        ((Mob)spider).setTarget(livingTarget);
                }
            }else{
                for (int i = 1; i <= 6; i++) {
                    Entity spider = Enemy.getEnemy("BabySpiderBroodmother").spawn(entity.getLocation().clone().add(0,.5,0));
                    spider.setVelocity(target.getLocation().clone().add(0,2.2,0).subtract(location).toVector().normalize().multiply(1.5));
                    if (target instanceof LivingEntity livingTarget)
                        ((Mob)spider).setTarget(livingTarget);
                }
            }

        }

        dataManager.add("leap-cooldown", -deltaTimeTicks);

    }

}
