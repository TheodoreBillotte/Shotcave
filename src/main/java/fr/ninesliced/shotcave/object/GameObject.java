package fr.ninesliced.shotcave.object;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.IGameObject;

public class GameObject implements IGameObject {
    private final IGame game;

    public GameObject(IGame game) {
        this.game = game;
    }

    @Override
    public IGame getGame() {
        return game;
    }
}
