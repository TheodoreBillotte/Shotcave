package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.object.entity.IMobConfig;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.manager.MobConfigManager;
import fr.theobosse.shotcave.tool.ConfigUtils;
import fr.theobosse.shotcave.tool.GameMath;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.joml.Vector2i;

public class SpawnEntityModule extends GameEntityUpdateModule {

    private IMobConfig mobToSpawn;
    private int cooldown;
    private Vector2i amount;
    private double spawnChance;
    private boolean isSpawnedImportant;
    private boolean instantSpawn;

    public SpawnEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.mobToSpawn = MobConfigManager.getConfigEntityStatic(getSection().getString("mob-id", "[NO ID]"));
        this.cooldown = getSection().getInt("cooldown", 0);
        this.amount = ConfigUtils.getRangeInt(getSection(), "amount");
        this.spawnChance = getSection().getDouble("spawn-chance", 1);
        this.isSpawnedImportant = getSection().getBoolean("is-important", false);
        this.instantSpawn = getSection().getBoolean("instant-spawn", false);

        if (mobToSpawn == null) {
            LoggerUtil.warning("Mob " + getSection().getString("mob-id") + " not found");
        }
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        if (mobToSpawn == null || !instantSpawn || Math.random() > spawnChance || !(event.getGameEntity() instanceof IGameLivingEntity livingEntity))
            return;

        GameMath math = new GameMath(livingEntity.getGame());
        int amount = math.randInt(this.amount);
        for (int i = 0; i < amount; i++) {
            mobToSpawn.spawn(livingEntity.getEntity().getLocation(), livingEntity.getGame(), livingEntity.isBoss(), livingEntity.getLivingEntity(), this.isSpawnedImportant);
        }
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        if (mobToSpawn == null || cooldown == 0 || gameEntity.getEntity().getTicksLived() % cooldown != 0 || Math.random() > spawnChance)
            return;

        LivingEntity living = null;
        if (gameEntity.getEntity() instanceof LivingEntity livingEntity) {
            living = livingEntity;
        }

        GameMath math = new GameMath(gameEntity.getGame());
        int amount = math.randInt(this.amount);
        for (int i = 0; i < amount; i++) {
            mobToSpawn.spawn(gameEntity.getEntity().getLocation(), gameEntity.getGame(), gameEntity.isBoss(), living, this.isSpawnedImportant);
        }
    }
}
