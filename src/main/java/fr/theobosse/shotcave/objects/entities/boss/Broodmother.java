package fr.theobosse.shotcave.objects.entities.boss;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.objects.entities.RunnableEnemy;
import fr.theobosse.shotcave.objects.entities.custom_entities.ClimblessSpider;
import fr.theobosse.shotcave.tools.DataManager;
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
    public Entity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity spider = ClimblessSpider.spawn(loc);
        assignProperties(spider, game, isBoss, summoner, isImportant);

        DataManager dataManager = new DataManager(spider);

        dataManager.setDouble("leap-cooldown", 20*7);

        return spider;
    }

    @Override
    public void run(int deltaTimeTicks, IGame game, Entity entity){
        Location location = entity.getLocation();

        if (!(entity instanceof Mob mob) || mob.getTarget() == null)
            return;

        LivingEntity target = ((Mob) entity).getTarget();
        DataManager dataManager = new DataManager(entity);

        if (location.distance(target.getLocation()) > 5 && dataManager.getDouble("leap-cooldown") <= 0){
            dataManager.setDouble("leap-cooldown", 20 * 6);
            entity.setVelocity(target.getLocation().clone().add(0, 2, 0).subtract(location).toVector().normalize().multiply(1.4));
            MobConfig enemy = MobConfig.getConfigEntity(entity);
            MobConfig baby = MobConfig.getConfigEntity("BabySpiderBroodmother");

            if (enemy == null || baby == null)
                return;

            int spiderToSpawn = 3 * ((dataManager.getDouble("life") >= enemy.getMaxHealth() / 2) ? 1 : 2);
            for (int i = 1; i <= spiderToSpawn; i++) {
                Entity spider = baby.spawn(entity.getLocation().clone().add(0,.5,0));
                spider.setVelocity(target.getLocation().clone().add(0,2.2,0).subtract(location).toVector().normalize().multiply(1.4));
                ((Mob) spider).setTarget(target);
            }
        }

        dataManager.add("leap-cooldown", -deltaTimeTicks);
    }

}
