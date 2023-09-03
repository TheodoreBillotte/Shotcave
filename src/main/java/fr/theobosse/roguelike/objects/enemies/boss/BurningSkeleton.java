package fr.theobosse.roguelike.objects.enemies.boss;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.enemies.RunnableEnemy;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.TextUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.persistence.PersistentDataType;

import javax.xml.crypto.Data;
import java.util.ArrayList;

public class BurningSkeleton extends RunnableEnemy {
    private int MAX_FIRE_BLOCKS = 10;

    public BurningSkeleton(ConfigurationSection config) {
        super(config);
    }

    @Override
    public void run(int deltaTimeTicks, Entity entity) {
        Location location = entity.getLocation();
        Block block = entity.getLocation().getBlock();

        DataManager data = new DataManager(entity);

        if (location.clone().add(0, -1, 0).getBlock().getType().isSolid() && block.getType().isAir()) {
            block.setType(Material.FIRE);

            ArrayList<Location> fireLocations = TextUtil.getCoordinateList(data.getString("fire-blocks"), entity.getWorld());
            fireLocations.add(block.getLocation());
            if (fireLocations.size() > MAX_FIRE_BLOCKS) {
                fireLocations.get(0).getBlock().setType(Material.AIR);
                fireLocations.remove(0);
            }
            data.setString("fire-blocks", TextUtil.coordinateListToString(fireLocations));
        }
    }

    @Override
    public boolean die(Entity entity) {
        boolean success = super.die(entity);

        DataManager data = new DataManager(entity);
        ArrayList<Location> fireLocations = TextUtil.getCoordinateList(data.getString("fire-blocks"), entity.getWorld());
        for (Location loc: fireLocations) {
            loc.getBlock().setType(Material.AIR);
        }

        return success;
    }

    @Override
    public Entity spawn(Location loc, Game game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity entity = super.spawn(loc, game, isBoss, summoner, isImportant);

        DataManager data = new DataManager(entity);
        data.setString("fire-blocks", "");

        return entity;
    }
}
