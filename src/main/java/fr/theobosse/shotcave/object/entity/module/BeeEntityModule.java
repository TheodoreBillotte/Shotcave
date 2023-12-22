package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityChangeTargetEvent;
import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.tool.GameUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Bee;
import org.bukkit.entity.Player;

public class BeeEntityModule extends GameEntityUpdateModule {
    private boolean anger;
    private boolean hive;
    private boolean sting;
    private boolean nectar;

    public BeeEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.anger = getSection().getBoolean("anger", true);
        this.hive = getSection().getBoolean("hive", false);
        this.sting = getSection().getBoolean("sting", true);
        this.nectar = getSection().getBoolean("nectar", true);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        if (!(event.getGameEntity() instanceof IGameLivingEntity gameEntity)) return;
        if (!(gameEntity.getEntity() instanceof Bee bee)) return;

        bee.setFlower(null);
        bee.setHive(null);

        if (anger)
            bee.setAnger(Integer.MAX_VALUE);
        if (!hive)
            bee.setCannotEnterHiveTicks(Integer.MAX_VALUE);
        bee.setHasStung(sting);
        bee.setHasNectar(nectar);
    }

    @Override
    public void onTargetChanged(GameLivingEntityChangeTargetEvent event) {
        if (event.getTarget() instanceof Player) return;
        IGameLivingEntity entity = event.getGameLivingEntity();

        if (!(entity.getEntity() instanceof Bee bee)) return;
        bee.setTarget(GameUtil.getNearestAttackableAlly(entity.getEntity(), entity.getMobConfig().getRange()).getLivingEntity());
    }

    @Override
    public void onUpdate(IGameConfigurableEntity gameEntity) {
        if (!(gameEntity.getEntity() instanceof Bee bee)) return;
        if (bee.getTarget() instanceof Player) return;
        IGameLivingEntity target = GameUtil.getNearestAttackableAlly(bee, gameEntity.getMobConfig().getRange());
        if (target == null) return;

        bee.setTarget(target.getLivingEntity());
    }
}
