package fr.theobosse.shotcave.objects.entities.random_enemy_class;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.objects.entities.RunnableEnemy;
import fr.theobosse.shotcave.tools.GameUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Bee;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class BeeEnemy extends RunnableEnemy {
    public BeeEnemy(ConfigurationSection enemyConfig) {
        super(enemyConfig);
    }

    @Override
    public Entity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity entity = super.spawn(loc, game, isBoss, summoner, isImportant);
        assert entity instanceof Bee;
        Bee bee = (Bee) entity;

        bee.setAnger(1000);
        bee.setTarget(GameUtil.getNearestAttackablePlayer(bee, this.getRange()));

        return bee;
    }

    @Override
    public void run(int deltaTimeTicks, IGame game, Entity entity) {
        if (!(entity instanceof Bee bee))
            return;

        bee.setAnger(1000);
        bee.setCannotEnterHiveTicks(deltaTimeTicks * 2);
        bee.setHive(null);
        bee.setHasStung(false);

        if (bee.getTarget() == null) {
            bee.setTarget(GameUtil.getNearestAttackablePlayer(entity, this.getRange()));
        }
    }
}
