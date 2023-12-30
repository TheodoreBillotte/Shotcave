package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import org.bukkit.configuration.ConfigurationSection;

public class BossRoomWaterLevelEntityModule extends GameEntityUpdateModule {
    private int newLevel;
    private int durationTicks;
    private int oldLevel = -1;
    private double currentLevel = -1;
    private double speed = 0;

    public BossRoomWaterLevelEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.newLevel = getSection().getInt("level");
        this.durationTicks = getSection().getInt("duration", 0);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        IGame game = event.getGame();

        this.oldLevel = game.getBossRoomWaterLevel();
        this.currentLevel = this.oldLevel;
        if (this.durationTicks == 0) {
            this.speed = (double) (this.newLevel - this.oldLevel);
        } else {
            this.speed = ((double) (this.newLevel - this.oldLevel)) / ((double) this.durationTicks);
        }
    }

    @Override
    public void onUpdate(IGameConfigurableEntity gameEntity) {
        this.currentLevel += this.speed;
        gameEntity.getGame().setBossRoomWaterLevel((int) Math.floor(this.currentLevel));
    }
}
