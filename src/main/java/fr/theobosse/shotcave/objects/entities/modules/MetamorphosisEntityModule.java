package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.objects.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityUpdateModule;
import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.manager.MobConfigManager;
import fr.theobosse.shotcave.config.MobConfig;
import fr.theobosse.shotcave.tools.GameUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.List;

public class MetamorphosisEntityModule extends GameEntityUpdateModule {

    private int range;
    private MobConfig mob;
    private boolean spawnOnGround;

    public MetamorphosisEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.range = getSection().getInt("range", 5);
        this.mob = MobConfigManager.getConfigEntity(getSection().getString("mob-id", "[mob-id]"));
        this.spawnOnGround = getSection().getBoolean("on-ground", false);

        if (mob == null) {
            throw new IllegalArgumentException("MetamorphosisEntityModule: mob-id is not valid for " + getSection().getCurrentPath());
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
