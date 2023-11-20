package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.objects.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.objects.entities.IMobConfig;
import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityModule;
import fr.theobosse.shotcave.manager.MobConfigManager;
import fr.theobosse.shotcave.tools.ConfigUtils;
import fr.theobosse.shotcave.tools.GameMath;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector2i;

public class DamagedSpawnEntityModule extends GameEntityModule {
    private IMobConfig mob;
    private double spawnChance;
    private Vector2i amount;

    public DamagedSpawnEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.mob = MobConfigManager.getConfigEntityStatic(getSection().getString("mob-id", "[NO  ID]"));
        this.spawnChance = getSection().getDouble("spawn-chance", 1);
        this.amount = ConfigUtils.getRange(getSection(), "amount");
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event) {
        IGame game = event.getGame();
        GameMath math = new GameMath(game);
        if (math.randomDouble() > spawnChance) return;
        int spawnAmount = math.randint(amount);

        IGameLivingEntity gameEntity = event.getGameLivingEntity();

        for (int i = 0; i < spawnAmount; i++) {
            mob.spawn(
                    gameEntity.getLivingEntity().getLocation(),
                    gameEntity.getGame(),
                    gameEntity.isBoss(),
                    gameEntity.getLivingEntity(),
                    gameEntity.isImportant()
            );
        }
    }
}
