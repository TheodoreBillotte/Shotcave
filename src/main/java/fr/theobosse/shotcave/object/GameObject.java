package fr.theobosse.shotcave.object;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.object.IGameObject;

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
