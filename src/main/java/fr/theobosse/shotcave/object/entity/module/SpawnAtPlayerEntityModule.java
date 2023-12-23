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
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector2i;

public class SpawnAtPlayerEntityModule extends GameEntityUpdateModule {
    private IMobConfig mob;
    private int cooldown;
    private Vector2i amount;
    private double spawnChance;
    private int range;
    private boolean isSpawnedImportant;

    public SpawnAtPlayerEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        this.mob = MobConfigManager.getMobConfigStatic(section.getString("mob-id", "[NO ID]"));
        this.cooldown = section.getInt("cooldown", 60);
        this.amount = ConfigUtils.getRangeInt(section, "amount");
        this.spawnChance = section.getDouble("spawn-chance", 1);
        this.range = section.getInt("range", 15);
        this.isSpawnedImportant = section.getBoolean("is-important", false);

        if (mob == null) {
            LoggerUtil.warning("Mob " + section.getString("mob-id") + " not found");
        }
    }

    @Override
    public void onUpdate(IGameConfigurableEntity gameEntity, VariablesPackage variablesPackage) {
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
