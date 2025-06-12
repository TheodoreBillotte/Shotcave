package fr.ninesliced.shotcave.api.event.lootcrate;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;

public class GameLootCrateEvent extends GameEvent {
    private final ILootCrate lootCrate;
    private final IGameEntity opener;

    public GameLootCrateEvent(IGame game, ILootCrate lootCrate, IGameEntity opener) {
        super(game);

        this.lootCrate = lootCrate;
        this.opener = opener;
    }

    public ILootCrate getLootCrate() {
        return lootCrate;
    }

    public IGameEntity getOpener() {
        return opener;
    }
}
