package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.objects.entities.IGameAlly;
import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.objects.entities.IMobConfig;
import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityUpdateModule;
import fr.theobosse.shotcave.manager.MobConfigManager;
import fr.theobosse.shotcave.tools.ConfigUtils;
import fr.theobosse.shotcave.tools.GameMath;
import fr.theobosse.shotcave.tools.GameUtil;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector2i;

public class SpawnAtPlayerEntityModule extends GameEntityUpdateModule {
    private IMobConfig mob;
    private int cooldown;
    private Vector2i amount;
    private double spawnChance;
    private int range;

    public SpawnAtPlayerEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.mob = MobConfigManager.getConfigEntityStatic(getSection().getString("mob-id", "[NO ID]"));
        this.cooldown = getSection().getInt("cooldown", 60);
        this.amount = ConfigUtils.getRange(getSection(), "amount");
        this.spawnChance = getSection().getDouble("spawn-chance", 1);
        this.range = getSection().getInt("range", 15);

        if (mob == null) {
            LoggerUtil.warning("Mob " + getSection().getString("mob-id") + " not found");
        }
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        if (mob == null) return;
        if (gameEntity.getEntity().getTicksLived() % cooldown != 0) return;
        GameMath math = new GameMath(gameEntity.getGame());
        if (math.randomDouble() > spawnChance) return;

        IGameAlly nearbyAlly = GameUtil.getNearestAttackableAlly(gameEntity.getEntity(), range);
        if (nearbyAlly == null) return;

        int amount = math.randint(this.amount);
        for (int i = 0; i < amount; i++) {
            mob.spawn(nearbyAlly.getEntity().getLocation(), gameEntity.getGame(), gameEntity.isBoss(), null, gameEntity.isImportant());
        }
    }
}
