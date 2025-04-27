package fr.ninesliced.shotcave.object.module.actions.bullet;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.weapon.bullet.LaserBullet;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.IntResult;
import org.bukkit.Color;

public class RGBBulletModule extends GameAction {

    private IntResult r;
    private IntResult g;
    private IntResult b;

    public RGBBulletModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.r = section.getInt("r", 255);
        this.g = section.getInt("g", 255);
        this.b = section.getInt("b", 255);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(object instanceof LaserBullet bullet))
            return;

        int r = this.r.get(variablesPackage);
        int g = this.g.get(variablesPackage);
        int b = this.b.get(variablesPackage);

        bullet.setParticleColor(Color.fromRGB(r, g, b));
    }
}
