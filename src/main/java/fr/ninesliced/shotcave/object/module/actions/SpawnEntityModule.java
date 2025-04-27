package fr.ninesliced.shotcave.object.module.actions;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.weapons.IBullet;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;
import fr.ninesliced.shotcave.variables.types.IntResult;
import fr.ninesliced.shotcave.variables.types.MobConfigResult;
import org.bukkit.Location;

public class SpawnEntityModule extends GameAction {

    private MobConfigResult mobToSpawn;
    private IntResult amount;
    private BooleanResult isSpawnedImportant;

    public SpawnEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.mobToSpawn = section.getMobConfig("mob-id");
        this.amount = section.getInt("amount", 1);
        this.isSpawnedImportant = section.getBoolean("is-important", false);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        IMobConfig mobToSpawn = this.mobToSpawn.get(variablesPackage);
        if (mobToSpawn == null)
            return;

        Location location;
        boolean isBoss = false;
        IGameEntity summoner;
        if (event instanceof GameEntityEvent entityEvent) {
            location = entityEvent.getGameEntity().getEntity().getLocation();
            isBoss = entityEvent.getGameEntity().isBoss();
            summoner = entityEvent.getGameEntity();
        } else if (event instanceof GameBulletEvent bulletEvent) {
            location = bulletEvent.getBullet().getLocation();
            summoner = bulletEvent.getBullet().getShooter();
        } else return;

        int amount = this.amount.get(variablesPackage);
        boolean isSpawnedImportant = this.isSpawnedImportant.get(variablesPackage);

        for (int i = 0; i < amount; i++) {
            mobToSpawn.spawn(location, event.getGame(), isBoss, summoner, isSpawnedImportant);
        }
    }
}
