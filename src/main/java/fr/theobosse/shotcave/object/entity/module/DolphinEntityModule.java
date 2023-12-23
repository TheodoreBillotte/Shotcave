package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.tool.VersionMapper;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Dolphin;

public class DolphinEntityModule extends GameEntityModule {

    private boolean agressive;
    private boolean gotFish;
    private boolean canDrown;

    public DolphinEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = this.getSection().getConfigurationSection();
        this.agressive = section.getBoolean("agressive", false);
        this.gotFish = section.getBoolean("got-fish", false);
        this.canDrown = section.getBoolean("can-drown", true);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        if (!(event.getGameEntity().getEntity() instanceof Dolphin dolphin))
            return;

        net.minecraft.world.entity.animal.Dolphin dolphinEntity = (net.minecraft.world.entity.animal.Dolphin) VersionMapper.getNMSEntity(dolphin);
        dolphinEntity.setAggressive(this.agressive);
        dolphinEntity.setGotFish(this.gotFish);
        dolphinEntity.setMoisntessLevel(this.canDrown ? 0 : Integer.MAX_VALUE);
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event, VariablesPackage variablesPackage) {
        if (!(event.getGameEntity().getEntity() instanceof Dolphin dolphin))
            return;

        net.minecraft.world.entity.animal.Dolphin dolphinEntity = (net.minecraft.world.entity.animal.Dolphin) VersionMapper.getNMSEntity(dolphin);
        dolphinEntity.setAggressive(true);
    }
}
