package fr.ninesliced.shotcave.object.module.actions;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.weapons.IBullet;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.IntResult;
import fr.ninesliced.shotcave.variables.types.ParticleResult;
import fr.ninesliced.shotcave.variables.types.Vector3fResult;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.joml.Vector3f;

public class ParticleEntityModule extends GameAction {
    private ParticleResult particle;
    private Vector3fResult location;
    private Vector3fResult offset;
    private IntResult extra;
    private IntResult count;

    public ParticleEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.particle = section.getParticle("type", Particle.FLAME);
        this.count = section.getInt("count", 5);
        this.location = section.getVector3f("location");
        this.offset = section.getVector3f("offset");
        this.extra = section.getInt("extra", 0);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (particle == null)
            return;

        Location currLocation;
        if (object instanceof IGameEntity entity)
            currLocation = entity.getEntity().getLocation();
        else if (object instanceof IBullet bullet)
            currLocation = bullet.getLocation();
        else
            return;

        if (currLocation.getWorld() == null)
            return;

        Vector3f location = this.location.get(variablesPackage);
        Vector3f offset = this.offset.get(variablesPackage);

        currLocation.getWorld().spawnParticle(
                particle.get(variablesPackage),
                currLocation.add(location.x, location.y, location.z),
                count.get(variablesPackage),
                offset.x, offset.y, offset.z,
                extra.get(variablesPackage)
        );
    }
}
