package fr.ninesliced.shotcave.object.entity.module;

import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.tool.VersionMapper;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;
import org.bukkit.entity.Dolphin;

public class DolphinEntityModule extends GameEntityModule {

    private BooleanResult agressive;
    private BooleanResult gotFish;
    private BooleanResult canDrown;

    public DolphinEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = this.getSection();
        this.agressive = section.getBoolean("agressive", false);
        this.gotFish = section.getBoolean("got-fish", false);
        this.canDrown = section.getBoolean("can-drown", true);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        if (!(event.getGameEntity().getEntity() instanceof Dolphin dolphin))
            return;

        net.minecraft.world.entity.animal.Dolphin dolphinEntity = (net.minecraft.world.entity.animal.Dolphin) VersionMapper.getNMSEntity(dolphin);
        dolphinEntity.setAggressive(this.agressive.get(variablesPackage));
        dolphinEntity.setGotFish(this.gotFish.get(variablesPackage));
        dolphinEntity.setMoisntessLevel(this.canDrown.get(variablesPackage) ? 0 : Integer.MAX_VALUE);
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event, VariablesPackage variablesPackage) {
        if (!(event.getGameEntity().getEntity() instanceof Dolphin dolphin))
            return;

        net.minecraft.world.entity.animal.Dolphin dolphinEntity = (net.minecraft.world.entity.animal.Dolphin) VersionMapper.getNMSEntity(dolphin);
        dolphinEntity.setAggressive(true);
    }
}
