package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.api.object.entity.IGameAlly;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.object.entity.IMobConfig;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.manager.MobConfigManager;
import fr.theobosse.shotcave.tool.GameUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;

public class SpawnWhenNearbyEntityModule extends GameEntityUpdateModule {

    private int range;
    private IMobConfig mob;
    private boolean spawnOnGround;
    private int cooldownTicks;
    private boolean isSpawnedImportant;
    private String DATA_ID_LAST_SPAWN = "last-nearby-spawn-ticks";

    public SpawnWhenNearbyEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.range = getSection().getInt("range", 5);
        this.mob = MobConfigManager.getConfigEntityStatic(getSection().getString("mob-id", "[mob-id]"));
        this.spawnOnGround = getSection().getBoolean("on-ground", false);
        this.cooldownTicks = getSection().getInt("cooldown", 0);
        this.isSpawnedImportant = getSection().getBoolean("is-important", false);

        if (mob == null) {
            throw new IllegalArgumentException("SpawnWhenNearbyEntityModule.<init>: mob-id is not valid for " + getSection().getCurrentPath());
        }
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        data.setInt(DATA_ID_LAST_SPAWN, 0);
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        Entity entity = gameEntity.getEntity();
        if (entity.getTicksLived() % 5 != 0 || (!(gameEntity instanceof IGameLivingEntity gameLivingEntity)))
            return;

        IDataContainer data = gameLivingEntity.getDataContainer();
        if (data.getInt(DATA_ID_LAST_SPAWN) + cooldownTicks > entity.getTicksLived()) {
            return;
        }

        IGameAlly ally = GameUtil.getNearestAttackableAlly(gameEntity.getEntity(), range);
        if (ally == null) return;

        Location location = entity.getLocation();
        if (spawnOnGround)
            location = GameUtil.findLowestSolidBlock(entity.getLocation());

        mob.spawn(location, gameEntity.getGame(), gameEntity.isBoss(), gameLivingEntity.getLivingEntity(), this.isSpawnedImportant);
    }
}
