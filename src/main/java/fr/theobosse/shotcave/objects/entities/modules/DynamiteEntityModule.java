package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.objects.entities.IMobConfig;
import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityUpdateModule;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.objects.IDataContainer;
import fr.theobosse.shotcave.objects.Explosion;
import fr.theobosse.shotcave.tools.GameMath;
import fr.theobosse.shotcave.tools.GameUtil;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Vector3f;

public class DynamiteEntityModule extends GameEntityUpdateModule {
    private long fuseTime;
    private long fuseRandomness;
    private double range;


    public DynamiteEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.fuseTime = (long) getSection().getDouble("fuse-time", 60);
        this.fuseRandomness = (long) getSection().getDouble("fuse-randomness", 10);
        this.range = getSection().getParent() == null ? 5 : getSection().getParent().getDouble("range", 5);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        IGameEntity gameEntity = event.getGameEntity();
        IDataContainer data = gameEntity.getDataContainer();
        Entity entity = gameEntity.getEntity();

        Location sourceLoc = GameUtil.findLowestSolidBlock(entity.getLocation());
        sourceLoc = sourceLoc.clone().add(0, 0.1, 0);

        GameMath math = new GameMath(gameEntity.getGame());
        data.setInt("fuse-time", (int) (fuseTime + math.randDouble(-fuseRandomness, fuseRandomness)));

        if (!(entity instanceof ItemDisplay display))
            return;

        display.setGravity(false);
        display.setInvulnerable(true);
        display.setCustomNameVisible(false);
        display.setItemStack(new ItemStack(Material.RED_CANDLE));
        display.setBillboard(Display.Billboard.VERTICAL);

        Transformation transformation = display.getTransformation();
        display.setTransformation(new Transformation(
                new Vector3f(0, 0.6f/2, 0),
                transformation.getLeftRotation(),
                new Vector3f(0.6f, 0.6f, 0.6f),
                transformation.getRightRotation()
        ));

        World world = display.getLocation().getWorld();
        if (world == null)
            return;
        world.playSound(sourceLoc, Sound.ENTITY_CREEPER_PRIMED, 1, 1);
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        Entity entity = gameEntity.getEntity();
        Location sourceLoc = entity.getLocation();
        World world = sourceLoc.getWorld();

        IMobConfig mobConfig = gameEntity.getMobConfig();

        if (!(entity instanceof ItemDisplay display) || world == null)
            return;

        Location particleLoc = sourceLoc.clone().add(new Vector(0, 0.8, 0));

        if (entity.getTicksLived() % 5 == 0) {
            boolean isWhite = display.getItemStack() != null && display.getItemStack().getType().equals(Material.WHITE_CANDLE);
            if (!isWhite)
                display.setItemStack(new ItemStack(Material.WHITE_CANDLE));
            else
                display.setItemStack(new ItemStack(Material.RED_CANDLE));

            world.spawnParticle(Particle.LAVA, particleLoc, 1, 0.1, 0.1, 0.1);
            world.spawnParticle(Particle.CRIT, particleLoc, 2, 0, 0, 0);
            world.spawnParticle(Particle.SMOKE_NORMAL, particleLoc, 2, 0, 0, 0, 0);
            world.spawnParticle(Particle.FLAME, particleLoc, 1, 0, 0, 0, 0);
        }

        IDataContainer data = gameEntity.getDataContainer();
        long remainingFuseTime = data.getInt("fuse-time");

        if (remainingFuseTime == 0) {
            // Note: since we teleported the armorStand down into the ground, the knockback will not be exact, it's good enough for now
            Explosion explosion = new Explosion(entity.getLocation(), range, mobConfig.getDamage(), true);
            explosion.spawn();
            gameEntity.remove();
            return;
        }

        data.setInt("fuse-time", (int) (remainingFuseTime - 1));

        if (display.isDead())
            gameEntity.remove();
    }

    public long getFuseTime() {
        return fuseTime;
    }

    public long getFuseRandomness() {
        return fuseRandomness;
    }

    public double getRange() {
        return range;
    }
}
