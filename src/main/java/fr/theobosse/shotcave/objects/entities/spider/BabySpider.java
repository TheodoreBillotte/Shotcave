package fr.theobosse.shotcave.objects.entities.spider;

import fr.theobosse.shotcave.api.entities.IGameEntity;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.errors.NotAGameEntityException;
import fr.theobosse.shotcave.objects.entities.custom_entities.ClimblessCaveSpider;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class BabySpider extends MobConfig {
    public BabySpider(ConfigurationSection config) {
        super(config);
    }

    @Override
    public IGameEntity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity spider = ClimblessCaveSpider.spawn(loc);
        try {
            return assignProperties(spider, game, isBoss, summoner, isImportant);
        } catch (NotAGameEntityException exception) {
            LoggerUtil.warning("Enemy.spawn: " + exception.getMessage());
        }
        return null;
    }
}
