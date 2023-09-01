package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.objects.weapons.raycast_gun.RaycastGun;
import fr.theobosse.roguelike.objects.weapons.raycast_gun.RaycastTravellingBullet;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Bee;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.scheduler.BukkitRunnable;

public class BeeBoss extends RunnableEnemy {
    private double DART_RANGE = 20;
    private String dartWeaponId = "BeeBossDartGun";

    public BeeBoss(ConfigurationSection enemyConfig) {
        super(enemyConfig);
    }

    @Override
    public Entity spawn(Location loc, Game game, boolean isBoss, LivingEntity summoner) {
        Entity entity = super.spawn(loc, game, isBoss, summoner);
        assert entity instanceof Bee;
        Bee bee = (Bee) entity;

        DataManager dataManager = new DataManager(bee);
        bee.setAnger(1000);

        return bee;
    }

    @Override
    public void run(int deltaTimeTicks, Entity entity) {
        if (!(entity instanceof LivingEntity livingEntity))
            return;

        Weapon dartWeapon = Weapon.getWeapon(this.dartWeaponId);
        if (!(dartWeapon instanceof RaycastGun dartGun))
            return;

        BukkitRunnable runnable = new RaycastTravellingBullet(
                entity.getLocation(),
                entity.getLocation().getDirection(),
                DART_RANGE,
                dartGun,
                livingEntity
        );
        runnable.runTaskTimer(RogueLike.instance, 0, 1);
    }
}
