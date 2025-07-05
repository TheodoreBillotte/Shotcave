package fr.ninesliced.shotcave.object.module.actions;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.tool.ModuleUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.ColorResult;
import fr.ninesliced.shotcave.variables.types.IntResult;
import fr.ninesliced.shotcave.variables.types.ParticleResult;
import fr.ninesliced.shotcave.variables.types.Vector3fResult;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.joml.Vector3f;

public class ParticleModule extends GameAction {
    private ParticleResult particle;
    private Vector3fResult location;
    private Vector3fResult offset;
    private IntResult extra;
    private IntResult count;
    private ColorResult color;

    public ParticleModule(ConfigurationContext section) {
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
        this.color = section.getColor("color", null);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (particle == null)
            return;

        Location currLocation = ModuleUtil.getLocationFromEvent(event);

        if (currLocation == null || currLocation.getWorld() == null)
            return;

        Vector3f location = this.location.get(variablesPackage);
        Vector3f offset = this.offset.get(variablesPackage);

        Color colorValue = this.color.get(variablesPackage);
        int extraValue = this.extra.get(variablesPackage);

        if (colorValue != null) {
            currLocation.getWorld().spawnParticle(
                    particle.get(variablesPackage),
                    currLocation.add(location.x, location.y, location.z),
                    count.get(variablesPackage),
                    offset.x, offset.y, offset.z,
                    colorValue
            );
        } else {
            currLocation.getWorld().spawnParticle(
                    particle.get(variablesPackage),
                    currLocation.add(location.x, location.y, location.z),
                    count.get(variablesPackage),
                    offset.x, offset.y, offset.z,
                    extraValue
            );
        }
    }
}
