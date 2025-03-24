package fr.ninesliced.shotcave.object.entity.module;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityDeathEvent;
import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityUpdateModule;
import fr.ninesliced.shotcave.tool.TextUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;

import java.util.ArrayList;

public class FireTrailEntityModule extends GameEntityUpdateModule {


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
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        data.setString("fire-trail", "");
    }

    @Override
    public void onUpdate(GameEntityEvent event, VariablesPackage variablesPackage) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        Entity entity = gameEntity.getEntity();
        Location location = entity.getLocation();
        Block block = entity.getLocation().getBlock();
        IDataContainer data = gameEntity.getDataContainer();

        if (!(location.clone().add(0, -1, 0).getBlock().getType().isSolid() && block.getType().isAir()))
            return;

        block.setType(Material.FIRE);

        ArrayList<Location> fireLocations = TextUtil.getCoordinateList(data.getString("fire-trail"), entity.getWorld());
        fireLocations.add(block.getLocation());
        if (fireLocations.size() > maxFireTrail) {
            fireLocations.get(0).getBlock().setType(Material.AIR);
            fireLocations.remove(0);
        }
        data.setString("fire-trail", TextUtil.coordinateListToString(fireLocations));
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        Entity entity = event.getGameEntity().getEntity();

        ArrayList<Location> fireLocations = TextUtil.getCoordinateList(data.getString("fire-trail"), entity.getWorld());
        fireLocations.forEach(l -> l.getBlock().setType(Material.AIR));
    }
}
