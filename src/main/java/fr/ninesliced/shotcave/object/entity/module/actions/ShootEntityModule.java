package fr.ninesliced.shotcave.object.entity.module.actions;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.ninesliced.shotcave.api.object.weapons.IGun;
import fr.ninesliced.shotcave.object.weapon.raycast_gun.RaycastGun;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.DoubleResult;
import fr.ninesliced.shotcave.variables.types.GunResult;
import fr.ninesliced.shotcave.variables.types.Vector3fResult;
import org.bukkit.Location;
import org.bukkit.entity.Mob;
import org.joml.Vector3f;

public class ShootEntityModule extends GameEntityUpdateModule {
    protected GunResult weapon = null;
    private DoubleResult range;
    private Vector3fResult offset;

    public ShootEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.weapon = section.getGun("weapon");
        this.range = section.getDouble("range", 10.0d);
        this.offset = section.getVector3f("offset");
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        IGameEntity gameEntity = event.getGameEntity();
        if (!(gameEntity.getEntity() instanceof Mob mob)) return;

        IGun gun = this.weapon.get(variablesPackage);
        if (gun == null) return;
        double range = gun instanceof RaycastGun ray ? ray.getRange() : this.range.get(variablesPackage);
        IGameLivingEntity target = GameUtil.getNearestAttackableAlly(mob, range);
        if (target == null) return;

        Vector3f offset = this.offset.get(variablesPackage);
        Location shootLocation = mob.getEyeLocation().clone().add(offset.x, offset.y, offset.z);
        gun.shoot(gameEntity, shootLocation);
    }
}
