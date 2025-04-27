package fr.ninesliced.shotcave.object.module.actions.bullet;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.weapon.bullet.LaserBullet;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.DoubleResult;

public class HSVBulletModule extends GameAction {

    private DoubleResult h;
    private DoubleResult s;
    private DoubleResult v;

    public HSVBulletModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.h = section.getDouble("hue", 0);
        this.s = section.getDouble("saturation", 1);
        this.v = section.getDouble("value", 1);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(object instanceof LaserBullet bullet))
            return;

        double h = this.h.get(variablesPackage);
        double s = this.s.get(variablesPackage);
        double v = this.v.get(variablesPackage);

        bullet.setParticleColor(GameUtil.HSVtoRGB(h, s, v));
    }
}
