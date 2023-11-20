package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.objects.entities.IMobConfig;
import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityUpdateModule;
import fr.theobosse.shotcave.manager.MobConfigManager;
import fr.theobosse.shotcave.tools.ConfigUtils;
import fr.theobosse.shotcave.tools.GameMath;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.joml.Vector2i;

public class SpawnEntityModule extends GameEntityUpdateModule {

    private IMobConfig mobToSpawn;
    private int cooldown;
    private Vector2i amount;
    private double spawnChance;

    public SpawnEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.mobToSpawn = MobConfigManager.getConfigEntityStatic(getSection().getString("mob-id", "[NO ID]"));
        this.cooldown = getSection().getInt("cooldown", 60);
        this.amount = ConfigUtils.getRange(getSection(), "amount");
        this.spawnChance = getSection().getDouble("spawn-chance", 1);

        if (mobToSpawn == null) {
            LoggerUtil.warning("Mob " + getSection().getString("mob-id") + " not found");
        }
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        if (mobToSpawn == null) return;
        if (gameEntity.getEntity().getTicksLived() % cooldown != 0) return;
        if (Math.random() > spawnChance) return;

        LivingEntity living = null;
        if (gameEntity.getEntity() instanceof LivingEntity livingEntity) {
            living = livingEntity;
        }

        GameMath math = new GameMath(gameEntity.getGame());
        int amount = math.randint(this.amount);
        for (int i = 0; i < amount; i++) {
            mobToSpawn.spawn(gameEntity.getEntity().getLocation(), gameEntity.getGame(), gameEntity.isBoss(), living, gameEntity.isImportant());
        }
    }
}
