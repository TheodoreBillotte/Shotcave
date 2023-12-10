package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.object.entity.IMobConfig;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.manager.MobConfigManager;
import fr.theobosse.shotcave.tool.ConfigUtils;
import fr.theobosse.shotcave.tool.GameMath;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector2i;

public class DamagedSpawnEntityModule extends GameEntityModule {
    private IMobConfig mob;
    private double spawnChance;
    private Vector2i amount;
    private boolean isSpawnedEntityImportant;

    public DamagedSpawnEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.mob = MobConfigManager.getConfigEntityStatic(getSection().getString("mob-id", "[NO  ID]"));
        this.spawnChance = getSection().getDouble("spawn-chance", 1);
        this.amount = ConfigUtils.getRangeInt(getSection(), "amount");
        this.isSpawnedEntityImportant = getSection().getBoolean("is-important", false);
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event) {
        IGame game = event.getGame();
        GameMath math = new GameMath(game);
        if (math.randDoubleUnitPolar() > spawnChance) return;
        int spawnAmount = math.randInt(amount);

        IGameLivingEntity gameEntity = event.getGameLivingEntity();

        for (int i = 0; i < spawnAmount; i++) {
            mob.spawn(
                    gameEntity.getLivingEntity().getLocation(),
                    gameEntity.getGame(),
                    gameEntity.isBoss(),
                    gameEntity.getLivingEntity(),
                    this.isSpawnedEntityImportant
            );
        }
    }
}
