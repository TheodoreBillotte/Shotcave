package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.entities.IGameEntity;
import fr.theobosse.shotcave.api.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.entities.modules.GameEntityUpdateModule;
import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.manager.MobConfigManager;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.tools.GameUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.List;

public class MetamorphosisEntityModule extends GameEntityUpdateModule {

    private final int range;
    private final MobConfig mob;
    private final boolean spawnOnGround;

    public MetamorphosisEntityModule(ConfigurationSection section) {
        super(section);

        this.range = section.getInt("range", 5);
        this.mob = MobConfigManager.getConfigEntity(section.getString("mob-id", "[mob-id]"));
        this.spawnOnGround = section.getBoolean("on-ground", false);

        if (mob == null) {
            throw new IllegalArgumentException("MetamorphosisEntityModule: mob-id is not valid for " + section.getCurrentPath());
        }
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        Entity entity = gameEntity.getEntity();
        if (entity.getTicksLived() % 20 != 0 || (!(gameEntity instanceof IGameLivingEntity livingEntity)))
            return;

        List<Entity> entities = entity.getNearbyEntities(range, range, range).stream()
                .filter(e -> e instanceof Player).toList();
        if (entities.isEmpty()) return;

        livingEntity.kill(null, DamageReason.UNKNOWN);
        Location location = entity.getLocation();
        if (spawnOnGround)
            location = GameUtil.findLowestSolidBlock(entity.getLocation());

        mob.spawn(location, gameEntity.getGame(), gameEntity.isBoss(), livingEntity.getLivingEntity(), gameEntity.isImportant());
    }
}
