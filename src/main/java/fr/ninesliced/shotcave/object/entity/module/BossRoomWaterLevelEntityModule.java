package fr.ninesliced.shotcave.object.entity.module;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityUpdateModule;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.IntResult;

public class BossRoomWaterLevelEntityModule extends GameEntityUpdateModule {
    private IntResult newLevel;
    private IntResult durationTicks;
    private int oldLevel = -1;
    private double currentLevel = -1;
    private double speed = 0;

    public BossRoomWaterLevelEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.newLevel = getSection().getInt("level");
        this.durationTicks = getSection().getInt("duration", 0);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        IGame game = event.getGame();

        this.oldLevel = game.getBossRoomWaterLevel();
        this.currentLevel = this.oldLevel;
        int newLevel = this.newLevel.get(variablesPackage);
        int durationTicks = this.durationTicks.get(variablesPackage);
        if (durationTicks == 0) {
            this.speed = newLevel - oldLevel;
        } else {
            this.speed = ((double) (newLevel - oldLevel)) / ((double) durationTicks);
        }
    }

    @Override
    public void onUpdate(GameEntityEvent event, VariablesPackage variablesPackage) {
        this.currentLevel += this.speed;
        event.getGame().setBossRoomWaterLevel((int) Math.floor(this.currentLevel));
    }
}
