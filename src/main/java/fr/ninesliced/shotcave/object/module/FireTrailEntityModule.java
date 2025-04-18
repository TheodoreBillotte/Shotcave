package fr.ninesliced.shotcave.object.module;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityDeathEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.module.IUpdateModule;
import fr.ninesliced.shotcave.tool.TextUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariableValue;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;

import java.util.ArrayList;
import java.util.List;

public class FireTrailEntityModule extends GameAction implements IUpdateModule {
    private static final String MODULE_NAME = "fire-trail";
    private int maxFireTrail;

    public FireTrailEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        this.maxFireTrail = section.getInt("max-fire-trail", 10);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (event instanceof GameEntitySpawnEvent spawnEvent) {
            object.getContextVariables().setString(MODULE_NAME, "");
        } else if (event instanceof GameLivingEntityDeathEvent deathEvent) {
            onDeath(deathEvent, variablesPackage, object);
        }
    }

    public void onDeath(GameLivingEntityDeathEvent event, VariablesPackage variablesPackage, IModularObject object) {
        Entity entity = event.getGameEntity().getEntity();

        List<Location> fireLocations = getFireLocations(object, entity.getWorld());
        fireLocations.forEach(l -> l.getBlock().setType(Material.AIR));
    }

    @Override
    public void onUpdate(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(event instanceof GameEntityEvent entityEvent))
            return;

        Entity entity = entityEvent.getGameEntity().getEntity();
        Location location = entity.getLocation();
        Block block = entity.getLocation().getBlock();

        if (!(location.clone().add(0, -1, 0).getBlock().getType().isSolid() && block.getType().isAir()))
            return;

        block.setType(Material.FIRE);

        List<Location> fireLocations = getFireLocations(object, entity.getWorld());
        fireLocations.add(block.getLocation());
        if (fireLocations.size() > maxFireTrail) {
            fireLocations.getFirst().getBlock().setType(Material.AIR);
            fireLocations.removeFirst();
        }
        setFireLocations(object, fireLocations);
    }

    private List<Location> getFireLocations(IModularObject object, World world) {
        List<Location> fireLocations = new ArrayList<>();
        VariableValue fireTrail = object.getContextVariables().getValue("fire-trail");

        if (fireTrail != null)
            fireLocations = TextUtil.getCoordinateList(fireTrail.getString(), world);

        return fireLocations;
    }

    private void setFireLocations(IModularObject object, List<Location> fireLocations) {
        object.getContextVariables().setString("fire-trail", TextUtil.coordinateListToString(fireLocations));
    }
}
