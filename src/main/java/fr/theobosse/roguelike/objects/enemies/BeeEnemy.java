package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.enemies.custom_entities.ClimblessSpider;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.GameUtil;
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
    public Entity spawn(Location loc, Game game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity entity = super.spawn(loc, game, isBoss, summoner, isImportant);
        assert entity instanceof Bee;
        Bee bee = (Bee) entity;

        DataManager dataManager = new DataManager(bee);
        bee.setAnger(1000);
        bee.setTarget(GameUtil.getNearestAttackablePlayer(bee, this.getRange()));

        return bee;
    }

    @Override
    public void run(int deltaTimeTicks, Entity entity) {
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
