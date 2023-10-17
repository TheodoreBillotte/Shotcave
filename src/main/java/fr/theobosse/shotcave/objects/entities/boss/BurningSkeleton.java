package fr.theobosse.shotcave.objects.entities.boss;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.objects.entities.RunnableEnemy;
import fr.theobosse.shotcave.tools.DataManager;
import fr.theobosse.shotcave.tools.TextUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

import java.util.ArrayList;

public class BurningSkeleton extends RunnableEnemy {
    private final boolean isFireTrailSoul;

    public BurningSkeleton(ConfigurationSection config) {
        super(config);

        this.isFireTrailSoul = config.getBoolean("is-fire-trail-soul", false);
    }

    @Override
    public void run(int deltaTimeTicks, IGame game, Entity entity) {
        Location location = entity.getLocation();
        Block block = entity.getLocation().getBlock();

        DataManager data = new DataManager(entity);

        if (location.clone().add(0, -1, 0).getBlock().getType().isSolid() && block.getType().isAir()) {
            block.setType(this.isFireTrailSoul ? Material.SOUL_FIRE : Material.FIRE);

            ArrayList<Location> fireLocations = TextUtil.getCoordinateList(data.getString("fire-blocks"), entity.getWorld());
            fireLocations.add(block.getLocation());
            int MAX_FIRE_BLOCKS = 10;
            if (fireLocations.size() > MAX_FIRE_BLOCKS) {
                fireLocations.get(0).getBlock().setType(Material.AIR);
                fireLocations.remove(0);
            }
            data.setString("fire-blocks", TextUtil.coordinateListToString(fireLocations));
        }
    }

    @Override
    public boolean kill(Entity entity) {
        boolean success = super.kill(entity);

        DataManager data = new DataManager(entity);
        ArrayList<Location> fireLocations = TextUtil.getCoordinateList(data.getString("fire-blocks"), entity.getWorld());
        for (Location loc: fireLocations) {
            loc.getBlock().setType(Material.AIR);
        }

        return success;
    }

    @Override
    public Entity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity entity = super.spawn(loc, game, isBoss, summoner, isImportant);

        DataManager data = new DataManager(entity);
        data.setString("fire-blocks", "");

        return entity;
    }
}
