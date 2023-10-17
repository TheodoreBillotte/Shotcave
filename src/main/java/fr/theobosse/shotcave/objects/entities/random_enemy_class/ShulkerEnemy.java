package fr.theobosse.shotcave.objects.entities.random_enemy_class;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.configs.MobConfig;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Shulker;

public class ShulkerEnemy extends MobConfig {
    private DyeColor dyeColor;

    public ShulkerEnemy(ConfigurationSection config) {
        super(config);

        try {
            this.dyeColor = DyeColor.valueOf(config.getString("shulker-color", "YELLOW"));
        } catch (Exception e) {
            this.dyeColor = DyeColor.YELLOW;
        }
    }

    @Override
    public Entity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity entity = super.spawn(loc, game, isBoss, summoner, isImportant);
        if (!(entity instanceof Shulker shulker))
            return entity;

        shulker.setColor(this.dyeColor);
        return shulker;
    }
}
