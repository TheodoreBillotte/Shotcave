package fr.bytebroth.shotcave.object.entity.module.actions;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import fr.bytebroth.shotcave.variables.types.IntResult;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Phantom;
import org.bukkit.entity.Slime;

public class SizeEntityModule extends GameEntityUpdateModule {

    private IntResult size;

    public SizeEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.size = section.getInt("size", 1);
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        Entity entity = event.getGameEntity().getEntity();
        if (entity instanceof Slime slime)
            slime.setSize(size.get(variablesPackage));
        if (entity instanceof Phantom phantom)
            phantom.setSize(size.get(variablesPackage));
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        action(event, variablesPackage);
    }
}
