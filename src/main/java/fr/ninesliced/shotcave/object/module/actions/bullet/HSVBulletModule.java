package fr.ninesliced.shotcave.object.module.actions.bullet;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.weapons.IBullet;
import fr.ninesliced.shotcave.object.weapon.bullet.LaserBullet;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.IntResult;

public class HSVBulletModule extends GameAction {

    private IntResult h;
    private IntResult s;
    private IntResult v;

    public HSVBulletModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.h = section.getInt("h", 0);
        this.s = section.getInt("s", 1);
        this.v = section.getInt("v", 1);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(object instanceof LaserBullet bullet))
            return;

        int h = this.h.get(variablesPackage);
        int s = this.s.get(variablesPackage);
        int v = this.v.get(variablesPackage);

        bullet.setParticleColor(GameUtil.HSVtoRGB(h, s, v));
    }
}
