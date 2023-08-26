package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.enemies.custom_entities.ClimblessSpider;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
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
    public Entity spawn(Location loc, Game game, boolean isBoss, LivingEntity summoner) {
        Entity spider = ClimblessSpider.spawn(loc);
        assignProperties(spider, game, isBoss, summoner);

        DataManager dataManager = new DataManager(spider);

        dataManager.setDouble("leap-cooldown", 20*7);

        return spider;
    }

    @Override
    public void run(int deltaTimeTicks, Entity entity){
        Location location = entity.getLocation();

        if (((Mob)entity).getTarget() == null)return;

        if (!(entity instanceof Mob mob))return;

        Entity target = ((Mob)entity).getTarget();

        DataManager dataManager = new DataManager(entity);

        if (location.distance(target.getLocation()) > 7 && dataManager.getDouble("leap-cooldown") <= 0){

            DebugUtil.broadcast("Leap!");
            dataManager.setDouble("leap-cooldown", 20*6);

            entity.setVelocity(target.getLocation().clone().add(0,2,0).subtract(location).toVector().normalize().multiply(1.3));


            if (dataManager.getDouble("life")>=200){
                for (int i = 1; i <= 5; i++) {
                    Entity spider = Enemy.getEnemy("BabySpider").spawn(entity.getLocation());
                    spider.setVelocity(target.getLocation().clone().add(0,2.2,0).subtract(location).toVector().normalize().multiply(1.4));
                }
            }else{
                for (int i = 1; i <= 2; i++) {
                    Entity spider = Enemy.getEnemy("MotherSpider").spawn(entity.getLocation());
                    spider.setVelocity(target.getLocation().clone().add(0,2.5,0).subtract(location).toVector().normalize().multiply(1.5));
                }
                for (int i = 1; i <= 3; i++) {
                    Entity spider = Enemy.getEnemy("BabySpider").spawn(entity.getLocation());
                    spider.setVelocity(target.getLocation().clone().add(0,2.2,0).subtract(location).toVector().normalize().multiply(1.4));
                }
            }

        }

        dataManager.add("leap-cooldown", -deltaTimeTicks);

    }

}
