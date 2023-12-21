package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.object.entity.IGameAlly;
import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.object.entity.IMobConfig;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.manager.MobConfigManager;
import fr.theobosse.shotcave.tool.ConfigUtils;
import fr.theobosse.shotcave.tool.GameMath;
import fr.theobosse.shotcave.tool.GameUtil;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector2i;

public class SpawnAtPlayerEntityModule extends GameEntityUpdateModule {
    private IMobConfig mob;
    private int cooldown;
    private Vector2i amount;
    private double spawnChance;
    private int range;
    private boolean isSpawnedImportant;

    public SpawnAtPlayerEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.mob = MobConfigManager.getMobConfigStatic(getSection().getString("mob-id", "[NO ID]"));
        this.cooldown = getSection().getInt("cooldown", 60);
        this.amount = ConfigUtils.getRangeInt(getSection(), "amount");
        this.spawnChance = getSection().getDouble("spawn-chance", 1);
        this.range = getSection().getInt("range", 15);
        this.isSpawnedImportant = getSection().getBoolean("is-important", false);

        if (mob == null) {
            LoggerUtil.warning("Mob " + getSection().getString("mob-id") + " not found");
        }
    }

    @Override
    public void onUpdate(IGameConfigurableEntity gameEntity) {
        if (mob == null) return;
        if (gameEntity.getEntity().getTicksLived() % cooldown != 0) return;
        GameMath math = new GameMath(gameEntity.getGame());
        if (math.randDoubleUnitPolar() > spawnChance) return;

        IGameAlly nearbyAlly = GameUtil.getNearestAttackableAlly(gameEntity.getEntity(), range);
        if (nearbyAlly == null) return;

        int amount = math.randInt(this.amount);
        for (int i = 0; i < amount; i++) {
            mob.spawn(nearbyAlly.getEntity().getLocation(), gameEntity.getGame(), gameEntity.isBoss(), null, this.isSpawnedImportant);
        }
    }
}
