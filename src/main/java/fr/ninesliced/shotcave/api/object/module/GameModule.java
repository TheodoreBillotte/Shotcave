package fr.ninesliced.shotcave.api.object.module;

import fr.ninesliced.shotcave.variables.ConfigurationContext;

public abstract class GameModule extends GameAction {
    public GameModule(ConfigurationContext section) {
        super(section);
    }

    public void onGameStart() {}
    public void onGameEnd() {}
    public void onPlayerJoin() {}
    public void onPlayerLeave() {}
    public void onPlayerDeath() {}
    public void onPlayerRespawn() {}
    public void onDoorOpened() {}
    public void onBossRoomEntered() {}
}
